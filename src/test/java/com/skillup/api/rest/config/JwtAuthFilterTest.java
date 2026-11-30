package com.skillup.api.rest.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.skillup.api.rest.service.JwtTokenService;

/**
 * Suite de pruebas unitarias para validar el comportamiento de Jwt Auth Filter.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
public class JwtAuthFilterTest {

    /** Dependencia o dato de prueba para jwt token service. */
    private JwtTokenService jwtTokenService;
    /** Dependencia o dato de prueba para filter. */
    private JwtAuthFilter filter;

    /**
     * Prueba unitaria: Asigna up.
     */
    @BeforeEach
    void setUp() {
        jwtTokenService = new JwtTokenService("ClaveSecretaDePruebaParaJwtAuthFilter2026!", 3_600_000L);
        filter = new JwtAuthFilter(jwtTokenService);
    }

    /**
     * Caso de prueba: RBAC-01: Permite rutas públicas sin token (catálogo de cursos, login, uploads).
     */
    @Test
    @DisplayName("RBAC-01: Permite rutas públicas sin token (catálogo de cursos, login, uploads)")
    void testPublicRoutesAllowedWithoutToken() throws Exception {
        for (String[] route : new String[][] {
                { "GET", "/api/cursos" },
                { "GET", "/api/cursos/2137" },
                { "GET", "/api/cursos/2137/resenias" },
                { "POST", "/api/auth/login" },
                { "GET", "/uploads/portada.png" }
        }) {
            MockHttpServletRequest req = new MockHttpServletRequest(route[0], route[1]);
            MockHttpServletResponse res = new MockHttpServletResponse();
            MockFilterChain chain = new MockFilterChain();

            filter.doFilter(req, res, chain);

            assertEquals(200, res.getStatus(), "Falló ruta pública: " + route[0] + " " + route[1]);
            assertNotNull(chain.getRequest(), "La petición debió continuar por la cadena de filtros");
        }
    }

    /**
     * Caso de prueba: RBAC-02: /api/admin/** exige JWT (401 sin token) y rol admin (403 para estudiante/docente, 200 para admin).
     */
    @Test
    @DisplayName("RBAC-02: /api/admin/** exige JWT (401 sin token) y rol admin (403 para estudiante/docente, 200 para admin)")
    void testAdminEndpointsProtection() throws Exception {
        // Sin token -> 401
        MockHttpServletRequest reqAnon = new MockHttpServletRequest("GET", "/api/admin/solicitudes-pago");
        MockHttpServletResponse resAnon = new MockHttpServletResponse();
        filter.doFilter(reqAnon, resAnon, new MockFilterChain());
        assertEquals(401, resAnon.getStatus());

        // Estudiante -> 403
        String studentJwt = jwtTokenService.generateToken(1, 10, "est@skillup.pe", "estudiante", 50);
        MockHttpServletRequest reqEst = new MockHttpServletRequest("GET", "/api/admin/solicitudes-pago");
        reqEst.addHeader("Authorization", "Bearer " + studentJwt);
        MockHttpServletResponse resEst = new MockHttpServletResponse();
        filter.doFilter(reqEst, resEst, new MockFilterChain());
        assertEquals(403, resEst.getStatus());

        // Docente -> 403
        String docJwt = jwtTokenService.generateToken(2, 20, "doc@skillup.pe", "docente", 30);
        MockHttpServletRequest reqDoc = new MockHttpServletRequest("GET", "/api/admin/usuarios");
        reqDoc.addHeader("Authorization", "Bearer " + docJwt);
        MockHttpServletResponse resDoc = new MockHttpServletResponse();
        filter.doFilter(reqDoc, resDoc, new MockFilterChain());
        assertEquals(403, resDoc.getStatus());

        // Admin -> 200
        String adminJwt = jwtTokenService.generateToken(3, 30, "admin@skillup.edu.pe", "admin", null);
        MockHttpServletRequest reqAdmin = new MockHttpServletRequest("GET", "/api/admin/solicitudes-pago");
        reqAdmin.addHeader("Authorization", "Bearer " + adminJwt);
        MockHttpServletResponse resAdmin = new MockHttpServletResponse();
        MockFilterChain chainAdmin = new MockFilterChain();
        filter.doFilter(reqAdmin, resAdmin, chainAdmin);
        assertEquals(200, resAdmin.getStatus());
        assertNotNull(chainAdmin.getRequest());
    }

    /**
     * Caso de prueba: RBAC-03 [H05]: Bloquea /api/respuestas, /api/opcionpreguntas y /api/cursos/upload para estudiantes.
     */
    @Test
    @DisplayName("RBAC-03 [H05]: Bloquea /api/respuestas, /api/opcionpreguntas y /api/cursos/upload para estudiantes")
    void testBlockExamTamperingAndUploadsForStudent() throws Exception {
        String studentJwt = jwtTokenService.generateToken(1, 10, "est@skillup.pe", "estudiante", 50);

        for (String[] route : new String[][] {
                { "POST", "/api/respuestas" },
                { "GET", "/api/opcionpreguntas" },
                { "GET", "/api/preguntas" },
                { "POST", "/api/cursos/upload" }
        }) {
            MockHttpServletRequest req = new MockHttpServletRequest(route[0], route[1]);
            req.addHeader("Authorization", "Bearer " + studentJwt);
            MockHttpServletResponse res = new MockHttpServletResponse();
            filter.doFilter(req, res, new MockFilterChain());
            assertEquals(403, res.getStatus(), "Debió bloquear " + route[0] + " " + route[1]);
        }

        // Docente sí puede gestionar opciones y subir portada de curso
        String docJwt = jwtTokenService.generateToken(2, 20, "doc@skillup.pe", "docente", 30);
        MockHttpServletRequest reqUpload = new MockHttpServletRequest("POST", "/api/cursos/upload");
        reqUpload.addHeader("Authorization", "Bearer " + docJwt);
        MockHttpServletResponse resUpload = new MockHttpServletResponse();
        MockFilterChain chainUpload = new MockFilterChain();
        filter.doFilter(reqUpload, resUpload, chainUpload);
        assertEquals(200, resUpload.getStatus());
        assertNotNull(chainUpload.getRequest());
    }

    /**
     * Caso de prueba: RBAC-04 [IDOR]: Bloquea acceso a perfil y certificados de otro usuario/estudiante con 403.
     */
    @Test
    @DisplayName("RBAC-04 [IDOR]: Bloquea acceso a perfil y certificados de otro usuario/estudiante con 403")
    void testIdorOwnershipChecks() throws Exception {
        String studentJwt = jwtTokenService.generateToken(1, 10, "est@skillup.pe", "estudiante", 50);

        // Perfil propio (idPersona=10) -> 200
        MockHttpServletRequest ownProfile = new MockHttpServletRequest("GET", "/api/usuarios/perfil/10");
        ownProfile.addHeader("Authorization", "Bearer " + studentJwt);
        MockHttpServletResponse ownProfileRes = new MockHttpServletResponse();
        MockFilterChain ownProfileChain = new MockFilterChain();
        filter.doFilter(ownProfile, ownProfileRes, ownProfileChain);
        assertEquals(200, ownProfileRes.getStatus());
        assertNotNull(ownProfileChain.getRequest());

        // Perfil ajeno (idPersona=99) -> 403
        MockHttpServletRequest otherProfile = new MockHttpServletRequest("GET", "/api/usuarios/perfil/99");
        otherProfile.addHeader("Authorization", "Bearer " + studentJwt);
        MockHttpServletResponse otherProfileRes = new MockHttpServletResponse();
        filter.doFilter(otherProfile, otherProfileRes, new MockFilterChain());
        assertEquals(403, otherProfileRes.getStatus());

        // Certificados ajenos (idEstudiante=99) -> 403
        MockHttpServletRequest otherCert = new MockHttpServletRequest("GET", "/api/certificados/estudiante/99");
        otherCert.addHeader("Authorization", "Bearer " + studentJwt);
        MockHttpServletResponse otherCertRes = new MockHttpServletResponse();
        filter.doFilter(otherCert, otherCertRes, new MockFilterChain());
        assertEquals(403, otherCertRes.getStatus());

        // Certificados propios (idEstudiante=50) -> 200
        MockHttpServletRequest ownCert = new MockHttpServletRequest("GET", "/api/certificados/estudiante/50");
        ownCert.addHeader("Authorization", "Bearer " + studentJwt);
        MockHttpServletResponse ownCertRes = new MockHttpServletResponse();
        MockFilterChain ownCertChain = new MockFilterChain();
        filter.doFilter(ownCert, ownCertRes, ownCertChain);
        assertEquals(200, ownCertRes.getStatus());
        assertTrue(ownCertChain.getRequest() != null);
    }

    /**
     * Caso de prueba: RBAC-05 [H08]: Protege /uploads/pago_* con JWT (401 anónimo, 403 docente) dejando portadas públicas.
     */
    @Test
    @DisplayName("RBAC-05 [H08]: Protege /uploads/pago_* con JWT (401 anónimo, 403 docente) dejando portadas públicas")
    void testPaymentVoucherUploadProtection() throws Exception {
        // Sin token -> 401
        MockHttpServletRequest reqAnon = new MockHttpServletRequest("GET", "/uploads/pago_123_voucher.png");
        MockHttpServletResponse resAnon = new MockHttpServletResponse();
        filter.doFilter(reqAnon, resAnon, new MockFilterChain());
        assertEquals(401, resAnon.getStatus());

        // Docente -> 403
        String docJwt = jwtTokenService.generateToken(2, 20, "doc@skillup.pe", "docente", 30);
        MockHttpServletRequest reqDoc = new MockHttpServletRequest("GET", "/uploads/pago_123_voucher.png");
        reqDoc.addHeader("Authorization", "Bearer " + docJwt);
        MockHttpServletResponse resDoc = new MockHttpServletResponse();
        filter.doFilter(reqDoc, resDoc, new MockFilterChain());
        assertEquals(403, resDoc.getStatus());

        // Estudiante y Admin pasan el filtro (el ownership específico lo valida FileUploadController)
        String studentJwt = jwtTokenService.generateToken(1, 10, "est@skillup.pe", "estudiante", 50);
        MockHttpServletRequest reqEst = new MockHttpServletRequest("GET", "/uploads/pago_123_voucher.png");
        reqEst.addHeader("Authorization", "Bearer " + studentJwt);
        MockHttpServletResponse resEst = new MockHttpServletResponse();
        MockFilterChain chainEst = new MockFilterChain();
        filter.doFilter(reqEst, resEst, chainEst);
        assertEquals(200, resEst.getStatus());
        assertNotNull(chainEst.getRequest());

        String adminJwt = jwtTokenService.generateToken(3, 30, "admin@skillup.edu.pe", "admin", null);
        MockHttpServletRequest reqAdmin = new MockHttpServletRequest("GET", "/uploads/pago_123_voucher.png");
        reqAdmin.addHeader("Authorization", "Bearer " + adminJwt);
        MockHttpServletResponse resAdmin = new MockHttpServletResponse();
        MockFilterChain chainAdmin = new MockFilterChain();
        filter.doFilter(reqAdmin, resAdmin, chainAdmin);
        assertEquals(200, resAdmin.getStatus());
        assertNotNull(chainAdmin.getRequest());
    }

    /**
     * Caso de prueba: RBAC-06 [H21]: /api/lecciones/transcripcion-youtube restringido a docente y admin.
     */
    @Test
    @DisplayName("RBAC-06 [H21]: /api/lecciones/transcripcion-youtube restringido a docente y admin")
    void testYoutubeTranscriptEndpointRestricted() throws Exception {
        String studentJwt = jwtTokenService.generateToken(1, 10, "est@skillup.pe", "estudiante", 50);
        MockHttpServletRequest reqEst = new MockHttpServletRequest("GET", "/api/lecciones/transcripcion-youtube");
        reqEst.addHeader("Authorization", "Bearer " + studentJwt);
        MockHttpServletResponse resEst = new MockHttpServletResponse();
        filter.doFilter(reqEst, resEst, new MockFilterChain());
        assertEquals(403, resEst.getStatus());

        String docJwt = jwtTokenService.generateToken(2, 20, "doc@skillup.pe", "docente", 30);
        MockHttpServletRequest reqDoc = new MockHttpServletRequest("GET", "/api/lecciones/transcripcion-youtube");
        reqDoc.addHeader("Authorization", "Bearer " + docJwt);
        MockHttpServletResponse resDoc = new MockHttpServletResponse();
        MockFilterChain chainDoc = new MockFilterChain();
        filter.doFilter(reqDoc, resDoc, chainDoc);
        assertEquals(200, resDoc.getStatus());
        assertNotNull(chainDoc.getRequest());
    }

    /**
     * Caso de prueba: RBAC-07 [HU-22 Correo OTP]: /recuperar-password/solicitar es público y /cambiar-password exige JWT.
     */
    @Test
    @DisplayName("RBAC-07 [HU-22 Correo OTP]: /recuperar-password/solicitar es público y /cambiar-password exige JWT")
    void testRecoveryAndAuthenticatedPasswordChangeRoutes() throws Exception {
        MockHttpServletRequest reqSolicitar = new MockHttpServletRequest("POST", "/api/auth/recuperar-password/solicitar");
        MockHttpServletResponse resSolicitar = new MockHttpServletResponse();
        MockFilterChain chainSolicitar = new MockFilterChain();
        filter.doFilter(reqSolicitar, resSolicitar, chainSolicitar);
        assertEquals(200, resSolicitar.getStatus());
        assertNotNull(chainSolicitar.getRequest());

        MockHttpServletRequest reqCambiarAnon = new MockHttpServletRequest("POST", "/api/auth/cambiar-password");
        MockHttpServletResponse resCambiarAnon = new MockHttpServletResponse();
        filter.doFilter(reqCambiarAnon, resCambiarAnon, new MockFilterChain());
        assertEquals(401, resCambiarAnon.getStatus());

        String studentJwt = jwtTokenService.generateToken(1, 10, "est@skillup.pe", "estudiante", 50);
        MockHttpServletRequest reqCambiarAuth = new MockHttpServletRequest("POST", "/api/auth/cambiar-password");
        reqCambiarAuth.addHeader("Authorization", "Bearer " + studentJwt);
        MockHttpServletResponse resCambiarAuth = new MockHttpServletResponse();
        MockFilterChain chainCambiarAuth = new MockFilterChain();
        filter.doFilter(reqCambiarAuth, resCambiarAuth, chainCambiarAuth);
        assertEquals(200, resCambiarAuth.getStatus());
        assertNotNull(chainCambiarAuth.getRequest());
    }
}
