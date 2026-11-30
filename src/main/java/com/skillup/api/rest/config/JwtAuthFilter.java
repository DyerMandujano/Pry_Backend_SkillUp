package com.skillup.api.rest.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.skillup.api.rest.service.JwtTokenService;
import com.skillup.api.rest.service.JwtTokenService.JwtClaims;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro global de autenticación JWT y control de acceso basado en roles (RBAC + Ownership)
 * para todos los endpoints /api/** (OWASP ASVS V2 y V4).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 2)
public class JwtAuthFilter extends OncePerRequestFilter {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    /** Referencia configurada para attr jwt claims. */
    public static final String ATTR_JWT_CLAIMS = "jwtClaims";

    /** Referencia configurada para pat upload pago. */
    private static final Pattern PAT_UPLOAD_PAGO = Pattern.compile("^/uploads/(?:[a-f0-9]{8}_)?pago_.+", Pattern.CASE_INSENSITIVE);

    /** Referencia configurada para pat cursos id. */
    private static final Pattern PAT_CURSOS_ID = Pattern.compile("^/api/cursos/(\\d+)$");
    /** Referencia configurada para pat cursos resenias. */
    private static final Pattern PAT_CURSOS_RESENIAS = Pattern.compile("^/api/cursos/(\\d+)/resenias$");
    /** Referencia configurada para pat cursos docente. */
    private static final Pattern PAT_CURSOS_DOCENTE = Pattern.compile("^/api/cursos/docente/(\\d+)$");
    /** Referencia configurada para pat cursos mat est. */
    private static final Pattern PAT_CURSOS_MAT_EST = Pattern.compile("^/api/cursos/matricula/estudiante/(\\d+)$");
    /** Referencia configurada para pat cursos nomat est. */
    private static final Pattern PAT_CURSOS_NOMAT_EST = Pattern.compile("^/api/cursos/no-matricula/(\\d+)$");

    /** Referencia configurada para pat secciones curso. */
    private static final Pattern PAT_SECCIONES_CURSO = Pattern.compile("^/api/secciones/curso/(\\d+)$");
    /** Referencia configurada para pat secciones curso ac. */
    private static final Pattern PAT_SECCIONES_CURSO_AC = Pattern.compile("^/api/secciones/cursoAC/(\\d+)$");
    /** Referencia configurada para pat secciones id. */
    private static final Pattern PAT_SECCIONES_ID = Pattern.compile("^/api/secciones/seccion/(\\d+)$");

    /** Referencia configurada para pat lecciones seccion. */
    private static final Pattern PAT_LECCIONES_SECCION = Pattern.compile("^/api/lecciones/seccion/(\\d+)$");
    /** Referencia configurada para pat lecciones id. */
    private static final Pattern PAT_LECCIONES_ID = Pattern.compile("^/api/lecciones/(\\d+)$");
    /** Referencia configurada para pat lecciones transcripcion. */
    private static final Pattern PAT_LECCIONES_TRANSCRIPCION = Pattern.compile("^/api/lecciones/(\\d+)/transcripcion$");

    /** Referencia configurada para pat docente id. */
    private static final Pattern PAT_DOCENTE_ID = Pattern.compile("^/api/docentes/(\\d+)$");
    /** Referencia configurada para pat docente dashboard. */
    private static final Pattern PAT_DOCENTE_DASHBOARD = Pattern.compile("^/api/docente-dashboard/[^/]+/(\\d+)$");
    /** Referencia configurada para pat cert docente. */
    private static final Pattern PAT_CERT_DOCENTE = Pattern.compile("^/api/certificados/docente/(\\d+)$");
    /** Referencia configurada para pat cert estudiante. */
    private static final Pattern PAT_CERT_ESTUDIANTE = Pattern.compile("^/api/certificados/estudiante/(\\d+)$");

    /** Referencia configurada para pat pago estudiante. */
    private static final Pattern PAT_PAGO_ESTUDIANTE = Pattern.compile("^/api/solicitudes-pago/estudiante/(\\d+)$");
    /** Referencia configurada para pat eval estado. */
    private static final Pattern PAT_EVAL_ESTADO = Pattern.compile("^/api/evaluacion/seccion/(\\d+)/estado$");
    /** Referencia configurada para pat eval enviar. */
    private static final Pattern PAT_EVAL_ENVIAR = Pattern.compile("^/api/evaluacion/seccion/(\\d+)/enviar$");

    /** Referencia configurada para pat usuarios perfil. */
    private static final Pattern PAT_USUARIOS_PERFIL = Pattern.compile("^/api/usuarios/perfil/(\\d+)$");
    /** Referencia configurada para pat usuarios pref a11 y. */
    private static final Pattern PAT_USUARIOS_PREF_A11Y = Pattern.compile("^/api/usuarios/(\\d+)/preferencias-accesibilidad$");
    /** Referencia configurada para pat estudiante id. */
    private static final Pattern PAT_ESTUDIANTE_ID = Pattern.compile("^/api/estudiantes/(\\d+)$");

    /** Referencia configurada para jwt token service. */
    private final JwtTokenService jwtTokenService;

    /**
     * Crea una nueva instancia de {@link JwtAuthFilter} inicializando sus dependencias o atributos.
     * @param jwtTokenService valor de tipo {@code JwtTokenService} para inicializar jwt token service.
     */
    @Autowired
    public JwtAuthFilter(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String method = request.getMethod() != null ? request.getMethod().toUpperCase(Locale.ROOT) : "GET";
        String path = extractNormalizedPath(request);

        if ("OPTIONS".equals(method) || isUnprotectedNonApiPath(path) || isPublicApiRoute(method, path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("[SECURITY] AUTH_401 reason=missing_token method={} path={} ip={}",
                    method, path, resolveClientIp(request));
            writeJsonError(response, HttpStatus.UNAUTHORIZED,
                    "No autenticado o sesión expirada. Inicie sesión nuevamente.");
            return;
        }

        String token = authHeader.substring(7).trim();
        Optional<JwtClaims> claimsOpt = jwtTokenService.validateAndParse(token);
        if (claimsOpt.isEmpty()) {
            log.warn("[SECURITY] AUTH_401 reason=invalid_token method={} path={} ip={}",
                    method, path, resolveClientIp(request));
            writeJsonError(response, HttpStatus.UNAUTHORIZED,
                    "No autenticado o sesión expirada. Inicie sesión nuevamente.");
            return;
        }

        JwtClaims claims = claimsOpt.get();
        request.setAttribute(ATTR_JWT_CLAIMS, claims);

        if (!hasPermission(method, path, request, claims)) {
            log.warn("[SECURITY] RBAC_403 method={} path={} usuario={} rol={} ip={}",
                    method, path, claims.username(), claims.rol(), resolveClientIp(request));
            writeJsonError(response, HttpStatus.FORBIDDEN,
                    "Acceso denegado: no cuenta con permisos suficientes.");
            return;
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Resolve client ip.
     * @param request parámetro de entrada (request).
     * @return resultado de tipo {@code String} producido por la operación.
     */
    private String resolveClientIp(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.trim().isEmpty()) {
            int comma = xff.indexOf(',');
            return (comma > 0 ? xff.substring(0, comma) : xff).trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
    }

    /**
     * Extract normalized path.
     * @param request parámetro de entrada (request).
     * @return resultado de tipo {@code String} producido por la operación.
     */
    private String extractNormalizedPath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri == null) {
            return "/";
        }
        String ctx = request.getContextPath();
        if (ctx != null && !ctx.isEmpty() && uri.startsWith(ctx)) {
            uri = uri.substring(ctx.length());
        }
        if (uri.length() > 1 && uri.endsWith("/")) {
            uri = uri.substring(0, uri.length() - 1);
        }
        return uri;
    }

    /**
     * Verifica si unprotected non api path.
     * @param path parámetro de entrada (path).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    private boolean isUnprotectedNonApiPath(String path) {
        if (PAT_UPLOAD_PAGO.matcher(path).matches()) {
            return false;
        }
        return !path.equals("/api") && !path.startsWith("/api/");
    }

    /**
     * Verifica si public api route.
     * @param method parámetro de entrada (method).
     * @param path parámetro de entrada (path).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    private boolean isPublicApiRoute(String method, String path) {
        if ("GET".equals(method)) {
            if (path.equals("/api/auth/public-key")
                    || path.equals("/api/cursos")
                    || path.equals("/api/docentes")
                    || path.equals("/api/docentess")) {
                return true;
            }
            return PAT_CURSOS_ID.matcher(path).matches()
                    || PAT_CURSOS_RESENIAS.matcher(path).matches()
                    || PAT_SECCIONES_CURSO.matcher(path).matches()
                    || PAT_SECCIONES_CURSO_AC.matcher(path).matches()
                    || PAT_LECCIONES_SECCION.matcher(path).matches()
                    || PAT_DOCENTE_ID.matcher(path).matches();
        }

        if ("POST".equals(method)) {
            return path.equals("/api/auth/login")
                    || path.equals("/api/auth/registrar")
                    || path.equals("/api/auth/recuperar-password/solicitar")
                    || path.equals("/api/auth/recuperar-password/validar-codigo")
                    || path.equals("/api/auth/recuperar-password/verificar")
                    || path.equals("/api/auth/recuperar-password/cambiar")
                    || path.equals("/api/auth/sms/generar")
                    || path.equals("/api/auth/sms/validar");
        }

        return false;
    }

    /**
     * Has permission.
     * @param method parámetro de entrada (method).
     * @param path parámetro de entrada (path).
     * @param request parámetro de entrada (request).
     * @param claims parámetro de entrada (claims).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    private boolean hasPermission(String method, String path, HttpServletRequest request, JwtClaims claims) {
        String rol = claims.rol();
        boolean isAdmin = "admin".equals(rol);
        boolean isDocente = "docente".equals(rol);
        boolean isEstudiante = "estudiante".equals(rol);

        // 0. COMPROBANTES PRIVADOS (/uploads/pago_*)
        if ("GET".equals(method) && PAT_UPLOAD_PAGO.matcher(path).matches()) {
            // El ownership específico por idEstudiante se valida en FileUploadController
            return isAdmin || isEstudiante;
        }

        // 1. RUTAS EXCLUSIVAS DE ADMIN
        if (path.equals("/api/admin") || path.startsWith("/api/admin/")) {
            return isAdmin;
        }
        if ("POST".equals(method) && path.equals("/api/auth/registrar-admin")) {
            return isAdmin;
        }
        if ("GET".equals(method) && path.equals("/api/usuarios/listar-personas")) {
            return isAdmin;
        }
        if (path.equals("/api/respuestas") || path.startsWith("/api/respuestas/")) {
            return isAdmin;
        }

        // 2. RUTAS EXCLUSIVAS DE DOCENTE O ADMIN
        if ("POST".equals(method) && (path.equals("/api/cursos") || path.equals("/api/cursos/upload"))) {
            return isDocente || isAdmin;
        }
        if (("PUT".equals(method) || "DELETE".equals(method)) && PAT_CURSOS_ID.matcher(path).matches()) {
            return isDocente || isAdmin;
        }
        Matcher mCursosDocente = PAT_CURSOS_DOCENTE.matcher(path);
        if ("GET".equals(method) && mCursosDocente.matches()) {
            return isAdmin || (isDocente && matchesRolId(claims, mCursosDocente.group(1)));
        }
        if ("POST".equals(method) && path.equals("/api/secciones")) {
            return isDocente || isAdmin;
        }
        if (("PUT".equals(method) || "DELETE".equals(method)) && PAT_SECCIONES_ID.matcher(path).matches()) {
            return isDocente || isAdmin;
        }
        if ("POST".equals(method) && path.equals("/api/lecciones")) {
            return isDocente || isAdmin;
        }
        if (("PUT".equals(method) || "DELETE".equals(method)) && PAT_LECCIONES_ID.matcher(path).matches()) {
            return isDocente || isAdmin;
        }
        if ("PUT".equals(method) && PAT_LECCIONES_TRANSCRIPCION.matcher(path).matches()) {
            return isDocente || isAdmin;
        }
        if ("GET".equals(method) && path.equals("/api/lecciones/transcripcion-youtube")) {
            return isDocente || isAdmin;
        }
        Matcher mDashboard = PAT_DOCENTE_DASHBOARD.matcher(path);
        if ("GET".equals(method) && mDashboard.matches()) {
            return isAdmin || (isDocente && matchesRolId(claims, mDashboard.group(1)));
        }
        Matcher mCertDocente = PAT_CERT_DOCENTE.matcher(path);
        if ("GET".equals(method) && mCertDocente.matches()) {
            return isAdmin || (isDocente && matchesRolId(claims, mCertDocente.group(1)));
        }
        if (path.equals("/api/opcionpreguntas") || path.startsWith("/api/opcionpreguntas/")) {
            return isDocente || isAdmin;
        }
        if (path.equals("/api/preguntas") || path.startsWith("/api/preguntas/")) {
            return isDocente || isAdmin;
        }
        if ("GET".equals(method) && path.equals("/api/estudiantes")) {
            return isDocente || isAdmin;
        }

        // 3. RUTAS EXCLUSIVAS DE ESTUDIANTE O ADMIN (+ Ownership por idEstudiante)
        Matcher mMatEst = PAT_CURSOS_MAT_EST.matcher(path);
        if ("GET".equals(method) && mMatEst.matches()) {
            return isAdmin || (isEstudiante && matchesRolId(claims, mMatEst.group(1)));
        }
        Matcher mNoMatEst = PAT_CURSOS_NOMAT_EST.matcher(path);
        if ("GET".equals(method) && mNoMatEst.matches()) {
            return isAdmin || (isEstudiante && matchesRolId(claims, mNoMatEst.group(1)));
        }
        Matcher mCertEst = PAT_CERT_ESTUDIANTE.matcher(path);
        if ("GET".equals(method) && mCertEst.matches()) {
            return isAdmin || (isEstudiante && matchesRolId(claims, mCertEst.group(1)));
        }
        if ("POST".equals(method) && path.equals("/api/certificados/generar")) {
            return isAdmin || (isEstudiante && matchesRequiredQueryParamRolId(request, claims, "idEstudiante"));
        }
        if ("POST".equals(method) && path.equals("/api/solicitudes-pago/subir")) {
            // Ownership sobre el multipart param idEstudiante se valida también en SolicitudPagoController
            return isAdmin || isEstudiante;
        }
        Matcher mPagoEst = PAT_PAGO_ESTUDIANTE.matcher(path);
        if ("GET".equals(method) && mPagoEst.matches()) {
            return isAdmin || (isEstudiante && matchesRolId(claims, mPagoEst.group(1)));
        }
        if ("GET".equals(method) && PAT_EVAL_ESTADO.matcher(path).matches()) {
            return isAdmin || (isEstudiante && matchesRequiredQueryParamRolId(request, claims, "idEstudiante"));
        }
        if ("POST".equals(method) && PAT_EVAL_ENVIAR.matcher(path).matches()) {
            // Ownership sobre submitDTO.idEstudiante se valida también en EvaluacionCursoController
            return isAdmin || isEstudiante;
        }
        if ("POST".equals(method) && PAT_CURSOS_RESENIAS.matcher(path).matches()) {
            // Ownership sobre request.idEstudiante se valida también en ReseniaCursoController
            return isAdmin || isEstudiante;
        }
        if ("POST".equals(method) && path.equals("/api/matriculas/insertar")) {
            return isAdmin || (isEstudiante && matchesRequiredQueryParamRolId(request, claims, "idEstudiante"));
        }

        // 4. OWNERSHIP EN RUTAS COMPARTIDAS AUTENTICADAS
        Matcher mPerfil = PAT_USUARIOS_PERFIL.matcher(path);
        if (("GET".equals(method) || "PUT".equals(method)) && mPerfil.matches()) {
            return isAdmin || matchesInt(claims.idPersona(), mPerfil.group(1));
        }
        Matcher mPrefA11y = PAT_USUARIOS_PREF_A11Y.matcher(path);
        if ("PATCH".equals(method) && mPrefA11y.matches()) {
            return isAdmin || matchesInt(claims.idUsuario(), mPrefA11y.group(1));
        }
        Matcher mEstudianteId = PAT_ESTUDIANTE_ID.matcher(path);
        if ("GET".equals(method) && mEstudianteId.matches()) {
            return isAdmin || isDocente || (isEstudiante && matchesRolId(claims, mEstudianteId.group(1)));
        }
        if ("GET".equals(method) && path.equals("/api/matriculas/verificar")) {
            if (isAdmin || isDocente) {
                return true;
            }
            if (isEstudiante) {
                return matchesOptionalQueryParamRolId(request, claims, "idEstudiante");
            }
            return false;
        }

        // Resto de rutas /api/** autenticadas (p.ej. GET /api/evaluacion/seccion/{id},
        // GET /api/evaluaciones/seccion/{id}, GET /api/lecciones/{id}, GET /api/secciones/seccion/{id})
        return isAdmin || isDocente || isEstudiante;
    }

    /**
     * Matches rol id.
     * @param claims parámetro de entrada (claims).
     * @param rawId parámetro de entrada (raw id).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    private boolean matchesRolId(JwtClaims claims, String rawId) {
        if (claims.idRolEspecifico() == null) {
            return false;
        }
        return matchesInt(claims.idRolEspecifico(), rawId);
    }

    /**
     * Matches required query param rol id.
     * @param request parámetro de entrada (request).
     * @param claims parámetro de entrada (claims).
     * @param paramName parámetro de entrada (param name).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    private boolean matchesRequiredQueryParamRolId(HttpServletRequest request, JwtClaims claims, String paramName) {
        String val = request.getParameter(paramName);
        if (val == null || val.trim().isEmpty()) {
            return false;
        }
        return matchesRolId(claims, val.trim());
    }

    /**
     * Matches optional query param rol id.
     * @param request parámetro de entrada (request).
     * @param claims parámetro de entrada (claims).
     * @param paramName parámetro de entrada (param name).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    private boolean matchesOptionalQueryParamRolId(HttpServletRequest request, JwtClaims claims, String paramName) {
        String val = request.getParameter(paramName);
        if (val == null || val.trim().isEmpty()) {
            return true;
        }
        return matchesRolId(claims, val.trim());
    }

    /**
     * Matches int.
     * @param expected parámetro de entrada (expected).
     * @param rawValue parámetro de entrada (raw value).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    private boolean matchesInt(int expected, String rawValue) {
        try {
            return expected == Integer.parseInt(rawValue.trim());
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Verifica si estudiante sin acceso.
     * @param request parámetro de entrada (request).
     * @param idEstudiante parámetro de entrada (id estudiante).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    public static boolean isEstudianteSinAcceso(HttpServletRequest request, Integer idEstudiante) {
        if (request == null) {
            return false;
        }
        Object attr = request.getAttribute(ATTR_JWT_CLAIMS);
        if (!(attr instanceof JwtClaims claims)) {
            return false;
        }
        if (!"estudiante".equals(claims.rol())) {
            return false;
        }
        return claims.idRolEspecifico() == null
                || idEstudiante == null
                || !claims.idRolEspecifico().equals(idEstudiante);
    }

    /**
     * Write json error.
     * @param response parámetro de entrada (response).
     * @param status parámetro de entrada (status).
     * @param message parámetro de entrada (message).
     */
    private void writeJsonError(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String escaped = message.replace("\\", "\\\\").replace("\"", "\\\"");
        response.getWriter().write("{\"mensaje\":\"" + escaped + "\"}");
    }
}
