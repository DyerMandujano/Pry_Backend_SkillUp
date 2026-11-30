package com.skillup.api.rest.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.SQLException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Suite de pruebas unitarias para validar el comportamiento de Error Sanitizer.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
public class ErrorSanitizerTest {

    /**
     * Caso de prueba: ERR-01 [H18]: Oculta mensajes técnicos de SQL Server, JDBC, Hibernate y Java.
     */
    @Test
    @DisplayName("ERR-01 [H18]: Oculta mensajes técnicos de SQL Server, JDBC, Hibernate y Java")
    void testOcultaErroresInternos() {
        String sqlError = "JDBC exception executing SQL [select aa1_0.id_archivo from archivo_almacenado aa1_0] [Invalid object name 'archivo_almacenado'.]";
        assertEquals("Error de sistema", ErrorSanitizer.sanitizarTexto(sqlError, "Error de sistema"));

        SQLException sqlEx = new SQLException("Violation of PRIMARY KEY constraint 'PK_Usuario'");
        assertEquals("Error amigable", ErrorSanitizer.sanitizar(new RuntimeException(sqlEx), "Error amigable"));

        assertEquals("Error seguro", ErrorSanitizer.sanitizar(new NullPointerException("cannot invoke x"), "Error seguro"));
    }

    /**
     * Caso de prueba: ERR-02 [H18]: Conserva mensajes amigables de validación de negocio.
     */
    @Test
    @DisplayName("ERR-02 [H18]: Conserva mensajes amigables de validación de negocio")
    void testConservaMensajesDeNegocio() {
        RuntimeException ex = new RuntimeException("Solo se pueden aprobar solicitudes en estado Pendiente.");
        assertEquals(
                "Solo se pueden aprobar solicitudes en estado Pendiente.",
                ErrorSanitizer.sanitizar(ex, "Fallback")
        );
    }
}
