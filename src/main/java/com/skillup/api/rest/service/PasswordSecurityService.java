package com.skillup.api.rest.service;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Servicio centralizado de validación de política de contraseñas y hashing BCrypt (H12 / OWASP ASVS V2).
 * Soporta detección de hashes BCrypt ($2a$, $2b$, $2y$) para migración híbrida progresiva.
 */
@Service
public class PasswordSecurityService {

    /** Referencia configurada para max bcrypt bytes. */
    public static final int MAX_BCRYPT_BYTES = 72;
    /** Referencia configurada para default strength. */
    private static final int DEFAULT_STRENGTH = 10;

    /** Referencia configurada para pat upper. */
    private static final Pattern PAT_UPPER = Pattern.compile("[A-Z]");
    /** Referencia configurada para pat lower. */
    private static final Pattern PAT_LOWER = Pattern.compile("[a-z]");
    /** Referencia configurada para pat digit. */
    private static final Pattern PAT_DIGIT = Pattern.compile("[0-9]");
    /** Referencia configurada para pat special. */
    private static final Pattern PAT_SPECIAL = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?~`]");

    /** Referencia configurada para encoder. */
    private final BCryptPasswordEncoder encoder;
    /** Referencia configurada para dummy hash. */
    private final String dummyHash;

    /**
     * Crea una nueva instancia de {@link PasswordSecurityService} inicializando sus dependencias o atributos.
     */
    public PasswordSecurityService() {
        this(DEFAULT_STRENGTH);
    }

    @org.springframework.beans.factory.annotation.Autowired
    public PasswordSecurityService(@Value("${app.security.password.bcrypt-strength:10}") int strength) {
        int safeStrength = Math.max(10, Math.min(14, strength));
        this.encoder = new BCryptPasswordEncoder(safeStrength);
        this.dummyHash = this.encoder.encode("SkillUp#DummyTimingGuard2026!");
    }

    /**
     * Valida política completa (complejidad + límite de 72 bytes UTF-8 de BCrypt).
     */
    public static void validarPoliticaYLongitud(String nueva, String confirmar) {
        if (nueva == null || nueva.trim().isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("La nueva contraseña no puede estar vacía.");
        }
        if (!nueva.equals(confirmar)) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Las contraseñas no coinciden. Verifíquelas e intente nuevamente.");
        }
        if (nueva.length() < 8) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("La contraseña debe tener como mínimo 8 caracteres.");
        }
        validarLongitudMaximaBytes(nueva);
        if (!PAT_UPPER.matcher(nueva).find()) {
            throw new RuntimeException("La contraseña debe incluir al menos una letra mayúscula (A-Z).");
        }
        if (!PAT_LOWER.matcher(nueva).find()) {
            throw new RuntimeException("La contraseña debe incluir al menos una letra minúscula (a-z).");
        }
        if (!PAT_DIGIT.matcher(nueva).find()) {
            throw new RuntimeException("La contraseña debe incluir al menos un número (0-9).");
        }
        if (!PAT_SPECIAL.matcher(nueva).find()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("La contraseña debe incluir al menos un carácter especial o signo.");
        }
    }

    /**
     * Rechaza explícitamente contraseñas que excedan 72 bytes en UTF-8 para evitar truncamiento de BCrypt.
     */
    public static void validarLongitudMaximaBytes(String password) {
        if (password != null && password.getBytes(StandardCharsets.UTF_8).length > MAX_BCRYPT_BYTES) {
            throw new RuntimeException("La contraseña no puede superar los 72 bytes (máximo 72 caracteres estándar).");
        }
    }

    /**
     * Verifica si es hash bcrypt.
     * @param storedPassword parámetro de entrada (stored password).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    public boolean esHashBcrypt(String storedPassword) {
        if (storedPassword == null || storedPassword.length() < 59) {
            return false;
        }
        return storedPassword.startsWith("$2a$")
                || storedPassword.startsWith("$2b$")
                || storedPassword.startsWith("$2y$");
    }

    /**
     * Genera el hash seguro para.
     * @param rawPassword parámetro de entrada (raw password).
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String hashear(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("La contraseña no puede estar vacía.");
        }
        validarLongitudMaximaBytes(rawPassword);
        return encoder.encode(rawPassword);
    }

    /**
     * Verifica.
     * @param rawPassword parámetro de entrada (raw password).
     * @param bcryptHash parámetro de entrada (bcrypt hash).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    public boolean verificar(String rawPassword, String bcryptHash) {
        if (rawPassword == null || !esHashBcrypt(bcryptHash)) {
            return false;
        }
        if (rawPassword.getBytes(StandardCharsets.UTF_8).length > MAX_BCRYPT_BYTES) {
            return false;
        }
        return encoder.matches(rawPassword, bcryptHash);
    }

    /**
     * Ejecuta una verificación dummy para reducir diferencias de tiempo ante usuarios inexistentes.
     */
    public void verificarDummy(String rawPassword) {
        String candidate = (rawPassword != null && rawPassword.getBytes(StandardCharsets.UTF_8).length <= MAX_BCRYPT_BYTES)
                ? rawPassword
                : "dummy";
        encoder.matches(candidate, dummyHash);
    }
}
