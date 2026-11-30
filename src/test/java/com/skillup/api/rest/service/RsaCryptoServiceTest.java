package com.skillup.api.rest.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Suite de pruebas unitarias para validar el comportamiento de Rsa Crypto Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
public class RsaCryptoServiceTest {

    /**
     * Caso de prueba: RSA-01: Cifrado y descifrado RSA-OAEP con timestamp válido recupera la contraseña original.
     */
    @Test
    @DisplayName("RSA-01: Cifrado y descifrado RSA-OAEP con timestamp válido recupera la contraseña original")
    void testEncryptDecryptSuccess() {
        RsaCryptoService cryptoService = new RsaCryptoService();
        String encrypted1 = cryptoService.encryptPasswordForTest("Abc123$..", System.currentTimeMillis(), "a1b2c3d4");
        String encrypted2 = cryptoService.encryptPasswordForTest("Abc123$..", System.currentTimeMillis(), "e5f6a7b8");

        assertNotEquals(encrypted1, encrypted2, "OAEP debe producir salidas distintas para el mismo texto");
        assertEquals("Abc123$..", cryptoService.decryptPassword(encrypted1));
        assertEquals("Abc123$..", cryptoService.decryptPassword(encrypted2));
    }

    /**
     * Caso de prueba: RSA-02 [Anti-Replay]: Rechaza solicitud duplicada con mismo timestamp y nonce.
     */
    @Test
    @DisplayName("RSA-02 [Anti-Replay]: Rechaza solicitud duplicada con mismo timestamp y nonce")
    void testRejectReplayAttack() {
        RsaCryptoService cryptoService = new RsaCryptoService();
        long ts = System.currentTimeMillis();
        String encrypted = cryptoService.encryptPasswordForTest("Abc123$..", ts, "deadbeef");

        assertEquals("Abc123$..", cryptoService.decryptPassword(encrypted));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> cryptoService.decryptPassword(encrypted));
        assertTrue(ex.getMessage().contains("duplicada"));
    }

    /**
     * Caso de prueba: RSA-03 [Timestamp Expirado]: Rechaza payload cuyo timestamp excede la ventana permitida.
     */
    @Test
    @DisplayName("RSA-03 [Timestamp Expirado]: Rechaza payload cuyo timestamp excede la ventana permitida")
    void testRejectExpiredTimestamp() {
        RsaCryptoService cryptoService = new RsaCryptoService("", "", 300_000L, 60_000L);
        long expiredTs = System.currentTimeMillis() - 400_000L;
        String encrypted = cryptoService.encryptPasswordForTest("Abc123$..", expiredTs, "12345678");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> cryptoService.decryptPassword(encrypted));
        assertTrue(ex.getMessage().contains("expirado"));
    }

    /**
     * Caso de prueba: RSA-04 [Texto Plano]: Rechaza contraseña enviada en texto plano sin cifrar.
     */
    @Test
    @DisplayName("RSA-04 [Texto Plano]: Rechaza contraseña enviada en texto plano sin cifrar")
    void testRejectPlaintextPassword() {
        RsaCryptoService cryptoService = new RsaCryptoService();

        assertThrows(RuntimeException.class, () -> cryptoService.decryptPassword("Abc123$.."));
    }

    /**
     * Caso de prueba: RSA-05 [Env Var]: Carga llave privada PKCS#8 en formato PEM/Base64 y deriva la llave pública.
     */
    @Test
    @DisplayName("RSA-05 [Env Var]: Carga llave privada PKCS#8 en formato PEM/Base64 y deriva la llave pública")
    void testLoadFromConfiguredPrivateKey() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair pair = generator.generateKeyPair();

        String pemPrivate = "-----BEGIN PRIVATE KEY-----\\n"
                + Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded())
                + "\\n-----END PRIVATE KEY-----";
        String expectedPublicBase64 = Base64.getEncoder().encodeToString(pair.getPublic().getEncoded());

        RsaCryptoService cryptoService = new RsaCryptoService(pemPrivate, "", 300_000L, 60_000L);
        assertNotNull(cryptoService.getPublicKeyBase64());
        assertEquals(expectedPublicBase64, cryptoService.getPublicKeyBase64());

        String encrypted = cryptoService.encryptPasswordForTest("ClaveRender#1", System.currentTimeMillis(), "cafe1234");
        assertEquals("ClaveRender#1", cryptoService.decryptPassword(encrypted));
    }
}
