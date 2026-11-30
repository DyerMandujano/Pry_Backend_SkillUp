package com.skillup.api.rest.exception;

/**
 * Excepción lanzada cuando el usuario supera el límite de intentos fallidos
 * de inicio de sesión y la cuenta queda bloqueada temporalmente.
 */
public class TooManyLoginAttemptsException extends RuntimeException {

    /** Referencia configurada para serial version uid. */
    private static final long serialVersionUID = 1L;
    /** Referencia configurada para retry after seconds. */
    private final long retryAfterSeconds;

    /**
     * Crea una nueva instancia de {@link TooManyLoginAttemptsException} inicializando sus dependencias o atributos.
     * @param message valor de tipo {@code String} para inicializar message.
     */
    public TooManyLoginAttemptsException(String message) {
        this(message, 1800L);
    }

    /**
     * Crea una nueva instancia de {@link TooManyLoginAttemptsException} inicializando sus dependencias o atributos.
     * @param message valor de tipo {@code String} para inicializar message.
     * @param retryAfterSeconds valor de tipo {@code long} para inicializar retry after seconds.
     */
    public TooManyLoginAttemptsException(String message, long retryAfterSeconds) {
        super(message);
        this.retryAfterSeconds = retryAfterSeconds > 0 ? retryAfterSeconds : 1800L;
    }

    /**
     * Obtiene retry after seconds.
     * @return resultado de tipo {@code long} producido por la operación.
     */
    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}
