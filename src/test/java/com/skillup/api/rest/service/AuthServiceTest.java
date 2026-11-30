package com.skillup.api.rest.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.skillup.api.rest.dtos.LoginRequest;
import com.skillup.api.rest.dtos.LoginResponse;
import com.skillup.api.rest.dtos.RecuperarPasswordDTO;
import com.skillup.api.rest.dtos.RegistroRequest;
import com.skillup.api.rest.exception.TooManyLoginAttemptsException;
import com.skillup.api.rest.model.Estudiante;
import com.skillup.api.rest.model.Persona;
import com.skillup.api.rest.model.Usuario;
import com.skillup.api.rest.repository.UsuarioRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.StoredProcedureQuery;
import jakarta.persistence.TypedQuery;

/**
 * Suite de pruebas unitarias para validar el comportamiento de Auth Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    /** Dependencia o dato de prueba para entity manager. */
    @Mock
    private EntityManager entityManager;

    /** Dependencia o dato de prueba para stored procedure query. */
    @Mock
    private StoredProcedureQuery storedProcedureQuery;

    /** Dependencia o dato de prueba para rsa crypto service. */
    @Spy
    private RsaCryptoService rsaCryptoService = new RsaCryptoService();

    /** Dependencia o dato de prueba para jwt token service. */
    @Spy
    private JwtTokenService jwtTokenService = new JwtTokenService();

    /** Dependencia o dato de prueba para password security service. */
    @Spy
    private PasswordSecurityService passwordSecurityService = new PasswordSecurityService(10);

    /** Dependencia o dato de prueba para usuario repository. */
    @Mock
    private UsuarioRepository usuarioRepository;

    /** Dependencia o dato de prueba para auth service. */
    @InjectMocks
    private AuthService authService;

    /** Dependencia o dato de prueba para request valido. */
    private RegistroRequest requestValido;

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
        Persona persona = new Persona();
        persona.setNombres("Carlos");
        persona.setApellidos("Mendoza");
        persona.setDni("76543210");
        persona.setGenero("Masculino");
        persona.setFechaDeNacimiento(java.sql.Date.valueOf("2000-01-15"));

        Usuario usuario = new Usuario();
        usuario.setUsername("76543210@skillup.pe");
        usuario.setContrasenia(cifrar("123456"));
        usuario.setRol("estudiante");

        Estudiante estudiante = new Estudiante();
        estudiante.setNivelEducativo("Superior");

        requestValido = new RegistroRequest();
        requestValido.setPersona(persona);
        requestValido.setUsuario(usuario);
        requestValido.setEstudiante(estudiante);

        org.mockito.Mockito.lenient().when(entityManager.createStoredProcedureQuery(anyString())).thenReturn(storedProcedureQuery);
        org.mockito.Mockito.lenient().when(storedProcedureQuery.registerStoredProcedureParameter(anyString(), any(), any())).thenReturn(storedProcedureQuery);
        org.mockito.Mockito.lenient().when(storedProcedureQuery.setParameter(anyString(), any())).thenReturn(storedProcedureQuery);
        org.mockito.Mockito.lenient().when(storedProcedureQuery.execute()).thenReturn(true);
        org.mockito.Mockito.lenient().when(storedProcedureQuery.getOutputParameterValue("resultado")).thenReturn(0);
        org.mockito.Mockito.lenient().when(storedProcedureQuery.getOutputParameterValue("mensaje")).thenReturn("Exito");
    }

    /**
     * Caso de prueba: CP-01: Registro exitoso delegando a SP_RegistrarUsuario.
     */
    @Test
    @DisplayName("CP-01: Registro exitoso delegando a SP_RegistrarUsuario")
    void testRegistroExitoso() {
        authService.registrarUsuario(requestValido);

        verify(entityManager).createStoredProcedureQuery("dbo.SP_RegistrarUsuario");
        verify(storedProcedureQuery).execute();
    }

    /**
     * Caso de prueba: CP-02 [Negativo]: Falla si la BD rechaza DNI inválido por constraint CK_Persona_Dni.
     */
    @Test
    @DisplayName("CP-02 [Negativo]: Falla si la BD rechaza DNI inválido por constraint CK_Persona_Dni")
    void testRegistroDniInvalido() {
        when(storedProcedureQuery.getOutputParameterValue("resultado")).thenReturn(-1);
        when(storedProcedureQuery.getOutputParameterValue("mensaje"))
            .thenReturn("The INSERT statement conflicted with the CHECK constraint 'CK_Persona_Dni'.");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            authService.registrarUsuario(requestValido);
        });

        assertTrue(ex.getMessage().contains("DNI es obligatorio y debe contener exactamente 8 dígitos numéricos"));
    }

    /**
     * Caso de prueba: CP-03 [Negativo]: Falla si la contraseña tiene menos de 6 dígitos en la BD.
     */
    @Test
    @DisplayName("CP-03 [Negativo]: Falla si la contraseña tiene menos de 6 dígitos en la BD")
    void testRegistroContraseniaExcedeLongitud() {
        when(storedProcedureQuery.getOutputParameterValue("resultado")).thenReturn(-1);
        when(storedProcedureQuery.getOutputParameterValue("mensaje"))
            .thenReturn("The INSERT statement conflicted with the CHECK constraint 'CK_Usuario_ContraseniaNoVacia'.");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            authService.registrarUsuario(requestValido);
        });

        assertTrue(ex.getMessage().contains("mínimo 8"));
    }

    /**
     * Caso de prueba: CP-04 [Seguridad]: Bloquea auto-asignación de rol admin en registro público.
     */
    @Test
    @DisplayName("CP-04 [Seguridad]: Bloquea auto-asignación de rol admin en registro público")
    void testRegistroPublicoBloqueaRolAdmin() {
        requestValido.getUsuario().setRol("admin");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            authService.registrarUsuario(requestValido);
        });

        assertTrue(ex.getMessage().contains("No está autorizado a registrar cuentas de administrador"));
    }

    /**
     * Caso de prueba: CP-05 [Seguridad]: Bloquea creación de más administradores (solo existe 1 administrador).
     */
    @Test
    @DisplayName("CP-05 [Seguridad]: Bloquea creación de más administradores (solo existe 1 administrador)")
    void testRegistrarAdminBloqueado() {
        requestValido.getUsuario().setRol("admin");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            authService.registrarAdmin(requestValido, "admin");
        });

        assertTrue(ex.getMessage().contains("no está permitido registrar más administradores"));
    }

    /**
     * Caso de prueba: CP-07 [HU-22 Negativo]: Recuperación falla si las contraseñas no coinciden.
     */
    @Test
    @DisplayName("CP-07 [HU-22 Negativo]: Recuperación falla si las contraseñas no coinciden")
    void testRecuperarContraseniaNoCoinciden() {
        authService.setPasswordRecoveryEnabled(true);
        RecuperarPasswordDTO dto = new RecuperarPasswordDTO("cmendoza", cifrar("123456"), cifrar("654321"));
        dto.setCodigoSms("123456");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            authService.restablecerContrasenia(dto);
        });

        assertTrue(ex.getMessage().contains("Las contraseñas no coinciden"));
    }

    /**
     * Caso de prueba: CP-08 [HU-22 Negativo]: Recuperación falla si la contraseña tiene menos de 8 caracteres.
     */
    @Test
    @DisplayName("CP-08 [HU-22 Negativo]: Recuperación falla si la contraseña tiene menos de 8 caracteres")
    void testRecuperarContraseniaExcedeLongitud() {
        authService.setPasswordRecoveryEnabled(true);
        RecuperarPasswordDTO dto = new RecuperarPasswordDTO("cmendoza", cifrar("12345"), cifrar("12345"));
        dto.setCodigoSms("123456");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            authService.restablecerContrasenia(dto);
        });

        assertTrue(ex.getMessage().contains("mínimo 8"));
    }

    /**
     * Caso de prueba: CP-08b [HU-22]: Recuperación descifra contraseña RSA-OAEP y ejecuta SP_ActualizarPassword.
     */
    @Test
    @DisplayName("CP-08b [HU-22]: Recuperación descifra contraseña RSA-OAEP y ejecuta SP_ActualizarPassword")
    void testRecuperarContraseniaExitosa() {
        authService.setPasswordRecoveryEnabled(true);
        RecuperarPasswordDTO dto = new RecuperarPasswordDTO("cmendoza", cifrar("NuevaClave1$"), cifrar("NuevaClave1$"));
        dto.setCodigoSms("123456");

        authService.restablecerContrasenia(dto);

        verify(entityManager).createStoredProcedureQuery("dbo.SP_ActualizarPassword");
        verify(storedProcedureQuery).setParameter("nueva_contrasenia", "NuevaClave1$");
        verify(storedProcedureQuery).setParameter("codigo_sms", "123456");
        verify(storedProcedureQuery).execute();
    }

    /**
     * Caso de prueba: CP-16 [Seguridad RSA-OAEP]: Login rechaza contraseña enviada en texto plano sin cifrar.
     */
    @Test
    @DisplayName("CP-16 [Seguridad RSA-OAEP]: Login rechaza contraseña enviada en texto plano sin cifrar")
    void testLoginRechazaTextoPlano() {
        LoginRequest loginReq = new LoginRequest("76543210@skillup.pe", "Abc123$..");

        assertThrows(RuntimeException.class, () -> {
            authService.validarLogin(loginReq);
        });
    }

    /**
     * Caso de prueba: CP-09 [Negativo]: Registro falla si la fecha de nacimiento es actual/futura o menor de 12 años.
     */
    @Test
    @DisplayName("CP-09 [Negativo]: Registro falla si la fecha de nacimiento es actual/futura o menor de 12 años")
    void testRegistroFechaNacimientoActualOFutura() {
        when(storedProcedureQuery.getOutputParameterValue("resultado")).thenReturn(-1);
        when(storedProcedureQuery.getOutputParameterValue("mensaje"))
            .thenReturn("The INSERT statement conflicted with the CHECK constraint 'CK_Persona_FechaNacimiento'.");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            authService.registrarUsuario(requestValido);
        });

        assertTrue(ex.getMessage().contains("La fecha de nacimiento no puede ser la fecha actual ni una fecha futura"));
    }

    /**
     * Caso de prueba: CP-10 [Seguridad / Integridad]: Falla si el DNI ya existe en la base de datos (UQ_Persona_Dni).
     */
    @Test
    @DisplayName("CP-10 [Seguridad / Integridad]: Falla si el DNI ya existe en la base de datos (UQ_Persona_Dni)")
    void testRegistroDniDuplicado() {
        when(storedProcedureQuery.getOutputParameterValue("resultado")).thenReturn(-1);
        when(storedProcedureQuery.getOutputParameterValue("mensaje"))
            .thenReturn("Violation of UNIQUE KEY constraint 'UQ_Persona_Dni'. Cannot insert duplicate key.");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            authService.registrarUsuario(requestValido);
        });

        assertTrue(ex.getMessage().contains("El número de DNI ingresado ya se encuentra registrado"));
    }

    /**
     * Caso de prueba: CP-11 [Integridad]: Falla si el nombre y apellido ya existen en la base de datos (UQ_Persona_NombreApellido).
     */
    @Test
    @DisplayName("CP-11 [Integridad]: Falla si el nombre y apellido ya existen en la base de datos (UQ_Persona_NombreApellido)")
    void testRegistroNombreApellidoDuplicado() {
        when(storedProcedureQuery.getOutputParameterValue("resultado")).thenReturn(-1);
        when(storedProcedureQuery.getOutputParameterValue("mensaje"))
            .thenReturn("Violation of UNIQUE KEY constraint 'UQ_Persona_NombreApellido'. Cannot insert duplicate key.");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            authService.registrarUsuario(requestValido);
        });

        assertTrue(ex.getMessage().contains("Ya existe una persona registrada con los mismos nombres y apellidos"));
    }

    /**
     * Caso de prueba: CP-12 [Login]: Validación de login exitosa mediante SP_ValidarLogin con Hash SHA2_512.
     */
    @Test
    @DisplayName("CP-12 [Login]: Validación de login exitosa mediante SP_ValidarLogin con Hash SHA2_512")
    void testLoginExitoso() {
        when(storedProcedureQuery.getOutputParameterValue("es_valido")).thenReturn(true);
        when(storedProcedureQuery.getOutputParameterValue("id_usuario")).thenReturn(10);
        when(storedProcedureQuery.getOutputParameterValue("id_persona")).thenReturn(20);
        when(storedProcedureQuery.getOutputParameterValue("rol")).thenReturn("estudiante");
        when(storedProcedureQuery.getOutputParameterValue("nombre_completo")).thenReturn("Carlos Mendoza");
        when(storedProcedureQuery.getOutputParameterValue("usuario_retorno")).thenReturn("76543210@skillup.pe");
        when(storedProcedureQuery.getOutputParameterValue("id_rol_especifico")).thenReturn(5);

        LoginRequest loginReq = new LoginRequest("76543210@skillup.pe", cifrar("123456"));
        LoginResponse response = authService.validarLogin(loginReq);

        assertNotNull(response);
        assertEquals("76543210@skillup.pe", response.getUsername());
        assertEquals("estudiante", response.getRol());
        assertEquals("Carlos Mendoza", response.getNombreCompleto());
        assertEquals(10, response.getIdUsuario());
        assertEquals(20, response.getIdPersona());
        assertEquals(5, response.getIdRolEspecifico());
        assertNotNull(response.getToken());
        assertEquals(3, response.getToken().split("\\.").length);
        var claims = jwtTokenService.validateAndParse(response.getToken());
        assertTrue(claims.isPresent());
        assertEquals("76543210@skillup.pe", claims.get().username());
        assertEquals("estudiante", claims.get().rol());
        assertEquals(10, claims.get().idUsuario());
        assertEquals(20, claims.get().idPersona());
        assertEquals(5, claims.get().idRolEspecifico());
    }

    /**
     * Caso de prueba: CP-13 [Login Negativo]: Login falla si la base de datos rechaza credenciales.
     */
    @Test
    @DisplayName("CP-13 [Login Negativo]: Login falla si la base de datos rechaza credenciales")
    void testLoginCredencialesIncorrectas() {
        when(storedProcedureQuery.getOutputParameterValue("es_valido")).thenReturn(false);
        when(storedProcedureQuery.getOutputParameterValue("mensaje")).thenReturn("Credenciales incorrectas.");

        LoginRequest loginReq = new LoginRequest("76543210@skillup.pe", cifrar("clave_errada"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            authService.validarLogin(loginReq);
        });

        assertEquals("Credenciales incorrectas.", ex.getMessage());
    }

    /**
     * Caso de prueba: CP-13b [Login Bloqueo]: Login falla con TooManyLoginAttemptsException si la cuenta fue inactivada temporalmente por 30 minutos.
     */
    @Test
    @DisplayName("CP-13b [Login Bloqueo]: Login falla con TooManyLoginAttemptsException si la cuenta fue inactivada temporalmente por 30 minutos")
    void testLoginCuentaInactivaPorBloqueo() {
        when(storedProcedureQuery.getOutputParameterValue("es_valido")).thenReturn(false);
        when(storedProcedureQuery.getOutputParameterValue("mensaje"))
            .thenReturn("Cuenta inactiva por seguridad durante 30 minutos debido a 3 intentos fallidos.");

        LoginRequest loginReq = new LoginRequest("76543210@skillup.pe", cifrar("clave_errada"));

        TooManyLoginAttemptsException ex = assertThrows(TooManyLoginAttemptsException.class, () -> {
            authService.validarLogin(loginReq);
        });

        assertTrue(ex.getMessage().contains("Cuenta inactiva por seguridad"));
        assertTrue(ex.getMessage().contains("30 minutos"));
        assertEquals(1800L, ex.getRetryAfterSeconds());
    }

    /**
     * Caso de prueba: CP-13c [Login Evaluación]: Cuenta deshabilitada por evaluación final no se clasifica como 429 Too Many Requests.
     */
    @Test
    @DisplayName("CP-13c [Login Evaluación]: Cuenta deshabilitada por evaluación final no se clasifica como 429 Too Many Requests")
    void testLoginCuentaDeshabilitadaPorEvaluacionNoLanza429() {
        when(storedProcedureQuery.getOutputParameterValue("es_valido")).thenReturn(false);
        when(storedProcedureQuery.getOutputParameterValue("mensaje"))
            .thenReturn("Su cuenta ha sido deshabilitada por límite de intentos al rendir la evaluación final.");

        LoginRequest loginReq = new LoginRequest("76543210@skillup.pe", cifrar("clave_errada"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            authService.validarLogin(loginReq);
        });

        assertFalse(ex instanceof TooManyLoginAttemptsException);
        assertTrue(ex.getMessage().contains("deshabilitada"));
    }

    /**
     * Caso de prueba: CP-13d [Login Bloqueo BD]: Si el SP devuelve mensaje genérico pero Usuario tiene bloqueo temporal de 30 min en BD, lanza TooManyLoginAttemptsException.
     */
    @Test
    @DisplayName("CP-13d [Login Bloqueo BD]: Si el SP devuelve mensaje genérico pero Usuario tiene bloqueo temporal de 30 min en BD, lanza TooManyLoginAttemptsException")
    @SuppressWarnings("unchecked")
    void testLoginBloqueoDetectadoEnEntidadUsuario() {
        when(storedProcedureQuery.getOutputParameterValue("es_valido")).thenReturn(false);
        when(storedProcedureQuery.getOutputParameterValue("mensaje")).thenReturn("Credenciales incorrectas.");

        Usuario usuarioBloqueado = new Usuario();
        usuarioBloqueado.setUsername("76543210@skillup.pe");
        usuarioBloqueado.setIntentosFallidos(3);
        usuarioBloqueado.setFecBloqueoHasta(new java.util.Date(System.currentTimeMillis() + 30 * 60 * 1000L));

        TypedQuery<Usuario> typedQuery = org.mockito.Mockito.mock(TypedQuery.class);
        when(entityManager.createQuery(anyString(), org.mockito.ArgumentMatchers.eq(Usuario.class))).thenReturn(typedQuery);
        when(typedQuery.setParameter(anyString(), any())).thenReturn(typedQuery);
        when(typedQuery.getResultList()).thenReturn(java.util.List.of(usuarioBloqueado));

        LoginRequest loginReq = new LoginRequest("76543210@skillup.pe", cifrar("clave_errada"));

        TooManyLoginAttemptsException ex = assertThrows(TooManyLoginAttemptsException.class, () -> {
            authService.validarLogin(loginReq);
        });

        assertTrue(ex.getRetryAfterSeconds() > 0 && ex.getRetryAfterSeconds() <= 1800L);
        assertTrue(ex.getMessage().contains("30 min"));
    }

    /**
     * Caso de prueba: CP-14 [SMS OTP]: Generación exitosa de código SMS OTP.
     */
    @Test
    @DisplayName("CP-14 [SMS OTP]: Generación exitosa de código SMS OTP")
    void testGenerarCodigoSmsExitoso() {
        when(storedProcedureQuery.getOutputParameterValue("resultado")).thenReturn(0);
        when(storedProcedureQuery.getOutputParameterValue("mensaje")).thenReturn("Código SMS generado exitosamente.");
        when(storedProcedureQuery.getOutputParameterValue("codigo_generado")).thenReturn("123456");

        java.util.Map<String, Object> resp = authService.generarCodigoSms("987654321", "REGISTRO", null);

        assertNotNull(resp);
        assertEquals(0, resp.get("resultado"));
        assertFalse(resp.containsKey("codigoSmsSimulado"));
    }

    /**
     * Caso de prueba: CP-15 [SMS OTP Negativo]: Rechaza celular que no cumple formato de 9 dígitos de Perú.
     */
    @Test
    @DisplayName("CP-15 [SMS OTP Negativo]: Rechaza celular que no cumple formato de 9 dígitos de Perú")
    void testGenerarCodigoSmsCelularInvalido() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            authService.generarCodigoSms("12345", "REGISTRO", null);
        });

        assertTrue(ex.getMessage().contains("exactamente 9 dígitos"));
    }

    /**
     * Caso de prueba: CP-17 [H03/H04]: Recuperación automática de contraseña deshabilitada por defecto.
     */
    @Test
    @DisplayName("CP-17 [H03/H04]: Recuperación automática de contraseña deshabilitada por defecto")
    void testRecuperacionDeshabilitadaPorDefecto() {
        RuntimeException ex1 = assertThrows(RuntimeException.class, () -> {
            authService.verificarIdentificadorDetallado("76543210");
        });
        assertTrue(ex1.getMessage().contains("deshabilitada"));

        RecuperarPasswordDTO dto = new RecuperarPasswordDTO();
        dto.setIdentificador("76543210");
        dto.setNuevaContrasenia(cifrar("ClaveSegura#1"));
        dto.setConfirmarContrasenia(cifrar("ClaveSegura#1"));
        dto.setCodigoSms("123456");

        RuntimeException ex2 = assertThrows(RuntimeException.class, () -> {
            authService.restablecerContrasenia(dto);
        });
        assertTrue(ex2.getMessage().contains("deshabilitada"));
    }

    /**
     * Caso de prueba: CP-18 [H03]: Con recuperación habilitada, exige OTP de 6 dígitos obligatorio.
     */
    @Test
    @DisplayName("CP-18 [H03]: Con recuperación habilitada, exige OTP de 6 dígitos obligatorio")
    void testRecuperacionExigeOtpCuandoHabilitada() {
        authService.setPasswordRecoveryEnabled(true);

        RecuperarPasswordDTO dto = new RecuperarPasswordDTO();
        dto.setIdentificador("76543210");
        dto.setNuevaContrasenia(cifrar("ClaveSegura#1"));
        dto.setConfirmarContrasenia(cifrar("ClaveSegura#1"));
        dto.setCodigoSms(null);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            authService.restablecerContrasenia(dto);
        });
        assertTrue(ex.getMessage().contains("6 dígitos es obligatorio"));
    }

    /**
     * Caso de prueba: CP-19 [H04]: Con recuperación habilitada, verificarIdentificadorDetallado nunca expone el celular completo.
     */
    @Test
    @DisplayName("CP-19 [H04]: Con recuperación habilitada, verificarIdentificadorDetallado nunca expone el celular completo")
    @SuppressWarnings("unchecked")
    void testVerificarIdentificadorNoExponeCelularPlano() {
        authService.setPasswordRecoveryEnabled(true);

        Usuario u = new Usuario();
        u.setUsername("76543210@skillup.pe");
        u.setIdPersona(20);

        Persona p = new Persona();
        p.setIdPersona(20);
        p.setCelular("987654321");

        TypedQuery<Usuario> typedQuery = org.mockito.Mockito.mock(TypedQuery.class);
        when(entityManager.createQuery(anyString(), org.mockito.ArgumentMatchers.eq(Usuario.class))).thenReturn(typedQuery);
        when(typedQuery.setParameter(anyString(), any())).thenReturn(typedQuery);
        when(typedQuery.getResultList()).thenReturn(java.util.List.of(u));
        when(entityManager.find(Persona.class, 20)).thenReturn(p);

        java.util.Map<String, Object> resp = authService.verificarIdentificadorDetallado("76543210@skillup.pe");

        assertTrue((Boolean) resp.get("tieneCelular"));
        assertEquals("987***321", resp.get("celularEnmascarado"));
        assertFalse(resp.containsKey("celular"));
    }

    /**
     * Caso de prueba: CP-20 [H12]: Login híbrido valida cuenta BCrypt directamente, emite JWT y respeta bloqueo al 3er fallo.
     */
    @Test
    @DisplayName("CP-20 [H12]: Login híbrido valida cuenta BCrypt directamente, emite JWT y respeta bloqueo al 3er fallo")
    @SuppressWarnings("unchecked")
    void testLoginHibridoBcryptYBloqueoAtomico() {
        String hashBcrypt = passwordSecurityService.hashear("ClaveBcrypt#1");
        Usuario u = new Usuario();
        u.setIdUsuario(77);
        u.setIdPersona(88);
        u.setUsername("bcrypt@skillup.pe");
        u.setRol("estudiante");
        u.setContrasenia(hashBcrypt);
        u.setIntentosFallidos(0);

        Persona p = new Persona();
        p.setIdPersona(88);
        p.setNombres("Ana");
        p.setApellidos("Torres");
        p.setEstado(1);

        Estudiante est = new Estudiante();
        est.setIdEstudiante(99);
        est.setIdPersona(88);
        est.setEstado(1);

        TypedQuery<Usuario> qUser = org.mockito.Mockito.mock(TypedQuery.class);
        when(entityManager.createQuery(
                "SELECT u FROM Usuario u WHERE LOWER(u.username) = LOWER(:username)", Usuario.class))
                .thenReturn(qUser);
        when(qUser.setParameter(anyString(), any())).thenReturn(qUser);
        when(qUser.getResultList()).thenReturn(java.util.List.of(u));
        when(entityManager.find(Persona.class, 88)).thenReturn(p);

        TypedQuery<Estudiante> qEst = org.mockito.Mockito.mock(TypedQuery.class);
        when(entityManager.createQuery(
                "SELECT e FROM Estudiante e WHERE e.idPersona = :idp", Estudiante.class))
                .thenReturn(qEst);
        when(qEst.setParameter(anyString(), any())).thenReturn(qEst);
        when(qEst.getResultList()).thenReturn(java.util.List.of(est));

        // 1. Login correcto -> emite JWT sin invocar SP_ValidarLogin
        LoginResponse ok = authService.validarLogin(new LoginRequest("bcrypt@skillup.pe", cifrar("ClaveBcrypt#1")), "10.1.1.1");
        assertEquals("bcrypt@skillup.pe", ok.getUsername());
        assertEquals("Ana Torres", ok.getNombreCompleto());
        assertEquals(99, ok.getIdRolEspecifico());
        assertNotNull(ok.getToken());

        // 2. Fallo en el 3er intento -> llama registro atómico y lanza TooManyLoginAttemptsException (429)
        u.setIntentosFallidos(2);
        assertThrows(TooManyLoginAttemptsException.class, () ->
                authService.validarLogin(new LoginRequest("bcrypt@skillup.pe", cifrar("ClaveErrada#1")), "10.1.1.1"));
        verify(usuarioRepository).registrarFalloLoginAtomico(org.mockito.ArgumentMatchers.eq(77), any(), any());
    }

    /**
     * Caso de prueba: CP-21 [H11]: Rate limit por IP bloquea con 429 al superar intentos fallidos desde la misma IP.
     */
    @Test
    @DisplayName("CP-21 [H11]: Rate limit por IP bloquea con 429 al superar intentos fallidos desde la misma IP")
    void testRateLimitPorIpEnLogin() {
        authService.setLoginIpMaxAttempts(2);
        when(storedProcedureQuery.getOutputParameterValue("es_valido")).thenReturn(false);
        when(storedProcedureQuery.getOutputParameterValue("mensaje")).thenReturn("Credenciales incorrectas.");

        assertThrows(RuntimeException.class, () ->
                authService.validarLogin(new LoginRequest("u1@skillup.pe", cifrar("Mal#1234")), "198.51.100.7"));
        assertThrows(RuntimeException.class, () ->
                authService.validarLogin(new LoginRequest("u2@skillup.pe", cifrar("Mal#1234")), "198.51.100.7"));

        // 3er intento desde la misma IP -> 429 TooManyLoginAttemptsException
        TooManyLoginAttemptsException ex = assertThrows(TooManyLoginAttemptsException.class, () ->
                authService.validarLogin(new LoginRequest("u3@skillup.pe", cifrar("Mal#1234")), "198.51.100.7"));
        assertTrue(ex.getRetryAfterSeconds() > 0);
    }

    /**
     * Caso de prueba: CP-22 [H12]: Migración progresiva condicional al iniciar sesión no bloquea si falla el guardado.
     */
    @Test
    @DisplayName("CP-22 [H12]: Migración progresiva condicional al iniciar sesión no bloquea si falla el guardado")
    @SuppressWarnings("unchecked")
    void testMigracionProgresivaSinBloquearAcceso() {
        authService.setMigrateOnLogin(true);

        Usuario legacy = new Usuario();
        legacy.setIdUsuario(10);
        legacy.setIdPersona(20);
        legacy.setUsername("76543210@skillup.pe");
        legacy.setContrasenia("salt:sha512legacyhash");

        TypedQuery<Usuario> qUser = org.mockito.Mockito.mock(TypedQuery.class);
        when(entityManager.createQuery(
                "SELECT u FROM Usuario u WHERE LOWER(u.username) = LOWER(:username)", Usuario.class))
                .thenReturn(qUser);
        when(qUser.setParameter(anyString(), any())).thenReturn(qUser);
        when(qUser.getResultList()).thenReturn(java.util.List.of(legacy));

        when(storedProcedureQuery.getOutputParameterValue("es_valido")).thenReturn(true);
        when(storedProcedureQuery.getOutputParameterValue("id_usuario")).thenReturn(10);
        when(storedProcedureQuery.getOutputParameterValue("id_persona")).thenReturn(20);
        when(storedProcedureQuery.getOutputParameterValue("rol")).thenReturn("estudiante");
        when(storedProcedureQuery.getOutputParameterValue("nombre_completo")).thenReturn("Carlos Mendoza");
        when(storedProcedureQuery.getOutputParameterValue("usuario_retorno")).thenReturn("76543210@skillup.pe");
        when(storedProcedureQuery.getOutputParameterValue("id_rol_especifico")).thenReturn(5);

        when(usuarioRepository.actualizarPasswordSiCoincide(
                org.mockito.ArgumentMatchers.eq(10),
                org.mockito.ArgumentMatchers.eq("salt:sha512legacyhash"),
                anyString()))
                .thenThrow(new RuntimeException("Error transitorio BD"));

        // Aunque falle el guardado del hash BCrypt, el login válido NO se bloquea
        LoginResponse resp = authService.validarLogin(new LoginRequest("76543210@skillup.pe", cifrar("123456")), "10.2.2.2");
        assertNotNull(resp.getToken());
        verify(usuarioRepository).actualizarPasswordSiCoincide(
                org.mockito.ArgumentMatchers.eq(10),
                org.mockito.ArgumentMatchers.eq("salt:sha512legacyhash"),
                anyString());
    }
}
