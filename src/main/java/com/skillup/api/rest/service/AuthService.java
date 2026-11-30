package com.skillup.api.rest.service;

import java.util.ArrayDeque;
import java.util.Date;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.skillup.api.rest.config.ErrorSanitizer;

import com.skillup.api.rest.dtos.LoginRequest;
import com.skillup.api.rest.dtos.LoginResponse;
import com.skillup.api.rest.dtos.RegistroRequest;
import com.skillup.api.rest.dtos.RecuperarPasswordDTO;
import com.skillup.api.rest.exception.TooManyLoginAttemptsException;
import com.skillup.api.rest.model.CorreoRecuperacion;
import com.skillup.api.rest.model.Docente;
import com.skillup.api.rest.model.Estudiante;
import com.skillup.api.rest.model.Persona;
import com.skillup.api.rest.model.Usuario;
import com.skillup.api.rest.repository.UsuarioRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;
import jakarta.persistence.TypedQuery;

/**
 * Servicio de lógica de negocio encargado de gestionar las operaciones de Auth Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Service
public class AuthService {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    /** Referencia configurada para entity manager. */
    @PersistenceContext
    private EntityManager entityManager;

    /** Referencia configurada para rsa crypto service. */
    @Autowired
    private RsaCryptoService rsaCryptoService;

    /** Referencia configurada para jwt token service. */
    @Autowired(required = false)
    private JwtTokenService jwtTokenService;

    /** Referencia configurada para password recovery service. */
    @Autowired(required = false)
    private PasswordRecoveryService passwordRecoveryService;

    /** Referencia configurada para password security service. */
    @Autowired(required = false)
    private PasswordSecurityService passwordSecurityService;

    /** Referencia configurada para usuario repository. */
    @Autowired(required = false)
    private UsuarioRepository usuarioRepository;

    /** Referencia configurada para transaction manager. */
    @Autowired(required = false)
    private PlatformTransactionManager transactionManager;

    /** Referencia configurada para password recovery enabled. */
    @Value("${app.security.recovery.enabled:false}")
    private boolean passwordRecoveryEnabled = false;

    /** Referencia configurada para expose simulated sms code. */
    @Value("${app.security.sms.expose-simulated-code:false}")
    private boolean exposeSimulatedSmsCode = false;

    /** Referencia configurada para migrate on login. */
    @Value("${app.security.password.migrate-on-login:false}")
    private boolean migrateOnLogin = false;

    /** Referencia configurada para login ip max attempts. */
    @Value("${app.security.login.ip-max-attempts:20}")
    private int loginIpMaxAttempts = 20;

    /** Referencia configurada para login ip window minutes. */
    @Value("${app.security.login.ip-window-minutes:15}")
    private int loginIpWindowMinutes = 15;

    /** Referencia configurada para login failures by ip. */
    private final ConcurrentHashMap<String, Deque<Long>> loginFailuresByIp = new ConcurrentHashMap<>();

    /**
     * Obtiene jwt service.
     * @return resultado de tipo {@code JwtTokenService} producido por la operación.
     */
    private JwtTokenService getJwtService() {
        if (this.jwtTokenService == null) {
            this.jwtTokenService = new JwtTokenService();
        }
        return this.jwtTokenService;
    }

    /**
     * Obtiene password security service.
     * @return resultado de tipo {@code PasswordSecurityService} producido por la operación.
     */
    private PasswordSecurityService getPasswordSecurityService() {
        if (this.passwordSecurityService == null) {
            this.passwordSecurityService = new PasswordSecurityService();
        }
        return this.passwordSecurityService;
    }

    /**
     * Asigna password recovery enabled.
     * @param passwordRecoveryEnabled parámetro de entrada (password recovery enabled).
     */
    public void setPasswordRecoveryEnabled(boolean passwordRecoveryEnabled) {
        this.passwordRecoveryEnabled = passwordRecoveryEnabled;
    }

    /**
     * Asigna expose simulated sms code.
     * @param exposeSimulatedSmsCode parámetro de entrada (expose simulated sms code).
     */
    public void setExposeSimulatedSmsCode(boolean exposeSimulatedSmsCode) {
        this.exposeSimulatedSmsCode = exposeSimulatedSmsCode;
    }

    /**
     * Asigna migrate on login.
     * @param migrateOnLogin parámetro de entrada (migrate on login).
     */
    public void setMigrateOnLogin(boolean migrateOnLogin) {
        this.migrateOnLogin = migrateOnLogin;
    }

    /**
     * Asigna login ip max attempts.
     * @param loginIpMaxAttempts parámetro de entrada (login ip max attempts).
     */
    public void setLoginIpMaxAttempts(int loginIpMaxAttempts) {
        this.loginIpMaxAttempts = loginIpMaxAttempts;
    }

    /**
     * Valida el login de forma híbrida:
     * - Si el hash guardado es BCrypt ($2a$/$2b$/$2y$), valida en Java con BCryptPasswordEncoder y bloqueo atómico.
     * - Si es legado (salt:SHA2_512), delega a SP_ValidarLogin y (si migrateOnLogin=true) migra el hash en segundo plano seguro.
     */
    public LoginResponse validarLogin(LoginRequest loginRequest) {
        return validarLogin(loginRequest, null);
    }

    /**
     * Valida login.
     * @param loginRequest parámetro de entrada (login request).
     * @param clientIp parámetro de entrada (client ip).
     * @return resultado de tipo {@code LoginResponse} producido por la operación.
     */
    public LoginResponse validarLogin(LoginRequest loginRequest, String clientIp) {
        if (loginRequest == null || loginRequest.getUsername() == null || loginRequest.getContrasenia() == null) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Credenciales incorrectas");
        }

        verificarRateLimitIp(clientIp);

        String identificador = loginRequest.getUsername().trim();
        String contraseniaDescifrada = rsaCryptoService.decryptPassword(loginRequest.getContrasenia());
        PasswordSecurityService pwdSec = getPasswordSecurityService();

        Usuario usuarioExistente = buscarUsuarioPorIdentificadorSafe(identificador);
        if (usuarioExistente != null && pwdSec.esHashBcrypt(usuarioExistente.getContrasenia())) {
            return autenticarConBcrypt(usuarioExistente, contraseniaDescifrada, identificador, clientIp);
        }

        try {
            StoredProcedureQuery sp = entityManager.createStoredProcedureQuery("dbo.SP_ValidarLogin");
            sp.registerStoredProcedureParameter("identificador", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("contrasenia", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("es_valido", Boolean.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("id_usuario", Integer.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("id_persona", Integer.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("rol", String.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("nombre_completo", String.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("usuario_retorno", String.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("id_rol_especifico", Integer.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("mensaje", String.class, ParameterMode.OUT);

            String identificadorParaSp = (usuarioExistente != null && usuarioExistente.getUsername() != null
                    && !usuarioExistente.getUsername().isBlank())
                    ? usuarioExistente.getUsername()
                    : identificador;

            sp.setParameter("identificador", identificadorParaSp);
            sp.setParameter("contrasenia", contraseniaDescifrada);
            sp.execute();

            Boolean esValido = (Boolean) sp.getOutputParameterValue("es_valido");
            String mensaje = (String) sp.getOutputParameterValue("mensaje");

            if (esValido == null || !esValido) {
                registrarFalloIp(clientIp);
                String mensajeError = (mensaje != null && !mensaje.trim().isEmpty())
                        ? mensaje
                        : "Credenciales incorrectas";
                lanzarExcepcionPorFalloLogin(identificador, mensajeError);
            }

            Integer idUsuario = (Integer) sp.getOutputParameterValue("id_usuario");
            Integer idPersona = (Integer) sp.getOutputParameterValue("id_persona");
            String rol = (String) sp.getOutputParameterValue("rol");
            String nombreCompleto = (String) sp.getOutputParameterValue("nombre_completo");
            String usuarioRetorno = (String) sp.getOutputParameterValue("usuario_retorno");
            Integer idRolEspecifico = (Integer) sp.getOutputParameterValue("id_rol_especifico");

            // Migración progresiva (Lazy Migration) sin bloquear un login válido si falla
            if (migrateOnLogin && idUsuario != null && usuarioRepository != null) {
                String hashAnterior = (usuarioExistente != null) ? usuarioExistente.getContrasenia() : null;
                migrarPasswordABcryptSinBloquear(idUsuario, hashAnterior, contraseniaDescifrada);
            }

            String token = getJwtService().generateToken(
                idUsuario != null ? idUsuario : 0,
                idPersona != null ? idPersona : 0,
                usuarioRetorno,
                rol,
                idRolEspecifico
            );

            log.info("[SECURITY] LOGIN_OK usuario={} rol={}", usuarioRetorno, rol);

            return new LoginResponse(
                usuarioRetorno,
                rol,
                nombreCompleto,
                token,
                idUsuario,
                idPersona,
                idRolEspecifico
            );
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado durante validación de login para usuario={}: {}",
                    identificador, e.getMessage());
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Error interno durante la autenticación.");
        }
    }

    private LoginResponse autenticarConBcrypt(
            Usuario usuario,
            String contraseniaDescifrada,
            String identificador,
            String clientIp) {

        Date ahora = new Date();
        Persona persona = entityManager != null ? entityManager.find(Persona.class, usuario.getIdPersona()) : null;

        if (persona != null && persona.getEstado() == 0) {
            log.warn("[SECURITY] LOGIN_FAIL_DISABLED identificador={}", identificador);
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Su cuenta ha sido deshabilitada por límite de intentos al rendir la evaluación final.");
        }

        Integer idRolEspecifico = resolverIdRolEspecificoYValidarActivo(usuario, identificador);

        if (usuario.getFecBloqueoHasta() != null && usuario.getFecBloqueoHasta().after(ahora)) {
            long diffMillis = usuario.getFecBloqueoHasta().getTime() - ahora.getTime();
            long maxVentanaBloqueoTemporalMs = 2L * 60 * 60 * 1000L;
            if (diffMillis <= maxVentanaBloqueoTemporalMs) {
                long retryAfter = Math.max(1L, (diffMillis + 999L) / 1000L);
                log.warn("[SECURITY] LOGIN_BLOCKED_429 identificador={} retryAfter={}", identificador, retryAfter);
                throw new TooManyLoginAttemptsException(
                        "Cuenta inactiva por seguridad durante 30 minutos debido a 3 intentos fallidos.",
                        retryAfter);
            }
            log.warn("[SECURITY] LOGIN_FAIL_DISABLED identificador={}", identificador);
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Su cuenta ha sido deshabilitada por límite de intentos al rendir la evaluación final.");
        }

        boolean coincide = getPasswordSecurityService().verificar(contraseniaDescifrada, usuario.getContrasenia());
        if (!coincide) {
            registrarFalloIp(clientIp);
            boolean bloqueoVencido = usuario.getFecBloqueoHasta() != null && !usuario.getFecBloqueoHasta().after(ahora);
            int nuevosIntentos = bloqueoVencido ? 1 : (usuario.getIntentosFallidos() + 1);
            Date bloqueoHasta = new Date(ahora.getTime() + 30L * 60_000L);

            ejecutarEnNuevaTransaccion(() -> {
                if (usuarioRepository != null) {
                    usuarioRepository.registrarFalloLoginAtomico(usuario.getIdUsuario(), ahora, bloqueoHasta);
                }
            });

            if (nuevosIntentos >= 3) {
                log.warn("[SECURITY] LOGIN_BLOCKED_429 identificador={} retryAfter=1800", identificador);
                throw new TooManyLoginAttemptsException(
                        "Cuenta inactiva por seguridad durante 30 minutos debido a 3 intentos fallidos.",
                        1800L);
            }
            log.warn("[SECURITY] LOGIN_FAIL identificador={}", identificador);
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Credenciales incorrectas.");
        }

        if (usuario.getIntentosFallidos() > 0 || usuario.getFecBloqueoHasta() != null) {
            ejecutarEnNuevaTransaccion(() -> {
                if (usuarioRepository != null) {
                    usuarioRepository.limpiarIntentosFallidos(usuario.getIdUsuario());
                }
            });
        }

        String nombreCompleto = (persona != null)
                ? ((persona.getNombres() != null ? persona.getNombres() : "") + " "
                    + (persona.getApellidos() != null ? persona.getApellidos() : "")).trim()
                : usuario.getUsername();
        if (nombreCompleto.isEmpty()) {
            nombreCompleto = usuario.getUsername();
        }

        String token = getJwtService().generateToken(
                usuario.getIdUsuario(),
                usuario.getIdPersona(),
                usuario.getUsername(),
                usuario.getRol(),
                idRolEspecifico);

        log.info("[SECURITY] LOGIN_OK_BCRYPT usuario={} rol={}", usuario.getUsername(), usuario.getRol());

        return new LoginResponse(
                usuario.getUsername(),
                usuario.getRol(),
                nombreCompleto,
                token,
                usuario.getIdUsuario(),
                usuario.getIdPersona(),
                idRolEspecifico);
    }

    /**
     * Resolver id rol especifico yvalidar activo.
     * @param usuario parámetro de entrada (usuario).
     * @param identificador parámetro de entrada (identificador).
     * @return resultado de tipo {@code Integer} producido por la operación.
     */
    private Integer resolverIdRolEspecificoYValidarActivo(Usuario usuario, String identificador) {
        if (entityManager == null || usuario.getRol() == null) {
            return null;
        }
        String rolLower = usuario.getRol().trim().toLowerCase(Locale.ROOT);
        if ("estudiante".equals(rolLower)) {
            TypedQuery<Estudiante> q = entityManager.createQuery(
                    "SELECT e FROM Estudiante e WHERE e.idPersona = :idp", Estudiante.class);
            if (q != null) {
                q.setParameter("idp", usuario.getIdPersona());
                List<Estudiante> list = q.getResultList();
                if (list != null && !list.isEmpty()) {
                    Estudiante est = list.get(0);
                    if (est.getEstado() == 0) {
                        log.warn("[SECURITY] LOGIN_FAIL_DISABLED identificador={}", identificador);
                        /**
                         * Runtime exception.
                         * @return resultado de tipo {@code throw new} producido por la operación.
                         */
                        throw new RuntimeException("Su cuenta ha sido deshabilitada por límite de intentos al rendir la evaluación final.");
                    }
                    return est.getIdEstudiante();
                }
            }
        } else if ("docente".equals(rolLower)) {
            TypedQuery<Docente> q = entityManager.createQuery(
                    "SELECT d FROM Docente d WHERE d.idPersona = :idp", Docente.class);
            if (q != null) {
                q.setParameter("idp", usuario.getIdPersona());
                List<Docente> list = q.getResultList();
                if (list != null && !list.isEmpty()) {
                    Docente doc = list.get(0);
                    if (doc.getEstado() == 0) {
                        log.warn("[SECURITY] LOGIN_FAIL_DISABLED identificador={}", identificador);
                        /**
                         * Runtime exception.
                         * @return resultado de tipo {@code throw new} producido por la operación.
                         */
                        throw new RuntimeException("Su cuenta ha sido deshabilitada. Contacte al administrador.");
                    }
                    return doc.getIdDocente();
                }
            }
        }
        return null;
    }

    /**
     * Migrar password abcrypt sin bloquear.
     * @param idUsuario parámetro de entrada (id usuario).
     * @param hashAnterior parámetro de entrada (hash anterior).
     * @param contraseniaPlana parámetro de entrada (contrasenia plana).
     */
    private void migrarPasswordABcryptSinBloquear(Integer idUsuario, String hashAnterior, String contraseniaPlana) {
        try {
            PasswordSecurityService pwdSec = getPasswordSecurityService();
            if (hashAnterior == null || pwdSec.esHashBcrypt(hashAnterior)) {
                return;
            }
            if (contraseniaPlana == null || contraseniaPlana.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > PasswordSecurityService.MAX_BCRYPT_BYTES) {
                return;
            }
            String nuevoHash = pwdSec.hashear(contraseniaPlana);
            ejecutarEnNuevaTransaccion(() -> {
                int updated = usuarioRepository.actualizarPasswordSiCoincide(idUsuario, hashAnterior, nuevoHash);
                if (updated > 0) {
                    log.info("[SECURITY] PASSWORD_MIGRATED_BCRYPT idUsuario={}", idUsuario);
                } else {
                    log.debug("Migración BCrypt omitida por cambio concurrente idUsuario={}", idUsuario);
                }
            });
        } catch (Exception e) {
            log.warn("No se pudo migrar contraseña a BCrypt en login para idUsuario={} (acceso permitido): {}",
                    idUsuario, e.getMessage());
        }
    }

    /**
     * Ejecutar en nueva transaccion.
     * @param accion parámetro de entrada (accion).
     */
    private void ejecutarEnNuevaTransaccion(Runnable accion) {
        if (transactionManager != null) {
            TransactionTemplate tpl = new TransactionTemplate(transactionManager);
            tpl.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
            tpl.executeWithoutResult(status -> accion.run());
        } else {
            accion.run();
        }
    }

    /**
     * Verifica rate limit ip.
     * @param clientIp parámetro de entrada (client ip).
     */
    private void verificarRateLimitIp(String clientIp) {
        if (clientIp == null || clientIp.isBlank() || loginIpMaxAttempts <= 0) {
            return;
        }
        String key = clientIp.trim();
        Deque<Long> cola = loginFailuresByIp.get(key);
        if (cola == null) {
            return;
        }
        long ahora = System.currentTimeMillis();
        long ventanaMs = Math.max(1, loginIpWindowMinutes) * 60_000L;
        synchronized (cola) {
            while (!cola.isEmpty() && (ahora - cola.peekFirst()) > ventanaMs) {
                cola.pollFirst();
            }
            if (cola.size() >= loginIpMaxAttempts) {
                long oldest = cola.peekFirst();
                long retryAfter = Math.max(1L, (ventanaMs - (ahora - oldest) + 999L) / 1000L);
                log.warn("[SECURITY] LOGIN_IP_RATE_LIMITED ip={} retryAfter={}", key, retryAfter);
                throw new TooManyLoginAttemptsException(
                        "Demasiados intentos fallidos desde esta dirección IP. Intente nuevamente más tarde.",
                        retryAfter);
            }
        }
    }

    /**
     * Registra fallo ip.
     * @param clientIp parámetro de entrada (client ip).
     */
    private void registrarFalloIp(String clientIp) {
        if (clientIp == null || clientIp.isBlank() || loginIpMaxAttempts <= 0) {
            return;
        }
        String key = clientIp.trim();
        long ahora = System.currentTimeMillis();
        long ventanaMs = Math.max(1, loginIpWindowMinutes) * 60_000L;
        Deque<Long> cola = loginFailuresByIp.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (cola) {
            while (!cola.isEmpty() && (ahora - cola.peekFirst()) > ventanaMs) {
                cola.pollFirst();
            }
            cola.addLast(ahora);
        }
    }

    /**
     * Busca usuario por identificador safe.
     * @param identificador parámetro de entrada (identificador).
     * @return resultado de tipo {@code Usuario} producido por la operación.
     */
    private Usuario buscarUsuarioPorIdentificadorSafe(String identificador) {
        if (entityManager == null || identificador == null || identificador.isEmpty()) {
            return null;
        }
        try {
            return buscarUsuarioPorIdentificador(identificador);
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * Evalúa el fallo de login devuelto por SP_ValidarLogin para distinguir
     * credenciales inválidas (401) de bloqueo temporal por exceso de intentos (429).
     */
    private void lanzarExcepcionPorFalloLogin(String identificador, String mensajeError) {
        if (esCuentaDeshabilitadaPorEvaluacion(mensajeError)) {
            log.warn("[SECURITY] LOGIN_FAIL_DISABLED identificador={}", identificador);
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException(mensajeError);
        }

        boolean bloqueoPorMensaje = esMensajeBloqueoTemporal(mensajeError);
        Long retryAfterSegundos = obtenerSegundosRestantesBloqueoTemporal(identificador);

        if (bloqueoPorMensaje || retryAfterSegundos != null) {
            long retryAfter = retryAfterSegundos != null ? retryAfterSegundos : 1800L;
            String mensajeBloqueo = bloqueoPorMensaje
                    ? mensajeError
                    : "Cuenta bloqueada por varios intentos, inténtelo nuevamente en 30 min.";
            log.warn("[SECURITY] LOGIN_BLOCKED_429 identificador={} retryAfter={}", identificador, retryAfter);
            /**
             * Too many login attempts exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new TooManyLoginAttemptsException(mensajeBloqueo, retryAfter);
        }

        log.warn("[SECURITY] LOGIN_FAIL identificador={}", identificador);
        /**
         * Runtime exception.
         * @return resultado de tipo {@code throw new} producido por la operación.
         */
        throw new RuntimeException(mensajeError);
    }

    /**
     * Verifica si es cuenta deshabilitada por evaluacion.
     * @param mensaje parámetro de entrada (mensaje).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    private boolean esCuentaDeshabilitadaPorEvaluacion(String mensaje) {
        if (mensaje == null) {
            return false;
        }
        String lower = mensaje.toLowerCase(Locale.ROOT);
        return lower.contains("evaluación")
                || lower.contains("evaluacion")
                || lower.contains("deshabilitada")
                || lower.contains("reactivación")
                || lower.contains("reactivacion");
    }

    /**
     * Verifica si es mensaje bloqueo temporal.
     * @param mensaje parámetro de entrada (mensaje).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    private boolean esMensajeBloqueoTemporal(String mensaje) {
        if (mensaje == null) {
            return false;
        }
        String lower = mensaje.toLowerCase(Locale.ROOT);
        return lower.contains("30 min")
                || lower.contains("intentos fallidos")
                || lower.contains("varios intentos")
                || lower.contains("bloquead")
                || lower.contains("inactiv");
    }

    /**
     * Obtiene segundos restantes bloqueo temporal.
     * @param identificador parámetro de entrada (identificador).
     * @return resultado de tipo {@code Long} producido por la operación.
     */
    private Long obtenerSegundosRestantesBloqueoTemporal(String identificador) {
        if (identificador == null || identificador.isEmpty()) {
            return null;
        }
        try {
            Usuario usuario = buscarUsuarioPorIdentificador(identificador);
            if (usuario == null || usuario.getFecBloqueoHasta() == null || usuario.getIntentosFallidos() < 3) {
                return null;
            }
            long diffMillis = usuario.getFecBloqueoHasta().getTime() - System.currentTimeMillis();
            long maxVentanaBloqueoTemporalMs = 2L * 60 * 60 * 1000L;
            if (diffMillis > 0 && diffMillis <= maxVentanaBloqueoTemporalMs) {
                return Math.max(1L, (diffMillis + 999L) / 1000L);
            }
        } catch (Exception ignored) {
            // Si no es posible consultar la entidad (p. ej., en tests unitarios con mocks),
            // prevalece la detección por el mensaje devuelto por el SP.
        }
        return null;
    }

    /**
     * Busca usuario por identificador.
     * @param identificador parámetro de entrada (identificador).
     * @return resultado de tipo {@code Usuario} producido por la operación.
     */
    private Usuario buscarUsuarioPorIdentificador(String identificador) {
        TypedQuery<Usuario> queryUser = entityManager.createQuery(
            "SELECT u FROM Usuario u WHERE LOWER(u.username) = LOWER(:username)", Usuario.class
        );
        if (queryUser != null) {
            queryUser.setParameter("username", identificador);
            List<Usuario> usuarios = queryUser.getResultList();
            if (usuarios != null && !usuarios.isEmpty()) {
                return usuarios.get(0);
            }
        }

        TypedQuery<Persona> queryPersona = entityManager.createQuery(
            "SELECT p FROM Persona p WHERE p.dni = :dni", Persona.class
        );
        if (queryPersona != null) {
            queryPersona.setParameter("dni", identificador);
            List<Persona> personas = queryPersona.getResultList();
            if (personas != null && !personas.isEmpty()) {
                int idPersona = personas.get(0).getIdPersona();
                TypedQuery<Usuario> queryUserByPersona = entityManager.createQuery(
                    "SELECT u FROM Usuario u WHERE u.idPersona = :idPersona", Usuario.class
                );
                if (queryUserByPersona != null) {
                    queryUserByPersona.setParameter("idPersona", idPersona);
                    List<Usuario> userList = queryUserByPersona.getResultList();
                    if (userList != null && !userList.isEmpty()) {
                        return userList.get(0);
                    }
                }
            }
        }

        try {
            TypedQuery<CorreoRecuperacion> queryCorreo = entityManager.createQuery(
                "SELECT cr FROM CorreoRecuperacion cr WHERE LOWER(cr.correo) = LOWER(:correo)", CorreoRecuperacion.class
            );
            if (queryCorreo != null) {
                queryCorreo.setParameter("correo", identificador);
                List<CorreoRecuperacion> correos = queryCorreo.getResultList();
                if (correos != null && !correos.isEmpty()) {
                    int idPersona = correos.get(0).getIdPersona();
                    TypedQuery<Usuario> queryUserByCorreo = entityManager.createQuery(
                        "SELECT u FROM Usuario u WHERE u.idPersona = :idPersona", Usuario.class
                    );
                    if (queryUserByCorreo != null) {
                        queryUserByCorreo.setParameter("idPersona", idPersona);
                        List<Usuario> userList = queryUserByCorreo.getResultList();
                        if (userList != null && !userList.isEmpty()) {
                            return userList.get(0);
                        }
                    }
                }
            }
        } catch (Exception ignored) {
            // Si la tabla correo_recuperacion no existe o no está disponible, se omite este fallback
        }
        return null;
    }

    /**
     * Registro público de estudiantes y docentes delegando a la BD (SP_RegistrarUsuario)
     */
    @Transactional
    public void registrarUsuario(RegistroRequest request) {
        validarEstructuraRegistro(request);

        String rol = request.getUsuario().getRol();
        if (rol == null || (!rol.equalsIgnoreCase("estudiante") && !rol.equalsIgnoreCase("docente"))) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("El registro público solo permite roles 'estudiante' o 'docente'. No está autorizado a registrar cuentas de administrador.");
        }

        ejecutarSPRegistro(request, rol.toLowerCase());
    }

    /**
     * Registro de administradores deshabilitado: Solo existe un administrador principal.
     */
    @Transactional
    public void registrarAdmin(RegistroRequest request, String rolEjecutor) {
        /**
         * Runtime exception.
         * @return resultado de tipo {@code throw new} producido por la operación.
         */
        throw new RuntimeException("Acceso restringido: no está permitido registrar más administradores en la plataforma. Solo existe una cuenta de administrador.");
    }

    /**
     * Valida estructura registro.
     * @param request parámetro de entrada (request).
     */
    private void validarEstructuraRegistro(RegistroRequest request) {
        if (request == null || request.getPersona() == null || request.getUsuario() == null) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Los datos de persona y usuario son obligatorios");
        }
    }

    /**
     * Ejecuta el Stored Procedure de registro autónomo en SQL Server
     */
    private void ejecutarSPRegistro(RegistroRequest request, String rol) {
        Persona persona = request.getPersona();
        Usuario usuario = request.getUsuario();

        String contraseniaDescifrada = rsaCryptoService.decryptPassword(usuario.getContrasenia());
        PasswordSecurityService.validarLongitudMaximaBytes(contraseniaDescifrada);
        if (passwordRecoveryService != null && persona.getCorreoRecuperacion() != null) {
            passwordRecoveryService.validarFormatoCorreo(persona.getCorreoRecuperacion());
        }

        String nivelEducativo = (request.getEstudiante() != null && request.getEstudiante().getNivelEducativo() != null)
                ? request.getEstudiante().getNivelEducativo() : "Superior";
        String especialidad = (request.getDocente() != null && request.getDocente().getEspecialidad() != null)
                ? request.getDocente().getEspecialidad() : "General";
        String gradoAcademico = (request.getDocente() != null && request.getDocente().getGradoAcademico() != null)
                ? request.getDocente().getGradoAcademico() : "Licenciado";

        try {
            StoredProcedureQuery sp = entityManager.createStoredProcedureQuery("dbo.SP_RegistrarUsuario");
            sp.registerStoredProcedureParameter("nombres", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("apellidos", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("fecha_nac", java.util.Date.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("genero", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("dni", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("contrasenia", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("rol", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("nivel_educativo", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("especialidad", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("grado_academico", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("celular", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("id_usuario", Integer.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("usuario_creado", String.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("resultado", Integer.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("mensaje", String.class, ParameterMode.OUT);

            sp.setParameter("nombres", persona.getNombres() != null ? persona.getNombres().trim() : null);
            sp.setParameter("apellidos", persona.getApellidos() != null ? persona.getApellidos().trim() : null);
            sp.setParameter("fecha_nac", persona.getFechaDeNacimiento());
            sp.setParameter("genero", persona.getGenero());
            sp.setParameter("dni", persona.getDni() != null ? persona.getDni().trim() : null);
            sp.setParameter("contrasenia", contraseniaDescifrada);
            sp.setParameter("rol", rol);
            sp.setParameter("nivel_educativo", nivelEducativo);
            sp.setParameter("especialidad", especialidad);
            sp.setParameter("grado_academico", gradoAcademico);
            sp.setParameter("celular", (persona.getCelular() != null && !persona.getCelular().trim().isEmpty()) 
                    ? persona.getCelular().trim() : null);

            sp.execute();

            Integer resultado = (Integer) sp.getOutputParameterValue("resultado");
            String mensaje = (String) sp.getOutputParameterValue("mensaje");

            if (resultado == null || resultado != 0) {
                throw new RuntimeException(mapearMensajeErrorBD(mensaje));
            }

            Object idUsrObj = sp.getOutputParameterValue("id_usuario");
            if (usuarioRepository != null && idUsrObj instanceof Number n) {
                String hashBcrypt = getPasswordSecurityService().hashear(contraseniaDescifrada);
                usuarioRepository.actualizarPassword(n.intValue(), hashBcrypt);
            }

            if (passwordRecoveryService != null && persona.getCorreoRecuperacion() != null
                    && !persona.getCorreoRecuperacion().trim().isEmpty()) {
                Integer idPersonaCreado = null;
                if (idUsrObj instanceof Number n) {
                    Usuario creado = entityManager.find(Usuario.class, n.intValue());
                    if (creado != null) {
                        idPersonaCreado = creado.getIdPersona();
                    }
                }
                if (idPersonaCreado == null && persona.getDni() != null) {
                    TypedQuery<Persona> qP = entityManager.createQuery(
                            "SELECT p FROM Persona p WHERE p.dni = :dni", Persona.class);
                    if (qP != null) {
                        qP.setParameter("dni", persona.getDni().trim());
                        List<Persona> ps = qP.getResultList();
                        if (ps != null && !ps.isEmpty()) {
                            idPersonaCreado = ps.get(0).getIdPersona();
                        }
                    }
                }
                if (idPersonaCreado != null) {
                    passwordRecoveryService.guardarCorreoRecuperacion(idPersonaCreado, persona.getCorreoRecuperacion());
                }
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(mapearMensajeErrorBD(e.getMessage()));
        }
    }

    /**
     * HU-22: Verifica si existe un usuario registrado por username o por DNI
     */
    public String verificarIdentificador(String identificador) {
        if (identificador == null || identificador.trim().isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Ingrese un nombre de usuario o DNI válido.");
        }

        String idLimpio = identificador.trim();

        // Buscar por username
        TypedQuery<Usuario> queryUser = entityManager.createQuery(
            "SELECT u FROM Usuario u WHERE LOWER(u.username) = LOWER(:username)", Usuario.class
        );
        queryUser.setParameter("username", idLimpio);
        List<Usuario> usuarios = queryUser.getResultList();

        if (!usuarios.isEmpty()) {
            return usuarios.get(0).getUsername();
        }

        // Si no encontró por username, buscar por DNI en Persona
        TypedQuery<Persona> queryPersona = entityManager.createQuery(
            "SELECT p FROM Persona p WHERE p.dni = :dni", Persona.class
        );
        queryPersona.setParameter("dni", idLimpio);
        List<Persona> personas = queryPersona.getResultList();

        if (!personas.isEmpty()) {
            int idPersona = personas.get(0).getIdPersona();
            TypedQuery<Usuario> queryUserByPersona = entityManager.createQuery(
                "SELECT u FROM Usuario u WHERE u.idPersona = :idPersona", Usuario.class
            );
            queryUserByPersona.setParameter("idPersona", idPersona);
            List<Usuario> userList = queryUserByPersona.getResultList();
            if (!userList.isEmpty()) {
                return userList.get(0).getUsername();
            }
        }

        /**
         * Runtime exception.
         * @return resultado de tipo {@code throw new} producido por la operación.
         */
        throw new RuntimeException("No se encontró ninguna cuenta asociada al usuario o DNI ingresado.");
    }

    /**
     * HU-22: Obtiene los datos del usuario verificado, incluyendo si tiene celular asociado y enmascarado
     */
    public java.util.Map<String, Object> verificarIdentificadorDetallado(String identificador) {
        if (!passwordRecoveryEnabled) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("La recuperación automática de contraseña está temporalmente deshabilitada por seguridad. Contacte al administrador.");
        }
        if (identificador == null || identificador.trim().isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Ingrese un nombre de usuario o DNI válido.");
        }

        String idLimpio = identificador.trim();
        Persona persona = null;
        Usuario usuario = null;

        // 1. Buscar por username
        TypedQuery<Usuario> queryUser = entityManager.createQuery(
            "SELECT u FROM Usuario u WHERE LOWER(u.username) = LOWER(:username)", Usuario.class
        );
        queryUser.setParameter("username", idLimpio);
        List<Usuario> usuarios = queryUser.getResultList();

        if (!usuarios.isEmpty()) {
            usuario = usuarios.get(0);
            persona = entityManager.find(Persona.class, usuario.getIdPersona());
        } else {
            // 2. Buscar por DNI en Persona
            TypedQuery<Persona> queryPersona = entityManager.createQuery(
                "SELECT p FROM Persona p WHERE p.dni = :dni", Persona.class
            );
            queryPersona.setParameter("dni", idLimpio);
            List<Persona> personas = queryPersona.getResultList();

            if (!personas.isEmpty()) {
                persona = personas.get(0);
                TypedQuery<Usuario> queryUserByPersona = entityManager.createQuery(
                    "SELECT u FROM Usuario u WHERE u.idPersona = :idPersona", Usuario.class
                );
                queryUserByPersona.setParameter("idPersona", persona.getIdPersona());
                List<Usuario> userList = queryUserByPersona.getResultList();
                if (!userList.isEmpty()) {
                    usuario = userList.get(0);
                }
            }
        }

        if (usuario == null) {
            log.warn("[SECURITY] RECOVERY_VERIFICAR_NOT_FOUND identificador={}", idLimpio);
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("No se encontró ninguna cuenta asociada al usuario o DNI ingresado.");
        }

        log.info("[SECURITY] RECOVERY_VERIFICAR identificador={} tieneCelular={}",
                idLimpio, persona != null && persona.getCelular() != null && persona.getCelular().trim().length() == 9);

        java.util.Map<String, Object> resp = new java.util.HashMap<>();
        resp.put("username", usuario.getUsername());
        resp.put("idPersona", persona != null ? persona.getIdPersona() : null);

        String cel = (persona != null) ? persona.getCelular() : null;
        if (cel != null && cel.trim().length() == 9) {
            String limpio = cel.trim();
            String enmascarado = limpio.substring(0, 3) + "***" + limpio.substring(6);
            resp.put("tieneCelular", true);
            resp.put("celularEnmascarado", enmascarado);
        } else {
            resp.put("tieneCelular", false);
            resp.put("celularEnmascarado", null);
        }

        return resp;
    }

    /**
     * Genera código OTP para recuperación resolviendo el celular internamente sin exponerlo al cliente.
     */
    @Transactional
    public java.util.Map<String, Object> generarCodigoSmsPorIdentificador(String identificador, String tipoOperacion) {
        if (!passwordRecoveryEnabled) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("La recuperación automática de contraseña está temporalmente deshabilitada por seguridad. Contacte al administrador.");
        }
        if (identificador == null || identificador.trim().isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Ingrese un nombre de usuario o DNI válido.");
        }

        String idLimpio = identificador.trim();
        Persona persona = null;

        TypedQuery<Usuario> queryUser = entityManager.createQuery(
            "SELECT u FROM Usuario u WHERE LOWER(u.username) = LOWER(:username)", Usuario.class
        );
        queryUser.setParameter("username", idLimpio);
        List<Usuario> usuarios = queryUser.getResultList();

        if (!usuarios.isEmpty()) {
            persona = entityManager.find(Persona.class, usuarios.get(0).getIdPersona());
        } else {
            TypedQuery<Persona> queryPersona = entityManager.createQuery(
                "SELECT p FROM Persona p WHERE p.dni = :dni", Persona.class
            );
            queryPersona.setParameter("dni", idLimpio);
            List<Persona> personas = queryPersona.getResultList();
            if (!personas.isEmpty()) {
                persona = personas.get(0);
            }
        }

        if (persona == null || persona.getCelular() == null || persona.getCelular().trim().length() != 9) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("La cuenta no tiene un número de celular registrado.");
        }

        return generarCodigoSms(persona.getCelular().trim(), tipoOperacion, persona.getIdPersona());
    }

    /**
     * HU-22: Restablece la contraseña delegando el hasheado nativo y la actualización a SP_ActualizarPassword
     */
    @Transactional
    public void restablecerContrasenia(RecuperarPasswordDTO dto) {
        if (!passwordRecoveryEnabled) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("La recuperación automática de contraseña está temporalmente deshabilitada por seguridad. Contacte al administrador.");
        }
        if (dto == null) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Los datos de restablecimiento son obligatorios.");
        }
        if (dto.getCodigoSms() == null || !dto.getCodigoSms().trim().matches("\\d{6}")) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("El código de verificación OTP de 6 dígitos es obligatorio.");
        }

        String nuevaDescifrada = rsaCryptoService.decryptPassword(dto.getNuevaContrasenia());
        String confirmarDescifrada = rsaCryptoService.decryptPassword(dto.getConfirmarContrasenia());

        if (nuevaDescifrada == null || nuevaDescifrada.trim().isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("La nueva contraseña no puede estar vacía.");
        }

        if (!nuevaDescifrada.equals(confirmarDescifrada)) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Las contraseñas no coinciden. Verifíquelas e intente nuevamente.");
        }

        if (nuevaDescifrada.length() < 8) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("La contraseña debe tener como mínimo 8 caracteres.");
        }

        try {
            StoredProcedureQuery sp = entityManager.createStoredProcedureQuery("dbo.SP_ActualizarPassword");
            sp.registerStoredProcedureParameter("identificador", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("nueva_contrasenia", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codigo_sms", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("resultado", Integer.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("mensaje", String.class, ParameterMode.OUT);

            sp.setParameter("identificador", dto.getIdentificador() != null ? dto.getIdentificador().trim() : "");
            sp.setParameter("nueva_contrasenia", nuevaDescifrada);
            sp.setParameter("codigo_sms", dto.getCodigoSms().trim());
            sp.execute();

            Integer resultado = (Integer) sp.getOutputParameterValue("resultado");
            String mensaje = (String) sp.getOutputParameterValue("mensaje");

            if (resultado == null || resultado != 0) {
                throw new RuntimeException(mapearMensajeErrorBD(mensaje));
            }
            log.info("[SECURITY] RECOVERY_PASSWORD_RESET identificador={}",
                    dto.getIdentificador() != null ? dto.getIdentificador().trim() : "");
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(mapearMensajeErrorBD(e.getMessage()));
        }
    }

    /**
     * Cambio de contraseña desde el perfil del usuario ya autenticado vía JWT.
     */
    @Transactional
    public void cambiarPasswordAutenticado(String usernameAutenticado, RecuperarPasswordDTO dto) {
        if (usernameAutenticado == null || usernameAutenticado.trim().isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("No se pudo identificar al usuario autenticado.");
        }
        if (dto == null) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Los datos de actualización son obligatorios.");
        }

        String nuevaDescifrada = rsaCryptoService.decryptPassword(dto.getNuevaContrasenia());
        String confirmarDescifrada = rsaCryptoService.decryptPassword(dto.getConfirmarContrasenia());
        PasswordSecurityService.validarPoliticaYLongitud(nuevaDescifrada, confirmarDescifrada);

        if (usuarioRepository != null) {
            Usuario usuario = buscarUsuarioPorIdentificadorSafe(usernameAutenticado.trim());
            if (usuario == null) {
                usuario = usuarioRepository.findByUsername(usernameAutenticado.trim());
            }
            if (usuario == null) {
                /**
                 * Runtime exception.
                 * @return resultado de tipo {@code throw new} producido por la operación.
                 */
                throw new RuntimeException("No se encontró el usuario autenticado.");
            }
            String hashBcrypt = getPasswordSecurityService().hashear(nuevaDescifrada);
            usuarioRepository.actualizarPassword(usuario.getIdUsuario(), hashBcrypt);
            log.info("[SECURITY] PASSWORD_CHANGED_AUTH_BCRYPT usuario={}", usernameAutenticado.trim());
            return;
        }

        try {
            StoredProcedureQuery sp = entityManager.createStoredProcedureQuery("dbo.SP_ActualizarPassword");
            sp.registerStoredProcedureParameter("identificador", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("nueva_contrasenia", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codigo_sms", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("resultado", Integer.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("mensaje", String.class, ParameterMode.OUT);

            sp.setParameter("identificador", usernameAutenticado.trim());
            sp.setParameter("nueva_contrasenia", nuevaDescifrada);
            sp.setParameter("codigo_sms", null);
            sp.execute();

            Integer resultado = (Integer) sp.getOutputParameterValue("resultado");
            String mensaje = (String) sp.getOutputParameterValue("mensaje");
            if (resultado == null || resultado != 0) {
                throw new RuntimeException(mapearMensajeErrorBD(mensaje));
            }
            log.info("[SECURITY] PASSWORD_CHANGED_AUTH usuario={}", usernameAutenticado.trim());
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error al actualizar contraseña autenticada para usuario={}: {}", usernameAutenticado, e.getMessage());
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("No se pudo actualizar la contraseña.");
        }
    }

    /**
     * Genera un código OTP de 6 dígitos para validación SMS (válido por 5 minutos)
     */
    @Transactional
    public java.util.Map<String, Object> generarCodigoSms(String celular, String tipoOperacion, Integer idPersona) {
        String tipoNorm = tipoOperacion != null ? tipoOperacion.trim().toUpperCase(Locale.ROOT) : "REGISTRO";
        if ("RECUPERACION".equals(tipoNorm) && !passwordRecoveryEnabled) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("La recuperación automática de contraseña está temporalmente deshabilitada por seguridad. Contacte al administrador.");
        }
        if (celular == null || celular.trim().length() != 9 || !celular.trim().startsWith("9")) {
            throw new RuntimeException("El número de celular debe tener exactamente 9 dígitos y comenzar con 9 (Perú).");
        }

        try {
            StoredProcedureQuery sp = entityManager.createStoredProcedureQuery("dbo.SP_GenerarCodigoSMS");
            sp.registerStoredProcedureParameter("celular", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("tipo_operacion", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("id_persona", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codigo_generado", String.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("resultado", Integer.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("mensaje", String.class, ParameterMode.OUT);

            sp.setParameter("celular", celular.trim());
            sp.setParameter("tipo_operacion", tipoNorm);
            sp.setParameter("id_persona", idPersona);

            sp.execute();

            Integer resultado = (Integer) sp.getOutputParameterValue("resultado");
            String mensaje = (String) sp.getOutputParameterValue("mensaje");
            String codigoGenerado = (String) sp.getOutputParameterValue("codigo_generado");

            if (resultado == null || resultado != 0) {
                /**
                 * Runtime exception.
                 * @return resultado de tipo {@code throw new} producido por la operación.
                 */
                throw new RuntimeException(mensaje != null ? mensaje : "Error al generar código SMS.");
            }

            java.util.Map<String, Object> resp = new java.util.HashMap<>();
            resp.put("resultado", resultado);
            resp.put("mensaje", mensaje);
            if (exposeSimulatedSmsCode) {
                resp.put("codigoSmsSimulado", codigoGenerado);
            }
            return resp;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error al generar código SMS para tipoOperacion={}: {}", tipoNorm, e.getMessage());
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Error al generar código de verificación SMS.");
        }
    }

    /**
     * Valida un código OTP de 6 dígitos ingresado por el usuario
     */
    @Transactional
    public java.util.Map<String, Object> validarCodigoSms(String celular, String codigoIngresado, String tipoOperacion) {
        if (celular == null || celular.trim().length() != 9) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("El número de celular debe tener exactamente 9 dígitos.");
        }
        if (codigoIngresado == null || codigoIngresado.trim().length() != 6) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("El código de verificación debe tener 6 dígitos.");
        }

        try {
            StoredProcedureQuery sp = entityManager.createStoredProcedureQuery("dbo.SP_ValidarCodigoSMS");
            sp.registerStoredProcedureParameter("celular", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codigo_ingresado", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("tipo_operacion", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("es_valido", Boolean.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("resultado", Integer.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("mensaje", String.class, ParameterMode.OUT);

            sp.setParameter("celular", celular.trim());
            sp.setParameter("codigo_ingresado", codigoIngresado.trim());
            sp.setParameter("tipo_operacion", tipoOperacion != null ? tipoOperacion.trim().toUpperCase() : "REGISTRO");

            sp.execute();

            Boolean esValido = (Boolean) sp.getOutputParameterValue("es_valido");
            Integer resultado = (Integer) sp.getOutputParameterValue("resultado");
            String mensaje = (String) sp.getOutputParameterValue("mensaje");

            if (esValido == null || !esValido) {
                /**
                 * Runtime exception.
                 * @return resultado de tipo {@code throw new} producido por la operación.
                 */
                throw new RuntimeException(mensaje != null ? mensaje : "Código SMS inválido o expirado.");
            }

            java.util.Map<String, Object> resp = new java.util.HashMap<>();
            resp.put("esValido", true);
            resp.put("mensaje", mensaje);
            return resp;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error al validar código SMS: {}", e.getMessage());
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Error al validar código de verificación SMS.");
        }
    }

    /**
     * Mapea códigos de restricción de SQL Server a mensajes amigables para el usuario
     */
    private String mapearMensajeErrorBD(String error) {
        if (error == null) return "Error en la operación de base de datos.";
        if (error.contains("UQ_Persona_Dni")) {
            return "El número de DNI ingresado ya se encuentra registrado en el sistema.";
        }
        if (error.contains("UQ_Persona_NombreApellido")) {
            return "Ya existe una persona registrada con los mismos nombres y apellidos.";
        }
        if (error.contains("CK_Persona_FechaNacimiento")) {
            return "La fecha de nacimiento no puede ser la fecha actual ni una fecha futura, y debe tener al menos 12 años de edad.";
        }
        if (error.contains("CK_Persona_Dni")) {
            return "El DNI es obligatorio y debe contener exactamente 8 dígitos numéricos.";
        }
        if (error.contains("CK_Persona_CelularPeru") || error.contains("50007") || error.contains("50020")) {
            return "El número de celular debe contener exactamente 9 dígitos numéricos y comenzar con 9 (Perú).";
        }
        if (error.contains("CK_Persona_NoVacio")) {
            return "Los nombres, apellidos y DNI son obligatorios y no pueden estar vacíos.";
        }
        if (error.contains("CK_Usuario_ContraseniaNoVacia") || error.contains("mínimo 8") || error.contains("50001") || error.contains("50010")) {
            return "La contraseña debe tener como mínimo 8 caracteres.";
        }
        if (error.contains("50002") || error.contains("50011")) {
            return "La contraseña debe incluir al menos una letra mayúscula (A-Z).";
        }
        if (error.contains("50003") || error.contains("50012")) {
            return "La contraseña debe incluir al menos una letra minúscula (a-z).";
        }
        if (error.contains("50004") || error.contains("50013")) {
            return "La contraseña debe incluir al menos un número (0-9).";
        }
        if (error.contains("50005") || error.contains("50014")) {
            return "La contraseña debe incluir al menos un carácter especial o signo.";
        }
        if (error.contains("UQ_Usuario_Usuario")) {
            return "El nombre de usuario institucional ya se encuentra registrado.";
        }
        String sanitizado = ErrorSanitizer.sanitizarTexto(
                error,
                "No se pudo completar la operación en la base de datos. Verifique los datos ingresados."
        );
        if (!sanitizado.equals(error.trim())) {
            log.warn("Mensaje de BD sanitizado antes de exponer al cliente: {}", error);
        }
        return sanitizado;
    }
}