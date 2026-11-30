package com.skillup.api.rest.config;

import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.skillup.api.rest.exception.TooManyLoginAttemptsException;

/**
 * Manejador global de excepciones REST (H18 / OWASP A02/A10).
 * Evita exponer trazas, nombres de tablas o mensajes crudos de SQL Server/Hibernate.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Maneja la excepción too many login attempts.
     * @param ex parámetro de entrada (ex).
     * @return resultado de tipo {@code ResponseEntity<String>} producido por la operación.
     */
    @ExceptionHandler(TooManyLoginAttemptsException.class)
    public ResponseEntity<String> handleTooManyLoginAttempts(TooManyLoginAttemptsException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(ex.getRetryAfterSeconds()))
                .body(ErrorSanitizer.sanitizar(ex, "Cuenta bloqueada temporalmente por exceso de intentos."));
    }

    /**
     * Maneja la excepción validation error.
     * @param ex parámetro de entrada (ex).
     * @return resultado de tipo {@code ResponseEntity<Map<String, String>>} producido por la operación.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationError(MethodArgumentNotValidException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldError();
        String msg = (fieldError != null && fieldError.getDefaultMessage() != null)
                ? fieldError.getDefaultMessage()
                : "Los datos enviados no cumplen con el formato requerido.";
        return ResponseEntity.badRequest().body(Map.of("mensaje", msg));
    }

    /**
     * Maneja la excepción max upload size.
     * @param ex parámetro de entrada (ex).
     * @return resultado de tipo {@code ResponseEntity<Map<String, String>>} producido por la operación.
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> handleMaxUploadSize(MaxUploadSizeExceededException ex) {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(Map.of("mensaje", "El archivo supera el tamaño máximo permitido (50 MB)."));
    }

    /**
     * Maneja la excepción illegal argument.
     * @param ex parámetro de entrada (ex).
     * @return resultado de tipo {@code ResponseEntity<Map<String, String>>} producido por la operación.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        String safe = ErrorSanitizer.sanitizar(ex, "Parámetro inválido en la solicitud.");
        return ResponseEntity.badRequest().body(Map.of("mensaje", safe));
    }

    /**
     * Maneja la excepción runtime exception.
     * @param ex parámetro de entrada (ex).
     * @return resultado de tipo {@code ResponseEntity<Map<String, String>>} producido por la operación.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex) {
        String safe = ErrorSanitizer.sanitizar(ex, "No se pudo procesar la operación solicitada.");
        log.warn("Excepción de negocio/aplicación controlada: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(Map.of("mensaje", safe));
    }

    /**
     * Maneja la excepción no resource found.
     * @param ex parámetro de entrada (ex).
     * @return resultado de tipo {@code ResponseEntity<Map<String, String>>} producido por la operación.
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, String>> handleNoResourceFound(NoResourceFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensaje", "Recurso no encontrado."));
    }

    /**
     * Maneja la excepción method not supported.
     * @param ex parámetro de entrada (ex).
     * @return resultado de tipo {@code ResponseEntity<Map<String, String>>} producido por la operación.
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, String>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(Map.of("mensaje", "Método HTTP no permitido para esta ruta."));
    }

    /**
     * Maneja la excepción unexpected exception.
     * @param ex parámetro de entrada (ex).
     * @return resultado de tipo {@code ResponseEntity<Map<String, String>>} producido por la operación.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpectedException(Exception ex) {
        String errorId = UUID.randomUUID().toString().substring(0, 8);
        log.error("[ERROR-{}] Excepción no controlada en controlador REST", errorId, ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "mensaje", "Ocurrió un error interno al procesar la solicitud.",
                        "errorId", errorId
                ));
    }
}
