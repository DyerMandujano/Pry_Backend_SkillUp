package com.skillup.api.rest.service;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;

/**
 * Servicio criptográfico de capa de aplicación:
 * Descifra credenciales cifradas en el cliente con RSA-2048 OAEP (SHA-256 / MGF1-SHA-256)
 * y valida marca de tiempo + nonce para prevenir ataques de repetición (Replay Attacks).
 */
@Service
public class RsaCryptoService {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(RsaCryptoService.class);

    /** Referencia configurada para rsa algorithm. */
    private static final String RSA_ALGORITHM = "RSA";
    /** Referencia configurada para rsa oaep transformation. */
    private static final String RSA_OAEP_TRANSFORMATION = "RSA/ECB/OAEPPadding";
    private static final OAEPParameterSpec OAEP_SHA256_SPEC = new OAEPParameterSpec(
            "SHA-256",
            "MGF1",
            MGF1ParameterSpec.SHA256,
            PSource.PSpecified.DEFAULT
    );
    /** Referencia configurada para max replay cache size. */
    private static final int MAX_REPLAY_CACHE_SIZE = 20_000;

    /** Referencia configurada para configured private key. */
    @Value("${app.security.rsa.private-key:}")
    private String configuredPrivateKey;

    /** Referencia configurada para configured public key. */
    @Value("${app.security.rsa.public-key:}")
    private String configuredPublicKey;

    /** Referencia configurada para max timestamp drift ms. */
    @Value("${app.security.rsa.max-timestamp-drift-ms:300000}")
    private long maxTimestampDriftMs = 300_000L;

    /** Referencia configurada para max future skew ms. */
    @Value("${app.security.rsa.max-future-skew-ms:60000}")
    private long maxFutureSkewMs = 60_000L;

    /** Referencia configurada para object mapper. */
    private final ObjectMapper objectMapper = new ObjectMapper();
    /** Referencia configurada para used nonces. */
    private final ConcurrentHashMap<String, Long> usedNonces = new ConcurrentHashMap<>();

    /** Referencia configurada para private key. */
    private volatile PrivateKey privateKey;
    /** Referencia configurada para public key. */
    private volatile PublicKey publicKey;
    /** Referencia configurada para public key base64. */
    private volatile String publicKeyBase64;

    /**
     * Crea una nueva instancia de {@link RsaCryptoService} inicializando sus dependencias o atributos.
     */
    public RsaCryptoService() {
    }

    /**
     * Constructor conveniente para pruebas unitarias con llaves explícitas.
     */
    public RsaCryptoService(String configuredPrivateKey, String configuredPublicKey,
                            long maxTimestampDriftMs, long maxFutureSkewMs) {
        this.configuredPrivateKey = configuredPrivateKey;
        this.configuredPublicKey = configuredPublicKey;
        this.maxTimestampDriftMs = maxTimestampDriftMs;
        this.maxFutureSkewMs = maxFutureSkewMs;
        init();
    }

    /**
     * Init.
     */
    @PostConstruct
    public synchronized void init() {
        try {
            if (configuredPrivateKey != null && !configuredPrivateKey.trim().isEmpty()) {
                byte[] privateBytes = decodePemOrBase64(configuredPrivateKey);
                KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
                this.privateKey = keyFactory.generatePrivate(new PKCS8EncodedKeySpec(privateBytes));

                if (configuredPublicKey != null && !configuredPublicKey.trim().isEmpty()) {
                    byte[] publicBytes = decodePemOrBase64(configuredPublicKey);
                    this.publicKey = keyFactory.generatePublic(new X509EncodedKeySpec(publicBytes));
                } else if (this.privateKey instanceof RSAPrivateCrtKey crtKey) {
                    RSAPublicKeySpec publicSpec = new RSAPublicKeySpec(
                            crtKey.getModulus(),
                            crtKey.getPublicExponent()
                    );
                    this.publicKey = keyFactory.generatePublic(publicSpec);
                } else {
                    throw new IllegalStateException(
                            "RSA_PUBLIC_KEY es obligatoria si RSA_PRIVATE_KEY no incluye parámetros CRT."
                    );
                }
                log.info("Llave RSA-OAEP cargada desde configuración/variables de entorno.");
            } else {
                KeyPairGenerator generator = KeyPairGenerator.getInstance(RSA_ALGORITHM);
                generator.initialize(2048);
                KeyPair pair = generator.generateKeyPair();
                this.privateKey = pair.getPrivate();
                this.publicKey = pair.getPublic();
                log.warn("RSA_PRIVATE_KEY no configurada; se generó un par RSA-2048 efímero en memoria.");
            }

            this.publicKeyBase64 = Base64.getEncoder().encodeToString(this.publicKey.getEncoded());
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo inicializar el servicio criptográfico RSA: " + e.getMessage(), e);
        }
    }

    /**
     * Retorna la llave pública X.509 (SPKI) codificada en Base64 para Angular Web Crypto API.
     */
    public String getPublicKeyBase64() {
        ensureInitialized();
        return this.publicKeyBase64;
    }

    /**
     * Descifra un payload RSA-OAEP (SHA-256) y valida timestamp + nonce anti-replay.
     * Formato esperado tras descifrar: {"p":"<password>","t":<epochMs>,"n":"<nonce>"}
     */
    public String decryptPassword(String encryptedBase64) {
        ensureInitialized();

        if (encryptedBase64 == null || encryptedBase64.trim().isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("La contraseña cifrada es obligatoria.");
        }

        byte[] cipherBytes;
        try {
            cipherBytes = Base64.getDecoder().decode(encryptedBase64.trim());
        } catch (IllegalArgumentException e) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Formato de contraseña cifrada inválido.");
        }

        String plaintextJson;
        try {
            Cipher cipher = Cipher.getInstance(RSA_OAEP_TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, this.privateKey, OAEP_SHA256_SPEC);
            byte[] decrypted = cipher.doFinal(cipherBytes);
            plaintextJson = new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Error de seguridad: no se pudo descifrar la credencial. Recargue la página e intente nuevamente.");
        }

        return parseAndValidatePayload(plaintextJson);
    }

    /**
     * Cifra una contraseña con timestamp actual y nonce aleatorio (útil para pruebas).
     */
    public String encryptPasswordForTest(String plainPassword, long timestampMs, String nonce) {
        ensureInitialized();
        try {
            String payload = objectMapper.writeValueAsString(Map.of(
                    "p", plainPassword,
                    "t", timestampMs,
                    "n", nonce
            ));
            Cipher cipher = Cipher.getInstance(RSA_OAEP_TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, this.publicKey, OAEP_SHA256_SPEC);
            byte[] encrypted = cipher.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new RuntimeException("Error al cifrar contraseña de prueba: " + e.getMessage(), e);
        }
    }

    /**
     * Parse and validate payload.
     * @param plaintextJson parámetro de entrada (plaintext json).
     * @return resultado de tipo {@code String} producido por la operación.
     */
    private String parseAndValidatePayload(String plaintextJson) {
        JsonNode node;
        try {
            node = objectMapper.readTree(plaintextJson);
        } catch (Exception e) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Carga criptográfica inválida.");
        }

        if (node == null || !node.has("p") || !node.get("p").isTextual()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Carga criptográfica incompleta: falta contraseña.");
        }
        if (!node.has("t") || !node.get("t").canConvertToLong()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Carga criptográfica inválida: falta marca de tiempo.");
        }
        if (!node.has("n") || !node.get("n").isTextual() || node.get("n").asText().trim().isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Carga criptográfica inválida: falta identificador único.");
        }

        String password = node.get("p").asText();
        long timestamp = node.get("t").asLong();
        String nonce = node.get("n").asText().trim();

        if (nonce.length() > 64) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Identificador único fuera de rango.");
        }

        long now = System.currentTimeMillis();
        if (timestamp > now + maxFutureSkewMs) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("La solicitud tiene una marca de tiempo futura inválida.");
        }
        if (now - timestamp > maxTimestampDriftMs) {
            /**
             * Runtime exception.
             * @param favor parámetro de entrada (favor).
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("La solicitud ha expirado por seguridad. Por favor, intente nuevamente.");
        }

        pruneExpiredNonces(now);

        String replayKey = timestamp + ":" + nonce;
        if (usedNonces.putIfAbsent(replayKey, timestamp) != null) {
            /**
             * Runtime exception.
             * @param favor parámetro de entrada (favor).
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Solicitud duplicada detectada. Por favor, intente nuevamente.");
        }

        return password;
    }

    /**
     * Prune expired nonces.
     * @param now parámetro de entrada (now).
     */
    private void pruneExpiredNonces(long now) {
        long cutoff = now - maxTimestampDriftMs;
        if (usedNonces.size() > MAX_REPLAY_CACHE_SIZE || !usedNonces.isEmpty()) {
            Iterator<Map.Entry<String, Long>> it = usedNonces.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, Long> entry = it.next();
                if (entry.getValue() < cutoff) {
                    it.remove();
                }
            }
        }
        if (usedNonces.size() > MAX_REPLAY_CACHE_SIZE) {
            usedNonces.clear();
        }
    }

    /**
     * Ensure initialized.
     */
    private void ensureInitialized() {
        if (this.privateKey == null || this.publicKey == null) {
            init();
        }
    }

    /**
     * Decode pem or base64.
     * @param rawKey parámetro de entrada (raw key).
     * @return resultado de tipo {@code byte[]} producido por la operación.
     */
    private byte[] decodePemOrBase64(String rawKey) {
        String cleaned = rawKey
                .replace("\\n", "")
                .replace("\\r", "")
                .replaceAll("-----BEGIN [A-Z0-9 ]+-----", "")
                .replaceAll("-----END [A-Z0-9 ]+-----", "")
                .replaceAll("\\s+", "");
        return Base64.getDecoder().decode(cleaned);
    }
}
