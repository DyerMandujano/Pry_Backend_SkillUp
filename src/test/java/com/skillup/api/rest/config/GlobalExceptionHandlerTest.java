package com.skillup.api.rest.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.skillup.api.rest.controller.HealthController;

/**
 * Suite de pruebas unitarias para validar el comportamiento de Global Exception Handler.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
class GlobalExceptionHandlerTest {

    /** Dependencia o dato de prueba para handler. */
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    /** Dependencia o dato de prueba para health controller. */
    private final HealthController healthController = new HealthController();

    /**
     * Prueba unitaria: no resource found devuelve404 sin error500.
     */
    @Test
    void noResourceFoundDevuelve404SinError500() {
        NoResourceFoundException ex = new NoResourceFoundException(HttpMethod.GET, "favicon.ico");
        ResponseEntity<Map<String, String>> resp = handler.handleNoResourceFound(ex);

        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
        assertNotNull(resp.getBody());
        assertEquals("Recurso no encontrado.", resp.getBody().get("mensaje"));
    }

    /**
     * Prueba unitaria: metodo no permitido devuelve405.
     */
    @Test
    void metodoNoPermitidoDevuelve405() {
        HttpRequestMethodNotSupportedException ex = new HttpRequestMethodNotSupportedException("DELETE");
        ResponseEntity<Map<String, String>> resp = handler.handleMethodNotSupported(ex);

        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, resp.getStatusCode());
        assertNotNull(resp.getBody());
    }

    /**
     * Prueba unitaria: health controller devuelve200 ok.
     */
    @Test
    void healthControllerDevuelve200Ok() {
        ResponseEntity<Map<String, String>> resp = healthController.health();

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertNotNull(resp.getBody());
        assertEquals("ok", resp.getBody().get("status"));
    }
}
