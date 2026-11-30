package com.skillup.api.rest.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.skillup.api.rest.config.ErrorSanitizer;
import com.skillup.api.rest.dtos.RecuperarPasswordDTO;
import com.skillup.api.rest.exception.TooManyLoginAttemptsException;
import com.skillup.api.rest.model.CorreoRecuperacion;
import com.skillup.api.rest.model.Persona;
import com.skillup.api.rest.model.TokenRecuperacionPassword;
import com.skillup.api.rest.model.Usuario;
import com.skillup.api.rest.repository.CorreoRecuperacionRepository;
import com.skillup.api.rest.repository.TokenRecuperacionPasswordRepository;
import com.skillup.api.rest.repository.UsuarioRepository;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;
import jakarta.persistence.TypedQuery;

/**
 * Gestión segura de recuperación de contraseña mediante código OTP de un solo uso
 * enviado al correo personal de recuperación (H03, H04, H11).
 */
@Service
public class PasswordRecoveryService {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(PasswordRecoveryService.class);

    private static final String MENSAJE_SOLICITUD_GENERICO =
            "Si existe una cuenta con un correo de recuperación registrado, enviaremos un código de verificación de 6 dígitos.";
    private static final String MENSAJE_OTP_INVALIDO =
            "Código de verificación inválido o expirado.";

    private static final Pattern PAT_EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    /** Referencia configurada para pat upper. */
    private static final Pattern PAT_UPPER = Pattern.compile("[A-Z]");
    /** Referencia configurada para pat lower. */
    private static final Pattern PAT_LOWER = Pattern.compile("[a-z]");
    /** Referencia configurada para pat digit. */
    private static final Pattern PAT_DIGIT = Pattern.compile("[0-9]");
    /** Referencia configurada para pat special. */
    private static final Pattern PAT_SPECIAL = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?~`]");

    /** Referencia configurada para cooldown ms. */
    private static final long COOLDOWN_MS = 60_000L;
    /** Referencia configurada para window ms. */
    private static final long WINDOW_MS = 15 * 60_000L;
    /** Referencia configurada para max requests per window. */
    private static final int MAX_REQUESTS_PER_WINDOW = 5;

    /** Referencia configurada para secure random. */
    private final SecureRandom secureRandom = new SecureRandom();
    /** Referencia configurada para last request at. */
    private final ConcurrentHashMap<String, Long> lastRequestAt = new ConcurrentHashMap<>();
    /** Referencia configurada para request history. */
    private final ConcurrentHashMap<String, Deque<Long>> requestHistory = new ConcurrentHashMap<>();

    /** Referencia configurada para correo recuperacion repository. */
    @Autowired
    private CorreoRecuperacionRepository correoRecuperacionRepository;

    /** Referencia configurada para token repository. */
    @Autowired
    private TokenRecuperacionPasswordRepository tokenRepository;

    /** Referencia configurada para email notification service. */
    @Autowired
    private EmailNotificationService emailNotificationService;

    /** Referencia configurada para rsa crypto service. */
    @Autowired
    private RsaCryptoService rsaCryptoService;

    /** Referencia configurada para usuario repository. */
    @Autowired
    private UsuarioRepository usuarioRepository;

    /** Referencia configurada para password security service. */
    @Autowired(required = false)
    private PasswordSecurityService passwordSecurityService;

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

    /** Referencia configurada para entity manager. */
    @PersistenceContext
    private EntityManager entityManager;

    /** Referencia configurada para jdbc template. */
    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    /** Referencia configurada para transaction manager. */
    @Autowired(required = false)
    private PlatformTransactionManager transactionManager;

    /** Referencia configurada para otp expiration minutes. */
    @Value("${app.security.recovery.otp-expiration-minutes:10}")
    private int otpExpirationMinutes = 10;

    /** Referencia configurada para max attempts. */
    @Value("${app.security.recovery.max-attempts:5}")
    private int maxAttempts = 5;

    /** Referencia configurada para tablas verificadas. */
    private volatile boolean tablasVerificadas = false;

    /**
     * Asigna otp expiration minutes.
     * @param otpExpirationMinutes parámetro de entrada (otp expiration minutes).
     */
    public void setOtpExpirationMinutes(int otpExpirationMinutes) {
        this.otpExpirationMinutes = otpExpirationMinutes;
    }

    /**
     * Asigna max attempts.
     * @param maxAttempts parámetro de entrada (max attempts).
     */
    public void setMaxAttempts(int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    /**
     * Asegurar tablas existen.
     */
    @PostConstruct
    public synchronized void asegurarTablasExisten() {
        if (tablasVerificadas || jdbcTemplate == null) {
            return;
        }
        try {
            jdbcTemplate.execute(
                "IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'correo_recuperacion' AND schema_id = SCHEMA_ID('dbo')) " +
                "BEGIN " +
                "  CREATE TABLE dbo.correo_recuperacion (" +
                "    id_persona INT PRIMARY KEY, " +
                "    correo NVARCHAR(255) NOT NULL, " +
                "    fecha_actualizacion DATETIME2 NOT NULL DEFAULT GETDATE()" +
                "  ); " +
                "END"
            );
            jdbcTemplate.execute(
                "IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'token_recuperacion_password' AND schema_id = SCHEMA_ID('dbo')) " +
                "BEGIN " +
                "  CREATE TABLE dbo.token_recuperacion_password (" +
                "    id_token BIGINT IDENTITY(1,1) PRIMARY KEY, " +
                "    id_usuario INT NOT NULL, " +
                "    id_persona INT NOT NULL, " +
                "    codigo_hash NVARCHAR(160) NOT NULL, " +
                "    expira_en DATETIME2 NOT NULL, " +
                "    intentos INT NOT NULL DEFAULT 0, " +
                "    usado BIT NOT NULL DEFAULT 0, " +
                "    creado_en DATETIME2 NOT NULL DEFAULT GETDATE()" +
                "  ); " +
                "END"
            );
            tablasVerificadas = true;
            log.info("Tablas dbo.correo_recuperacion y dbo.token_recuperacion_password verificadas.");
        } catch (Exception e) {
            log.warn("No se pudieron verificar/crear las tablas de recuperación automáticamente: {}", e.getMessage());
        }
    }

    /**
     * Obtiene correo recuperacion.
     * @param idPersona parámetro de entrada (id persona).
     * @return resultado de tipo {@code Optional<String>} producido por la operación.
     */
    public Optional<String> obtenerCorreoRecuperacion(int idPersona) {
        if (!tablasVerificadas) {
            asegurarTablasExisten();
        }
        return correoRecuperacionRepository.findById(idPersona).map(CorreoRecuperacion::getCorreo);
    }

    /**
     * Valida formato correo.
     * @param correo parámetro de entrada (correo).
     */
    public void validarFormatoCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            return;
        }
        String norm = correo.trim().toLowerCase(Locale.ROOT);
        if (norm.length() > 254 || norm.contains("..") || !PAT_EMAIL.matcher(norm).matches()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Ingrese un correo electrónico de recuperación válido.");
        }
    }

    /**
     * Guarda correo recuperacion.
     * @param idPersona parámetro de entrada (id persona).
     * @param correo parámetro de entrada (correo).
     */
    public void guardarCorreoRecuperacion(int idPersona, String correo) {
        if (correo == null) {
            return;
        }
        if (!tablasVerificadas) {
            asegurarTablasExisten();
        }

        String norm = correo.trim().toLowerCase(Locale.ROOT);
        if (norm.isEmpty()) {
            if (correoRecuperacionRepository.existsById(idPersona)) {
                correoRecuperacionRepository.deleteById(idPersona);
            }
            return;
        }

        validarFormatoCorreo(norm);

        Optional<CorreoRecuperacion> existente = correoRecuperacionRepository.findByCorreoIgnoreCase(norm);
        if (existente.isPresent() && !Integer.valueOf(idPersona).equals(existente.get().getIdPersona())) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Este correo electrónico ya se encuentra asociado a otra cuenta.");
        }

        CorreoRecuperacion entidad = correoRecuperacionRepository.findById(idPersona)
                .orElseGet(CorreoRecuperacion::new);
        entidad.setIdPersona(idPersona);
        entidad.setCorreo(norm);
        entidad.setFechaActualizacion(new Date());
        correoRecuperacionRepository.save(entidad);
    }

    /**
     * Genera y envía un OTP de 6 dígitos al correo personal de recuperación con protección anti-enumeración (H11).
     */
    public String solicitarCodigoRecuperacion(String identificador, String clientIp) {
        if (identificador == null || identificador.trim().isEmpty()) {
            /**
             * Runtime exception.
             * @param usuario parámetro de entrada (usuario).
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Ingrese su usuario, DNI o correo de recuperación.");
        }
        if (!emailNotificationService.isConfigured()) {
            /**
             * Illegal state exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new IllegalStateException("La recuperación por correo aún no está configurada en el servidor. Contacte al administrador.");
        }
        if (!tablasVerificadas) {
            asegurarTablasExisten();
        }

        String idTrimmed = identificador.trim();
        verificarRateLimit(idTrimmed, clientIp);

        Optional<Usuario> usuarioOpt = resolverUsuarioPorIdentificador(idTrimmed);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            Optional<CorreoRecuperacion> correoOpt = correoRecuperacionRepository.findById(usuario.getIdPersona());
            if (correoOpt.isPresent() && correoOpt.get().getCorreo() != null && !correoOpt.get().getCorreo().isBlank()) {
                List<TokenRecuperacionPassword> previos = tokenRepository.findByIdUsuarioAndUsadoFalse(usuario.getIdUsuario());
                if (previos != null && !previos.isEmpty()) {
                    for (TokenRecuperacionPassword t : previos) {
                        t.setUsado(true);
                    }
                    tokenRepository.saveAll(previos);
                }

                String otp = String.format(Locale.ROOT, "%06d", 100000 + secureRandom.nextInt(900000));
                String hash = generarHashOtp(otp);

                Date ahora = new Date();
                Date expira = new Date(ahora.getTime() + Math.max(1, otpExpirationMinutes) * 60_000L);

                TokenRecuperacionPassword token = new TokenRecuperacionPassword();
                token.setIdUsuario(usuario.getIdUsuario());
                token.setIdPersona(usuario.getIdPersona());
                token.setCodigoHash(hash);
                token.setCreadoEn(ahora);
                token.setExpiraEn(expira);
                token.setIntentos(0);
                token.setUsado(false);
                tokenRepository.save(token);

                emailNotificationService.enviarCodigoRecuperacion(
                        correoOpt.get().getCorreo(), otp, Math.max(1, otpExpirationMinutes));
                log.info("[SECURITY] RECOVERY_OTP_SENT idUsuario={}", usuario.getIdUsuario());
            } else {
                log.warn("[SECURITY] RECOVERY_OTP_SKIPPED_NO_EMAIL idUsuario={}", usuario.getIdUsuario());
            }
        } else {
            log.info("[SECURITY] RECOVERY_OTP_UNKNOWN_IDENTIFIER");
        }

        return MENSAJE_SOLICITUD_GENERICO;
    }

    /**
     * Valida que el código OTP de 6 dígitos sea correcto y esté vigente sin consumirlo todavía,
     * permitiendo avanzar al paso de ingreso de nueva contraseña en el flujo multipaso.
     */
    public void verificarCodigoOtp(String identificador, String codigoOtp) {
        if (identificador == null || identificador.trim().isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("El identificador es obligatorio.");
        }
        if (codigoOtp == null || !codigoOtp.trim().matches("\\d{6}")) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("El código de verificación de 6 dígitos es obligatorio.");
        }
        if (!tablasVerificadas) {
            asegurarTablasExisten();
        }

        Optional<Usuario> usuarioOpt = resolverUsuarioPorIdentificador(identificador.trim());
        if (usuarioOpt.isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException(MENSAJE_OTP_INVALIDO);
        }
        validarTokenActivoSinConsumir(usuarioOpt.get(), codigoOtp.trim());
        log.info("[SECURITY] RECOVERY_OTP_VERIFIED idUsuario={}", usuarioOpt.get().getIdUsuario());
    }

    /**
     * Valida token activo sin consumir.
     * @param usuario parámetro de entrada (usuario).
     * @param codigoOtp parámetro de entrada (codigo otp).
     * @return resultado de tipo {@code TokenRecuperacionPassword} producido por la operación.
     */
    private TokenRecuperacionPassword validarTokenActivoSinConsumir(Usuario usuario, String codigoOtp) {
        Optional<TokenRecuperacionPassword> tokenOpt =
                tokenRepository.findTopByIdUsuarioAndUsadoFalseOrderByCreadoEnDesc(usuario.getIdUsuario());
        if (tokenOpt.isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException(MENSAJE_OTP_INVALIDO);
        }

        TokenRecuperacionPassword token = tokenOpt.get();
        Date ahora = new Date();
        if (token.getExpiraEn() == null || token.getExpiraEn().before(ahora)) {
            token.setUsado(true);
            tokenRepository.save(token);
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException(MENSAJE_OTP_INVALIDO);
        }

        int limiteIntentos = Math.max(1, maxAttempts);
        if (token.getIntentos() >= limiteIntentos) {
            token.setUsado(true);
            tokenRepository.save(token);
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException(MENSAJE_OTP_INVALIDO);
        }

        if (!verificarHashOtp(token.getCodigoHash(), codigoOtp)) {
            int nuevosIntentos = token.getIntentos() + 1;
            token.setIntentos(nuevosIntentos);
            if (nuevosIntentos >= limiteIntentos) {
                token.setUsado(true);
            }
            tokenRepository.save(token);
            log.warn("[SECURITY] RECOVERY_OTP_INVALID idUsuario={} intentos={}", usuario.getIdUsuario(), nuevosIntentos);
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException(MENSAJE_OTP_INVALIDO);
        }

        return token;
    }

    /**
     * Valida el OTP recibido por correo y actualiza la contraseña sin silenciar ni revertir el conteo de intentos fallidos.
     */
    public void restablecerConCorreoOtp(RecuperarPasswordDTO dto) {
        if (dto == null || dto.getIdentificador() == null || dto.getIdentificador().trim().isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Los datos de restablecimiento son obligatorios.");
        }
        String codigoOtp = dto.getCodigoVerificacion();
        if (codigoOtp == null || !codigoOtp.trim().matches("\\d{6}")) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("El código de verificación de 6 dígitos es obligatorio.");
        }
        if (!tablasVerificadas) {
            asegurarTablasExisten();
        }

        String nuevaDescifrada = rsaCryptoService.decryptPassword(dto.getNuevaContrasenia());
        String confirmarDescifrada = rsaCryptoService.decryptPassword(dto.getConfirmarContrasenia());
        validarNuevaContrasenia(nuevaDescifrada, confirmarDescifrada);

        Optional<Usuario> usuarioOpt = resolverUsuarioPorIdentificador(dto.getIdentificador().trim());
        if (usuarioOpt.isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException(MENSAJE_OTP_INVALIDO);
        }
        Usuario usuario = usuarioOpt.get();
        TokenRecuperacionPassword token = validarTokenActivoSinConsumir(usuario, codigoOtp.trim());

        String hashBcrypt = getPasswordSecurityService().hashear(nuevaDescifrada);

        Runnable aplicarCambio = () -> {
            token.setUsado(true);
            tokenRepository.save(token);
            usuario.setContrasenia(hashBcrypt);
            usuario.setIntentosFallidos(0);
            usuario.setFecBloqueoHasta(null);
            usuarioRepository.save(usuario);
        };

        if (transactionManager != null) {
            new TransactionTemplate(transactionManager).executeWithoutResult(status -> aplicarCambio.run());
        } else {
            aplicarCambio.run();
        }

        log.info("[SECURITY] RECOVERY_PASSWORD_RESET_EMAIL_BCRYPT idUsuario={}", usuario.getIdUsuario());
    }

    /**
     * Valida nueva contrasenia.
     * @param nueva parámetro de entrada (nueva).
     * @param confirmar parámetro de entrada (confirmar).
     */
    public static void validarNuevaContrasenia(String nueva, String confirmar) {
        PasswordSecurityService.validarPoliticaYLongitud(nueva, confirmar);
    }

    /**
     * Verifica rate limit.
     * @param identificador parámetro de entrada (identificador).
     * @param clientIp parámetro de entrada (client ip).
     */
    private void verificarRateLimit(String identificador, String clientIp) {
        long ahora = System.currentTimeMillis();
        String idKey = "id:" + identificador.toLowerCase(Locale.ROOT);
        String ipKey = "ip:" + (clientIp != null && !clientIp.isBlank() ? clientIp.trim() : "unknown");

        Long ultimo = lastRequestAt.get(idKey);
        if (ultimo != null && (ahora - ultimo) < COOLDOWN_MS) {
            long restante = Math.max(1L, (COOLDOWN_MS - (ahora - ultimo) + 999L) / 1000L);
            throw new TooManyLoginAttemptsException(
                    "Por favor espera unos segundos antes de solicitar otro código de verificación.",
                    restante
            );
        }

        registrarYValidarVentana(idKey, ahora);
        registrarYValidarVentana(ipKey, ahora);
        lastRequestAt.put(idKey, ahora);
    }

    /**
     * Registra yvalidar ventana.
     * @param key parámetro de entrada (key).
     * @param ahora parámetro de entrada (ahora).
     */
    private void registrarYValidarVentana(String key, long ahora) {
        Deque<Long> cola = requestHistory.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (cola) {
            while (!cola.isEmpty() && (ahora - cola.peekFirst()) > WINDOW_MS) {
                cola.pollFirst();
            }
            if (cola.size() >= MAX_REQUESTS_PER_WINDOW) {
                long oldest = cola.peekFirst();
                long retryAfter = Math.max(1L, (WINDOW_MS - (ahora - oldest) + 999L) / 1000L);
                throw new TooManyLoginAttemptsException(
                        "Has superado el límite temporal de solicitudes de recuperación. Intenta más tarde.",
                        retryAfter
                );
            }
            cola.addLast(ahora);
        }
    }

    /**
     * Resolver usuario por identificador.
     * @param idTrimmed parámetro de entrada (id trimmed).
     * @return resultado de tipo {@code Optional<Usuario>} producido por la operación.
     */
    private Optional<Usuario> resolverUsuarioPorIdentificador(String idTrimmed) {
        if (entityManager != null) {
            TypedQuery<Usuario> qUser = entityManager.createQuery(
                    "SELECT u FROM Usuario u WHERE LOWER(u.username) = LOWER(:username)", Usuario.class);
            if (qUser != null) {
                qUser.setParameter("username", idTrimmed);
                List<Usuario> users = qUser.getResultList();
                if (users != null && !users.isEmpty()) {
                    return Optional.of(users.get(0));
                }
            }

            TypedQuery<Persona> qPersona = entityManager.createQuery(
                    "SELECT p FROM Persona p WHERE p.dni = :dni", Persona.class);
            if (qPersona != null) {
                qPersona.setParameter("dni", idTrimmed);
                List<Persona> personas = qPersona.getResultList();
                if (personas != null && !personas.isEmpty()) {
                    Optional<Usuario> byPersona = usuarioRepository.findByIdPersona(personas.get(0).getIdPersona());
                    if (byPersona.isPresent()) {
                        return byPersona;
                    }
                }
            }
        }

        Optional<CorreoRecuperacion> byCorreo = correoRecuperacionRepository.findByCorreoIgnoreCase(idTrimmed);
        if (byCorreo.isPresent()) {
            return usuarioRepository.findByIdPersona(byCorreo.get().getIdPersona());
        }
        return Optional.empty();
    }

    /**
     * Ejecutar sp actualizar password.
     * @param username parámetro de entrada (username).
     * @param nuevaContrasenia parámetro de entrada (nueva contrasenia).
     */
    private void ejecutarSpActualizarPassword(String username, String nuevaContrasenia) {
        try {
            StoredProcedureQuery sp = entityManager.createStoredProcedureQuery("dbo.SP_ActualizarPassword");
            sp.registerStoredProcedureParameter("identificador", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("nueva_contrasenia", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codigo_sms", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("resultado", Integer.class, ParameterMode.OUT);
            sp.registerStoredProcedureParameter("mensaje", String.class, ParameterMode.OUT);

            sp.setParameter("identificador", username);
            sp.setParameter("nueva_contrasenia", nuevaContrasenia);
            sp.setParameter("codigo_sms", null);
            sp.execute();

            Integer resultado = (Integer) sp.getOutputParameterValue("resultado");
            String mensaje = (String) sp.getOutputParameterValue("mensaje");
            if (resultado == null || resultado != 0) {
                log.warn("SP_ActualizarPassword rechazó cambio de contraseña para usuario={}: {}", username, mensaje);
                throw new RuntimeException(ErrorSanitizer.sanitizarTexto(
                        mensaje, "No se pudo actualizar la contraseña. Verifique los requisitos de seguridad."));
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error inesperado al actualizar contraseña para usuario={}: {}", username, e.getMessage());
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("No se pudo actualizar la contraseña.");
        }
    }

    /**
     * Genera hash otp.
     * @param otp parámetro de entrada (otp).
     * @return resultado de tipo {@code String} producido por la operación.
     */
    private String generarHashOtp(String otp) {
        byte[] salt = new byte[16];
        secureRandom.nextBytes(salt);
        String saltHex = toHex(salt);
        return saltHex + ":" + sha256Hex(saltHex + ":" + otp);
    }

    /**
     * Verifica hash otp.
     * @param storedHash parámetro de entrada (stored hash).
     * @param codigoIngresado parámetro de entrada (codigo ingresado).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    private boolean verificarHashOtp(String storedHash, String codigoIngresado) {
        if (storedHash == null || codigoIngresado == null) {
            return false;
        }
        int sep = storedHash.indexOf(':');
        if (sep <= 0 || sep >= storedHash.length() - 1) {
            return false;
        }
        String saltHex = storedHash.substring(0, sep);
        String expectedHex = storedHash.substring(sep + 1);
        String actualHex = sha256Hex(saltHex + ":" + codigoIngresado);
        return MessageDigest.isEqual(
                expectedHex.getBytes(StandardCharsets.UTF_8),
                actualHex.getBytes(StandardCharsets.UTF_8)
        );
    }

    /**
     * Sha256 hex.
     * @param input parámetro de entrada (input).
     * @return resultado de tipo {@code String} producido por la operación.
     */
    private String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return toHex(digest);
        } catch (NoSuchAlgorithmException e) {
            /**
             * Illegal state exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    /**
     * To hex.
     * @param bytes parámetro de entrada (bytes).
     * @return resultado de tipo {@code String} producido por la operación.
     */
    private String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format(Locale.ROOT, "%02x", b));
        }
        return sb.toString();
    }
}
