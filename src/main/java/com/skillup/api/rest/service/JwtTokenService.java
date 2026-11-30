package com.skillup.api.rest.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;

/**
 * Servicio criptográfico para emisión y verificación de JSON Web Tokens (RFC 7519 HS256)
 * usando únicamente la biblioteca estándar de Java 21 y Jackson.
 */
@Service
public class JwtTokenService {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(JwtTokenService.class);
    /** Referencia configurada para hmac algorithm. */
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final long DEFAULT_EXPIRATION_MS = 28_800_000L; // 8 horas

    /**
     * Servicio de lógica de negocio encargado de gestionar las operaciones de Jwt Claims.
     *
     * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
     */
    public record JwtClaims(
            int idUsuario,
            int idPersona,
            String username,
            String rol,
            Integer idRolEspecifico,
            long exp) {
    }

    /** Referencia configurada para configured secret. */
    @Value("${app.security.jwt.secret:}")
    private String configuredSecret = "";

    /** Referencia configurada para expiration ms. */
    @Value("${app.security.jwt.expiration-ms:28800000}")
    private long expirationMs = DEFAULT_EXPIRATION_MS;

    /** Referencia configurada para object mapper. */
    private final ObjectMapper objectMapper = new ObjectMapper();
    /** Referencia configurada para signing key. */
    private volatile byte[] signingKey;

    /**
     * Crea una nueva instancia de {@link JwtTokenService} inicializando sus dependencias o atributos.
     */
    public JwtTokenService() {
    }

    /**
     * Constructor para pruebas unitarias con secreto y expiración explícitos.
     */
    public JwtTokenService(String secret, long expirationMs) {
        this.configuredSecret = secret != null ? secret : "";
        this.expirationMs = expirationMs;
        init();
    }

    /**
     * Init.
     */
    @PostConstruct
    public synchronized void init() {
        try {
            if (configuredSecret != null && !configuredSecret.trim().isEmpty()) {
                byte[] raw = configuredSecret.trim().getBytes(StandardCharsets.UTF_8);
                if (raw.length < 32) {
                    this.signingKey = MessageDigest.getInstance("SHA-256").digest(raw);
                } else {
                    this.signingKey = raw;
                }
                log.info("Llave de firma JWT HS256 cargada desde configuración/variables de entorno.");
            } else {
                byte[] ephemeral = new byte[32];
                new SecureRandom().nextBytes(ephemeral);
                this.signingKey = ephemeral;
                log.warn("JWT_SECRET no configurado; se generó un secreto HS256 efímero en memoria.");
            }
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo inicializar el servicio JWT: " + e.getMessage(), e);
        }
    }

    /**
     * Obtiene signing key.
     * @return resultado de tipo {@code byte[]} producido por la operación.
     */
    private byte[] getSigningKey() {
        if (this.signingKey == null) {
            init();
        }
        return this.signingKey;
    }

    /**
     * Genera un token JWT firmado con HMAC-SHA256 para la sesión del usuario autenticado.
     */
    public String generateToken(
            int idUsuario,
            int idPersona,
            String username,
            String rol,
            Integer idRolEspecifico) {
        try {
            long nowMs = System.currentTimeMillis();
            long iatSec = nowMs / 1000L;
            long expSec = (nowMs + expirationMs) / 1000L;

            String normalizedRol = rol != null ? rol.trim().toLowerCase(Locale.ROOT) : "";

            Map<String, Object> header = new LinkedHashMap<>();
            header.put("alg", "HS256");
            header.put("typ", "JWT");

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sub", username != null ? username.trim() : "");
            payload.put("uid", idUsuario);
            payload.put("pid", idPersona);
            payload.put("rol", normalizedRol);
            payload.put("rid", idRolEspecifico);
            payload.put("iat", iatSec);
            payload.put("exp", expSec);

            Base64.Encoder urlEncoder = Base64.getUrlEncoder().withoutPadding();
            String headerB64 = urlEncoder.encodeToString(objectMapper.writeValueAsBytes(header));
            String payloadB64 = urlEncoder.encodeToString(objectMapper.writeValueAsBytes(payload));
            String signingInput = headerB64 + "." + payloadB64;

            byte[] sigBytes = sign(signingInput.getBytes(StandardCharsets.UTF_8));
            String sigB64 = urlEncoder.encodeToString(sigBytes);

            return signingInput + "." + sigB64;
        } catch (Exception e) {
            throw new IllegalStateException("Error al generar token JWT: " + e.getMessage(), e);
        }
    }

    /**
     * Valida la firma, algoritmo y expiración del JWT y retorna sus claims si es válido.
     */
    public Optional<JwtClaims> validateAndParse(String token) {
        if (token == null || token.trim().isEmpty()) {
            return Optional.empty();
        }

        try {
            String[] parts = token.trim().split("\\.");
            if (parts.length != 3) {
                return Optional.empty();
            }

            String headerB64 = parts[0];
            String payloadB64 = parts[1];
            String sigB64 = parts[2];

            Base64.Decoder urlDecoder = Base64.getUrlDecoder();
            byte[] headerBytes = urlDecoder.decode(headerB64);
            JsonNode headerNode = objectMapper.readTree(headerBytes);
            if (!"HS256".equals(headerNode.path("alg").asText())) {
                return Optional.empty();
            }

            String signingInput = headerB64 + "." + payloadB64;
            byte[] expectedSig = sign(signingInput.getBytes(StandardCharsets.UTF_8));
            byte[] actualSig = urlDecoder.decode(sigB64);

            if (!MessageDigest.isEqual(expectedSig, actualSig)) {
                return Optional.empty();
            }

            byte[] payloadBytes = urlDecoder.decode(payloadB64);
            JsonNode payloadNode = objectMapper.readTree(payloadBytes);

            long exp = payloadNode.path("exp").asLong(0L);
            long nowSec = System.currentTimeMillis() / 1000L;
            if (exp <= nowSec) {
                return Optional.empty();
            }

            String username = payloadNode.path("sub").asText("");
            String rol = payloadNode.path("rol").asText("").trim().toLowerCase(Locale.ROOT);
            if (username.isBlank() || rol.isBlank()
                    || !payloadNode.hasNonNull("uid")
                    || !payloadNode.hasNonNull("pid")) {
                return Optional.empty();
            }

            int uid = payloadNode.get("uid").asInt();
            int pid = payloadNode.get("pid").asInt();
            Integer rid = payloadNode.hasNonNull("rid") ? payloadNode.get("rid").asInt() : null;

            return Optional.of(new JwtClaims(uid, pid, username, rol, rid, exp));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /**
     * Sign.
     * @param data parámetro de entrada (data).
     * @return resultado de tipo {@code byte[]} producido por la operación.
     */
    private byte[] sign(byte[] data) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(new SecretKeySpec(getSigningKey(), HMAC_ALGORITHM));
        return mac.doFinal(data);
    }
}
