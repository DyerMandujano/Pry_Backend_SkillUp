package com.skillup.api.rest.exception;

/**
 * Excepción lanzada cuando el usuario supera el límite de intentos fallidos
 * de inicio de sesión y la cuenta queda bloqueada temporalmente.
 */
public class TooManyLoginAttemptsException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    private final long retryAfterSeconds;

    public TooManyLoginAttemptsException(String message) {
        this(message, 1800L);
    }

    public TooManyLoginAttemptsException(String message, long retryAfterSeconds) {
        super(message);
        this.retryAfterSeconds = retryAfterSeconds > 0 ? retryAfterSeconds : 1800L;
    }

    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}
