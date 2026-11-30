package com.skillup.api.rest.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.skillup.api.rest.dtos.RecuperarPasswordDTO;
import com.skillup.api.rest.exception.TooManyLoginAttemptsException;
import com.skillup.api.rest.model.CorreoRecuperacion;
import com.skillup.api.rest.model.TokenRecuperacionPassword;
import com.skillup.api.rest.model.Usuario;
import com.skillup.api.rest.repository.CorreoRecuperacionRepository;
import com.skillup.api.rest.repository.TokenRecuperacionPasswordRepository;
import com.skillup.api.rest.repository.UsuarioRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import jakarta.persistence.TypedQuery;

/**
 * Suite de pruebas unitarias para validar el comportamiento de Password Recovery Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@ExtendWith(MockitoExtension.class)
public class PasswordRecoveryServiceTest {

    /** Dependencia o dato de prueba para correo recuperacion repository. */
    @Mock
    private CorreoRecuperacionRepository correoRecuperacionRepository;

    /** Dependencia o dato de prueba para token repository. */
    @Mock
    private TokenRecuperacionPasswordRepository tokenRepository;

    /** Dependencia o dato de prueba para email notification service. */
    @Mock
    private EmailNotificationService emailNotificationService;

    /** Dependencia o dato de prueba para rsa crypto service. */
    @Spy
    private RsaCryptoService rsaCryptoService = new RsaCryptoService();

    /** Dependencia o dato de prueba para usuario repository. */
    @Mock
    private UsuarioRepository usuarioRepository;

    /** Dependencia o dato de prueba para entity manager. */
    @Mock
    private EntityManager entityManager;

    /** Dependencia o dato de prueba para stored procedure query. */
    @Mock
    private StoredProcedureQuery storedProcedureQuery;

    /** Dependencia o dato de prueba para password recovery service. */
    @InjectMocks
    private PasswordRecoveryService passwordRecoveryService;

    /** Dependencia o dato de prueba para usuario prueba. */
    private Usuario usuarioPrueba;
    /** Dependencia o dato de prueba para correo prueba. */
    private CorreoRecuperacion correoPrueba;

    /**
     * Prueba unitaria: Cifra.
     * @param clavePlana parámetro de entrada (clave plana).
     * @return resultado de tipo {@code String} producido por la operación.
     */
    private String cifrar(String clavePlana) {
        return rsaCryptoService.encryptPasswordForTest(
                clavePlana,
                System.currentTimeMillis(),
                UUID.randomUUID().toString().substring(0, 8)
        );
    }

    /**
     * Prueba unitaria: Asigna up.
     */
    @BeforeEach
    void setUp() {
        usuarioPrueba = new Usuario();
        usuarioPrueba.setIdUsuario(10);
        usuarioPrueba.setIdPersona(20);
        usuarioPrueba.setUsername("76543210@skillup.pe");
        usuarioPrueba.setIntentosFallidos(3);
        usuarioPrueba.setFecBloqueoHasta(new Date(System.currentTimeMillis() + 600_000L));

        correoPrueba = new CorreoRecuperacion();
        correoPrueba.setIdPersona(20);
        correoPrueba.setCorreo("carlos.personal@gmail.com");
        correoPrueba.setFechaActualizacion(new Date());

        lenient().when(emailNotificationService.isConfigured()).thenReturn(true);
    }

    /**
     * Prueba unitaria: stub usuario query.
     * @param resultado parámetro de entrada (resultado).
     */
    @SuppressWarnings("unchecked")
    private void stubUsuarioQuery(List<Usuario> resultado) {
        TypedQuery<Usuario> q = org.mockito.Mockito.mock(TypedQuery.class);
        when(entityManager.createQuery(
                "SELECT u FROM Usuario u WHERE LOWER(u.username) = LOWER(:username)",
                Usuario.class)).thenReturn(q);
        when(q.setParameter(eq("username"), anyString())).thenReturn(q);
        when(q.getResultList()).thenReturn(resultado);
    }

    /**
     * Caso de prueba: MAIL-01 [H11]: Solicitud devuelve respuesta genérica idéntica y guarda OTP hasheado con salt.
     */
    @Test
    @DisplayName("MAIL-01 [H11]: Solicitud devuelve respuesta genérica idéntica y guarda OTP hasheado con salt")
    void testSolicitarCodigo_AntiEnumeracionYHashOtp() {
        stubUsuarioQuery(List.of(usuarioPrueba));
        when(correoRecuperacionRepository.findById(20)).thenReturn(Optional.of(correoPrueba));
        when(tokenRepository.save(any(TokenRecuperacionPassword.class))).thenAnswer(i -> i.getArgument(0));

        String respExistente = passwordRecoveryService.solicitarCodigoRecuperacion("76543210@skillup.pe", "10.0.0.1");

        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailNotificationService).enviarCodigoRecuperacion(
                eq("carlos.personal@gmail.com"), otpCaptor.capture(), eq(10));
        String otpEnviado = otpCaptor.getValue();
        assertTrue(otpEnviado.matches("\\d{6}"));

        ArgumentCaptor<TokenRecuperacionPassword> tokenCaptor = ArgumentCaptor.forClass(TokenRecuperacionPassword.class);
        verify(tokenRepository).save(tokenCaptor.capture());
        TokenRecuperacionPassword guardado = tokenCaptor.getValue();
        assertFalse(guardado.isUsado());
        assertEquals(0, guardado.getIntentos());
        assertTrue(guardado.getCodigoHash().contains(":"));
        assertFalse(guardado.getCodigoHash().contains(otpEnviado));

        // Cuenta inexistente debe responder exactamente lo mismo sin enviar correo
        stubUsuarioQuery(Collections.emptyList());
        when(correoRecuperacionRepository.findByCorreoIgnoreCase("inexistente@skillup.pe")).thenReturn(Optional.empty());
        String respInexistente = passwordRecoveryService.solicitarCodigoRecuperacion("inexistente@skillup.pe", "10.0.0.2");

        assertEquals(respExistente, respInexistente);
    }

    /**
     * Caso de prueba: MAIL-02: Falla cerrada si el servicio de correo no está configurado.
     */
    @Test
    @DisplayName("MAIL-02: Falla cerrada si el servicio de correo no está configurado")
    void testSolicitarCodigo_FallaCerradaSinConfiguracion() {
        when(emailNotificationService.isConfigured()).thenReturn(false);

        assertThrows(IllegalStateException.class, () ->
                passwordRecoveryService.solicitarCodigoRecuperacion("76543210@skillup.pe", "10.0.0.1"));
        verify(emailNotificationService, never()).enviarCodigoRecuperacion(anyString(), anyString(), anyInt());
    }

    /**
     * Caso de prueba: MAIL-03: Rate limit aplica cooldown de 60s para solicitudes repetidas.
     */
    @Test
    @DisplayName("MAIL-03: Rate limit aplica cooldown de 60s para solicitudes repetidas")
    void testSolicitarCodigo_RateLimitCooldown() {
        stubUsuarioQuery(Collections.emptyList());
        passwordRecoveryService.solicitarCodigoRecuperacion("usuario.limitado", "10.0.0.3");

        TooManyLoginAttemptsException ex = assertThrows(TooManyLoginAttemptsException.class, () ->
                passwordRecoveryService.solicitarCodigoRecuperacion("usuario.limitado", "10.0.0.3"));
        assertTrue(ex.getRetryAfterSeconds() > 0 && ex.getRetryAfterSeconds() <= 60);
    }

    /**
     * Caso de prueba: MAIL-04 [H03]: OTP incorrecto incrementa intentos y revoca token al 5to fallo.
     */
    @Test
    @DisplayName("MAIL-04 [H03]: OTP incorrecto incrementa intentos y revoca token al 5to fallo")
    void testRestablecerConOtp_InvalidoIncrementaIntentosYRevoca() {
        stubUsuarioQuery(List.of(usuarioPrueba));
        when(correoRecuperacionRepository.findById(20)).thenReturn(Optional.of(correoPrueba));
        when(tokenRepository.save(any(TokenRecuperacionPassword.class))).thenAnswer(i -> i.getArgument(0));

        passwordRecoveryService.solicitarCodigoRecuperacion("76543210@skillup.pe", "10.0.0.4");

        ArgumentCaptor<TokenRecuperacionPassword> tokenCaptor = ArgumentCaptor.forClass(TokenRecuperacionPassword.class);
        verify(tokenRepository).save(tokenCaptor.capture());
        TokenRecuperacionPassword tokenActivo = tokenCaptor.getValue();

        when(tokenRepository.findTopByIdUsuarioAndUsadoFalseOrderByCreadoEnDesc(10))
                .thenReturn(Optional.of(tokenActivo));

        for (int intento = 1; intento <= 5; intento++) {
            RecuperarPasswordDTO dto = new RecuperarPasswordDTO();
            dto.setIdentificador("76543210@skillup.pe");
            dto.setCodigoOtp("000000");
            dto.setNuevaContrasenia(cifrar("NuevaClave#2026"));
            dto.setConfirmarContrasenia(cifrar("NuevaClave#2026"));

            assertThrows(RuntimeException.class, () -> passwordRecoveryService.restablecerConCorreoOtp(dto));
            assertEquals(intento, tokenActivo.getIntentos());
            assertEquals(intento == 5, tokenActivo.isUsado());
        }

        verify(entityManager, never()).createStoredProcedureQuery("dbo.SP_ActualizarPassword");
    }

    /**
     * Caso de prueba: MAIL-05: OTP expirado es rechazado y marcado como usado.
     */
    @Test
    @DisplayName("MAIL-05: OTP expirado es rechazado y marcado como usado")
    void testRestablecerConOtp_ExpiradoRechazado() {
        stubUsuarioQuery(List.of(usuarioPrueba));
        TokenRecuperacionPassword expirado = new TokenRecuperacionPassword();
        expirado.setIdUsuario(10);
        expirado.setCodigoHash("salt:hash");
        expirado.setExpiraEn(new Date(System.currentTimeMillis() - 60_000L));
        expirado.setUsado(false);

        when(tokenRepository.findTopByIdUsuarioAndUsadoFalseOrderByCreadoEnDesc(10))
                .thenReturn(Optional.of(expirado));

        RecuperarPasswordDTO dto = new RecuperarPasswordDTO();
        dto.setIdentificador("76543210@skillup.pe");
        dto.setCodigoOtp("123456");
        dto.setNuevaContrasenia(cifrar("NuevaClave#2026"));
        dto.setConfirmarContrasenia(cifrar("NuevaClave#2026"));

        assertThrows(RuntimeException.class, () -> passwordRecoveryService.restablecerConCorreoOtp(dto));
        assertTrue(expirado.isUsado());
        verify(tokenRepository).save(expirado);
        verify(entityManager, never()).createStoredProcedureQuery("dbo.SP_ActualizarPassword");
    }

    /**
     * Caso de prueba: MAIL-06 [H03/H04/H12]: OTP válido y clave RSA-OAEP guardan hash BCrypt directo y limpian bloqueo.
     */
    @Test
    @DisplayName("MAIL-06 [H03/H04/H12]: OTP válido y clave RSA-OAEP guardan hash BCrypt directo y limpian bloqueo")
    void testRestablecerConOtp_Exitoso() {
        stubUsuarioQuery(List.of(usuarioPrueba));
        when(correoRecuperacionRepository.findById(20)).thenReturn(Optional.of(correoPrueba));
        when(tokenRepository.save(any(TokenRecuperacionPassword.class))).thenAnswer(i -> i.getArgument(0));

        passwordRecoveryService.solicitarCodigoRecuperacion("76543210@skillup.pe", "10.0.0.5");

        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailNotificationService).enviarCodigoRecuperacion(anyString(), otpCaptor.capture(), anyInt());

        ArgumentCaptor<TokenRecuperacionPassword> tokenCaptor = ArgumentCaptor.forClass(TokenRecuperacionPassword.class);
        verify(tokenRepository).save(tokenCaptor.capture());
        TokenRecuperacionPassword tokenActivo = tokenCaptor.getValue();

        when(tokenRepository.findTopByIdUsuarioAndUsadoFalseOrderByCreadoEnDesc(10))
                .thenReturn(Optional.of(tokenActivo));

        RecuperarPasswordDTO dto = new RecuperarPasswordDTO();
        dto.setIdentificador("76543210@skillup.pe");
        dto.setCodigoOtp(otpCaptor.getValue());
        dto.setNuevaContrasenia(cifrar("NuevaClave#2026"));
        dto.setConfirmarContrasenia(cifrar("NuevaClave#2026"));

        passwordRecoveryService.restablecerConCorreoOtp(dto);

        PasswordSecurityService pwdSec = new PasswordSecurityService();
        assertTrue(tokenActivo.isUsado());
        assertEquals(0, usuarioPrueba.getIntentosFallidos());
        assertNull(usuarioPrueba.getFecBloqueoHasta());
        assertTrue(pwdSec.esHashBcrypt(usuarioPrueba.getContrasenia()));
        assertTrue(pwdSec.verificar("NuevaClave#2026", usuarioPrueba.getContrasenia()));
        verify(entityManager, never()).createStoredProcedureQuery("dbo.SP_ActualizarPassword");
        verify(usuarioRepository).save(usuarioPrueba);
    }

    /**
     * Caso de prueba: MAIL-07: verificarCodigoOtp valida OTP sin consumirlo y rechaza códigos incorrectos.
     */
    @Test
    @DisplayName("MAIL-07: verificarCodigoOtp valida OTP sin consumirlo y rechaza códigos incorrectos")
    void testVerificarCodigoOtp_SinConsumirYRechazoInvalido() {
        stubUsuarioQuery(List.of(usuarioPrueba));
        when(correoRecuperacionRepository.findById(20)).thenReturn(Optional.of(correoPrueba));
        when(tokenRepository.save(any(TokenRecuperacionPassword.class))).thenAnswer(i -> i.getArgument(0));

        passwordRecoveryService.solicitarCodigoRecuperacion("76543210@skillup.pe", "10.0.0.6");

        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailNotificationService).enviarCodigoRecuperacion(anyString(), otpCaptor.capture(), anyInt());

        ArgumentCaptor<TokenRecuperacionPassword> tokenCaptor = ArgumentCaptor.forClass(TokenRecuperacionPassword.class);
        verify(tokenRepository).save(tokenCaptor.capture());
        TokenRecuperacionPassword tokenActivo = tokenCaptor.getValue();

        when(tokenRepository.findTopByIdUsuarioAndUsadoFalseOrderByCreadoEnDesc(10))
                .thenReturn(Optional.of(tokenActivo));

        // Código incorrecto incrementa intentos y falla
        assertThrows(RuntimeException.class,
                () -> passwordRecoveryService.verificarCodigoOtp("76543210@skillup.pe", "000000"));
        assertEquals(1, tokenActivo.getIntentos());
        assertFalse(tokenActivo.isUsado());

        // Código correcto pasa sin marcar el token como usado (para que el paso 3 pueda consumirlo)
        passwordRecoveryService.verificarCodigoOtp("76543210@skillup.pe", otpCaptor.getValue());
        assertFalse(tokenActivo.isUsado());
    }
}
