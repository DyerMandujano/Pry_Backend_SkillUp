package com.skillup.api.rest.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Suite de pruebas unitarias para validar el comportamiento de Password Security Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
public class PasswordSecurityServiceTest {

    /** Dependencia o dato de prueba para service. */
    private final PasswordSecurityService service = new PasswordSecurityService(10);

    /**
     * Caso de prueba: BCRYPT-01 [H12]: Genera hash BCrypt válido y verifica coincidencia.
     */
    @Test
    @DisplayName("BCRYPT-01 [H12]: Genera hash BCrypt válido y verifica coincidencia")
    void testHashYVerificacionBcrypt() {
        String hash = service.hashear("ClaveSegura#2026");

        assertTrue(service.esHashBcrypt(hash));
        assertTrue(service.verificar("ClaveSegura#2026", hash));
        assertFalse(service.verificar("ClaveIncorrecta#2026", hash));
        assertFalse(service.esHashBcrypt("salt:deadbeef123456"));
    }

    /**
     * Caso de prueba: BCRYPT-02 [H12]: Rechaza contraseñas mayores a 72 bytes UTF-8 para evitar truncamiento.
     */
    @Test
    @DisplayName("BCRYPT-02 [H12]: Rechaza contraseñas mayores a 72 bytes UTF-8 para evitar truncamiento")
    void testRechazaMayorA72BytesUtf8() {
        String largaAscii = "Aa1#" + "x".repeat(70); // 74 bytes
        assertThrows(RuntimeException.class, () ->
                PasswordSecurityService.validarPoliticaYLongitud(largaAscii, largaAscii));
        assertThrows(RuntimeException.class, () -> service.hashear(largaAscii));

        // 40 caracteres 'ñ' (2 bytes cada uno en UTF-8 = 80 bytes) + 4 chars = 84 bytes
        String largaUtf8 = "Aa1#" + "ñ".repeat(40);
        assertThrows(RuntimeException.class, () ->
                PasswordSecurityService.validarPoliticaYLongitud(largaUtf8, largaUtf8));
    }

    /**
     * Caso de prueba: BCRYPT-03: Política exige complejidad mínima (mayúscula, minúscula, número, símbolo, >=8).
     */
    @Test
    @DisplayName("BCRYPT-03: Política exige complejidad mínima (mayúscula, minúscula, número, símbolo, >=8)")
    void testPoliticaComplejidad() {
        assertThrows(RuntimeException.class, () ->
                PasswordSecurityService.validarPoliticaYLongitud("corta1#", "corta1#"));
        assertThrows(RuntimeException.class, () ->
                PasswordSecurityService.validarPoliticaYLongitud("sinmayus1#", "sinmayus1#"));
        assertThrows(RuntimeException.class, () ->
                PasswordSecurityService.validarPoliticaYLongitud("SinSimbolo1", "SinSimbolo1"));

        PasswordSecurityService.validarPoliticaYLongitud("Valida#2026", "Valida#2026");
    }
}
