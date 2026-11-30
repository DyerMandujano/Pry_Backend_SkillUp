package com.skillup.api.rest.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillup.api.rest.dtos.LoginRequest;
import com.skillup.api.rest.dtos.LoginResponse;
import com.skillup.api.rest.dtos.RegistroRequest;
import com.skillup.api.rest.exception.TooManyLoginAttemptsException;
import com.skillup.api.rest.service.AuthService;
import com.skillup.api.rest.service.RsaCryptoService;

/**
 * Suite de pruebas unitarias para validar el comportamiento de Auth Controller.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    /** Dependencia o dato de prueba para mock mvc. */
    private MockMvc mockMvc;

    /** Dependencia o dato de prueba para auth service. */
    @Mock
    private AuthService authService;

    /** Dependencia o dato de prueba para rsa crypto service. */
    @Mock
    private RsaCryptoService rsaCryptoService;

    /** Dependencia o dato de prueba para auth controller. */
    @InjectMocks
    private AuthController authController;

    /** Dependencia o dato de prueba para object mapper. */
    private ObjectMapper objectMapper;

    /**
     * Prueba unitaria: Asigna up.
     */
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
        objectMapper = new ObjectMapper();
    }

    /**
     * Caso de prueba: REST-AUTH-01: POST /api/auth/login exitoso retorna 200 OK y token.
     */
    @Test
    @DisplayName("REST-AUTH-01: POST /api/auth/login exitoso retorna 200 OK y token")
    void testLogin_Exitoso() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setUsername("juan123");
        req.setContrasenia("123456");

        LoginResponse resp = new LoginResponse(
            "juan123",
            "estudiante",
            "Juan Pérez",
            "jwt-sample-token",
            1,
            20,
            10
        );

        when(authService.validarLogin(any(LoginRequest.class), any())).thenReturn(resp);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-sample-token"))
                .andExpect(jsonPath("$.username").value("juan123"))
                .andExpect(jsonPath("$.rol").value("estudiante"));
    }

    /**
     * Caso de prueba: REST-AUTH-02 [Negativo]: POST /api/auth/login con credenciales inválidas retorna 401 Unauthorized.
     */
    @Test
    @DisplayName("REST-AUTH-02 [Negativo]: POST /api/auth/login con credenciales inválidas retorna 401 Unauthorized")
    void testLogin_Invalido() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setUsername("usuario_invalido");
        req.setContrasenia("clave_incorrecta");

        when(authService.validarLogin(any(LoginRequest.class), any()))
                .thenThrow(new RuntimeException("Credenciales incorrectas"));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Credenciales incorrectas"));
    }

    /**
     * Caso de prueba: REST-AUTH-02b [Negativo]: POST /api/auth/login tras 3 intentos fallidos retorna 429 Too Many Requests.
     */
    @Test
    @DisplayName("REST-AUTH-02b [Negativo]: POST /api/auth/login tras 3 intentos fallidos retorna 429 Too Many Requests")
    void testLogin_BloqueadoPorIntentos_Retorna429() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setUsername("juan123");
        req.setContrasenia("clave_incorrecta");

        String msgBloqueo = "Cuenta bloqueada por varios intentos, inténtelo nuevamente en 30 min.";
        when(authService.validarLogin(any(LoginRequest.class), any()))
                .thenThrow(new TooManyLoginAttemptsException(msgBloqueo, 1800L));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "1800"))
                .andExpect(content().string(msgBloqueo));
    }

    /**
     * Caso de prueba: REST-AUTH-03: POST /api/auth/registrar exitoso retorna 200 OK.
     */
    @Test
    @DisplayName("REST-AUTH-03: POST /api/auth/registrar exitoso retorna 200 OK")
    void testRegistrar_Exitoso() throws Exception {
        RegistroRequest req = new RegistroRequest();

        mockMvc.perform(post("/api/auth/registrar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(content().string("Usuario registrado exitosamente"));
    }

    /**
     * Caso de prueba: REST-AUTH-04 [Negativo]: POST /api/auth/registrar con error de negocio retorna 400 Bad Request.
     */
    @Test
    @DisplayName("REST-AUTH-04 [Negativo]: POST /api/auth/registrar con error de negocio retorna 400 Bad Request")
    void testRegistrar_FallaNegocio() throws Exception {
        RegistroRequest req = new RegistroRequest();

        doThrow(new RuntimeException("El DNI ya se encuentra registrado")).when(authService).registrarUsuario(any(RegistroRequest.class));

        mockMvc.perform(post("/api/auth/registrar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("El DNI ya se encuentra registrado"));
    }

    /**
     * Caso de prueba: REST-AUTH-05: POST /api/auth/registrar-admin sin permisos retorna 403 Forbidden.
     */
    @Test
    @DisplayName("REST-AUTH-05: POST /api/auth/registrar-admin sin permisos retorna 403 Forbidden")
    void testRegistrarAdmin_SinPermiso() throws Exception {
        RegistroRequest req = new RegistroRequest();

        doThrow(new RuntimeException("Solo un administrador puede ejecutar esta acción"))
                .when(authService).registrarAdmin(any(RegistroRequest.class), eq("estudiante"));

        mockMvc.perform(post("/api/auth/registrar-admin")
                .header("X-User-Role", "estudiante")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Solo un administrador puede ejecutar esta acción"));
    }

    /**
     * Caso de prueba: REST-AUTH-06: POST /api/auth/recuperar-password/verificar retorna datos del usuario.
     */
    @Test
    @DisplayName("REST-AUTH-06: POST /api/auth/recuperar-password/verificar retorna datos del usuario")
    void testVerificarIdentificador_Exitoso() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("identificador", "72345678");

        Map<String, Object> detalle = new HashMap<>();
        detalle.put("username", "carlos_g");

        when(authService.verificarIdentificadorDetallado("72345678")).thenReturn(detalle);

        mockMvc.perform(post("/api/auth/recuperar-password/verificar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("carlos_g"))
                .andExpect(jsonPath("$.mensaje").value("Usuario verificado exitosamente"));
    }

    /**
     * Caso de prueba: REST-AUTH-07: GET /api/auth/public-key retorna la llave pública RSA-OAEP y serverTime.
     */
    @Test
    @DisplayName("REST-AUTH-07: GET /api/auth/public-key retorna la llave pública RSA-OAEP y serverTime")
    void testObtenerLlavePublica() throws Exception {
        when(rsaCryptoService.getPublicKeyBase64()).thenReturn("MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8A");

        mockMvc.perform(get("/api/auth/public-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicKey").value("MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8A"))
                .andExpect(jsonPath("$.algorithm").value("RSA-OAEP-256"))
                .andExpect(jsonPath("$.serverTime").isNumber());
    }
}
