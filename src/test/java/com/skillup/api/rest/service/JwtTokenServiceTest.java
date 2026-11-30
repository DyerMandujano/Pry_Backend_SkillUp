package com.skillup.api.rest.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.skillup.api.rest.service.JwtTokenService.JwtClaims;

public class JwtTokenServiceTest {

    @Test
    @DisplayName("JWT-01: Emite y valida token HS256 preservando claims de usuario, persona, rol e idRolEspecifico")
    void testGenerateAndValidateRoundtrip() {
        JwtTokenService service = new JwtTokenService("MiSecretoSuperSeguroDePruebaSkillUp2026!", 3_600_000L);

        String token = service.generateToken(10, 20, "ana@skillup.pe", "Estudiante", 55);
        assertEquals(3, token.split("\\.").length);

        Optional<JwtClaims> parsed = service.validateAndParse(token);
        assertTrue(parsed.isPresent());
        assertEquals(10, parsed.get().idUsuario());
        assertEquals(20, parsed.get().idPersona());
        assertEquals("ana@skillup.pe", parsed.get().username());
        assertEquals("estudiante", parsed.get().rol());
        assertEquals(55, parsed.get().idRolEspecifico());
    }

    @Test
    @DisplayName("JWT-02: Rechaza token con firma adulterada")
    void testRejectTamperedToken() {
        JwtTokenService service = new JwtTokenService("MiSecretoSuperSeguroDePruebaSkillUp2026!", 3_600_000L);
        String token = service.generateToken(1, 2, "admin@skillup.edu.pe", "admin", null);

        String[] parts = token.split("\\.");
        String tamperedSig = parts[2].substring(0, parts[2].length() - 2) + (parts[2].endsWith("AA") ? "BB" : "AA");
        String tampered = parts[0] + "." + parts[1] + "." + tamperedSig;

        assertTrue(service.validateAndParse(tampered).isEmpty());
    }

    @Test
    @DisplayName("JWT-03: Rechaza token expirado o malformado")
    void testRejectExpiredAndMalformedToken() {
        JwtTokenService expiredService = new JwtTokenService("MiSecretoSuperSeguroDePruebaSkillUp2026!", -5_000L);
        String expired = expiredService.generateToken(1, 2, "user@skillup.pe", "docente", 7);

        assertTrue(expiredService.validateAndParse(expired).isEmpty());
        assertTrue(expiredService.validateAndParse("no.es.valido").isEmpty());
        assertTrue(expiredService.validateAndParse("").isEmpty());
        assertTrue(expiredService.validateAndParse(null).isEmpty());
    }
}
