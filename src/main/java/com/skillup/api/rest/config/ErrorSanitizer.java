package com.skillup.api.rest.config;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataAccessException;

import jakarta.persistence.PersistenceException;

/**
 * Utilidad centralizada para sanitizar mensajes de error antes de responder al cliente (H18 / OWASP A02/A10).
 * Oculta detalles internos de SQL Server, Hibernate, JDBC o stack traces.
 */
public final class ErrorSanitizer {

    private static final List<String> INDICADORES_TECNICOS = List.of(
            "jdbc", "sql", "hibernate", "org.springframework", "jakarta.", "javax.",
            "java.lang", "java.io", "java.sql", "com.microsoft", "com.skillup",
            "invalid object name", "could not execute", "unable to ", "cannot invoke",
            "nullpointer", "constraint", "syntax error", "statement", "select ",
            "insert into", "update ", "delete from", "[n/a]", "exception:",
            "at com.", "at org.", "at java."
    );

    /**
     * Crea una nueva instancia de {@link ErrorSanitizer} inicializando sus dependencias o atributos.
     */
    private ErrorSanitizer() {
    }

    /**
     * Devuelve un mensaje seguro para exponer por HTTP a partir de una excepción.
     */
    public static String sanitizar(Throwable e, String fallback) {
        if (e == null) {
            return fallback;
        }
        if (esExcepcionTecnica(e)) {
            return fallback;
        }
        return sanitizarTexto(e.getMessage(), fallback);
    }

    /**
     * Verifica si un texto contiene fugas técnicas o excede una longitud razonable de mensaje de negocio.
     */
    public static String sanitizarTexto(String mensaje, String fallback) {
        if (mensaje == null || mensaje.isBlank() || mensaje.length() > 260) {
            return fallback;
        }
        String lower = mensaje.toLowerCase(Locale.ROOT);
        for (String indicador : INDICADORES_TECNICOS) {
            if (lower.contains(indicador)) {
                return fallback;
            }
        }
        return mensaje.trim();
    }

    /**
     * Verifica si es excepcion tecnica.
     * @param e parámetro de entrada (e).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    private static boolean esExcepcionTecnica(Throwable e) {
        Throwable cursor = e;
        int profundidad = 0;
        while (cursor != null && profundidad < 5) {
            if (cursor instanceof DataAccessException
                    || cursor instanceof PersistenceException
                    || cursor instanceof SQLException
                    || cursor instanceof NullPointerException
                    || cursor instanceof ClassCastException
                    || cursor instanceof IndexOutOfBoundsException
                    || cursor instanceof IOException
                    || cursor instanceof NumberFormatException) {
                return true;
            }
            cursor = cursor.getCause();
            profundidad++;
        }
        return false;
    }
}
