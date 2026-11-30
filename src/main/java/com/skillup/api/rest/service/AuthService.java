package com.skillup.api.rest.service;

import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillup.api.rest.config.ErrorSanitizer;

import com.skillup.api.rest.dtos.LoginRequest;
import com.skillup.api.rest.dtos.LoginResponse;
import com.skillup.api.rest.dtos.RegistroRequest;
import com.skillup.api.rest.dtos.RecuperarPasswordDTO;
import com.skillup.api.rest.exception.TooManyLoginAttemptsException;
import com.skillup.api.rest.model.Persona;
import com.skillup.api.rest.model.Usuario;

import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;
import jakarta.persistence.TypedQuery;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private RsaCryptoService rsaCryptoService;

    @Autowired(required = false)
    private JwtTokenService jwtTokenService;

    @Autowired(required = false)
    private PasswordRecoveryService passwordRecoveryService;

    @Value("${app.security.recovery.enabled:false}")
    private boolean passwordRecoveryEnabled = false;

    @Value("${app.security.sms.expose-simulated-code:false}")
    private boolean exposeSimulatedSmsCode = false;

    private JwtTokenService getJwtService() {
        if (this.jwtTokenService == null) {
            this.jwtTokenService = new JwtTokenService();
        }
        return this.jwtTokenService;
    }

    public void setPasswordRecoveryEnabled(boolean passwordRecoveryEnabled) {
        this.passwordRecoveryEnabled = passwordRecoveryEnabled;
    }

    public void setExposeSimulatedSmsCode(boolean exposeSimulatedSmsCode) {
        this.exposeSimulatedSmsCode = exposeSimulatedSmsCode;
    }

    /**
     * Valida el login delegando la verificación a la Base de Datos (SP_ValidarLogin)
     * La BD valida el hash criptográfico SHA2_512 con Salt y retorna los datos del usuario.
     */
    public LoginResponse validarLogin(LoginRequest loginRequest) {
        if (loginRequest == null || loginRequest.getUsername() == null || loginRequest.getContrasenia() == null) {
            throw new RuntimeException("Credenciales incorrectas");
        }

        String contraseniaDescifrada = rsaCryptoService.decryptPassword(loginRequest.getContrasenia());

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

            sp.setParameter("identificador", loginRequest.getUsername().trim());
            sp.setParameter("contrasenia", contraseniaDescifrada);
            sp.execute();

            Boolean esValido = (Boolean) sp.getOutputParameterValue("es_valido");
            String mensaje = (String) sp.getOutputParameterValue("mensaje");

            if (esValido == null || !esValido) {
                String mensajeError = (mensaje != null && !mensaje.trim().isEmpty())
                        ? mensaje
                        : "Credenciales incorrectas";
                lanzarExcepcionPorFalloLogin(loginRequest.getUsername().trim(), mensajeError);
            }

            Integer idUsuario = (Integer) sp.getOutputParameterValue("id_usuario");
            Integer idPersona = (Integer) sp.getOutputParameterValue("id_persona");
            String rol = (String) sp.getOutputParameterValue("rol");
            String nombreCompleto = (String) sp.getOutputParameterValue("nombre_completo");
            String usuarioRetorno = (String) sp.getOutputParameterValue("usuario_retorno");
            Integer idRolEspecifico = (Integer) sp.getOutputParameterValue("id_rol_especifico");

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
                    loginRequest.getUsername(), e.getMessage());
            throw new RuntimeException("Error interno durante la autenticación.");
        }
    }

    /**
     * Evalúa el fallo de login devuelto por SP_ValidarLogin para distinguir
     * credenciales inválidas (401) de bloqueo temporal por exceso de intentos (429).
     */
    private void lanzarExcepcionPorFalloLogin(String identificador, String mensajeError) {
        if (esCuentaDeshabilitadaPorEvaluacion(mensajeError)) {
            log.warn("[SECURITY] LOGIN_FAIL_DISABLED identificador={}", identificador);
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
            throw new TooManyLoginAttemptsException(mensajeBloqueo, retryAfter);
        }

        log.warn("[SECURITY] LOGIN_FAIL identificador={}", identificador);
        throw new RuntimeException(mensajeError);
    }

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
            throw new RuntimeException("El registro público solo permite roles 'estudiante' o 'docente'. No está autorizado a registrar cuentas de administrador.");
        }

        ejecutarSPRegistro(request, rol.toLowerCase());
    }

    /**
     * Registro de administradores deshabilitado: Solo existe un administrador principal.
     */
    @Transactional
    public void registrarAdmin(RegistroRequest request, String rolEjecutor) {
        throw new RuntimeException("Acceso restringido: no está permitido registrar más administradores en la plataforma. Solo existe una cuenta de administrador.");
    }

    private void validarEstructuraRegistro(RegistroRequest request) {
        if (request == null || request.getPersona() == null || request.getUsuario() == null) {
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

            if (passwordRecoveryService != null && persona.getCorreoRecuperacion() != null
                    && !persona.getCorreoRecuperacion().trim().isEmpty()) {
                Integer idPersonaCreado = null;
                Object idUsrObj = sp.getOutputParameterValue("id_usuario");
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

        throw new RuntimeException("No se encontró ninguna cuenta asociada al usuario o DNI ingresado.");
    }

    /**
     * HU-22: Obtiene los datos del usuario verificado, incluyendo si tiene celular asociado y enmascarado
     */
    public java.util.Map<String, Object> verificarIdentificadorDetallado(String identificador) {
        if (!passwordRecoveryEnabled) {
            throw new RuntimeException("La recuperación automática de contraseña está temporalmente deshabilitada por seguridad. Contacte al administrador.");
        }
        if (identificador == null || identificador.trim().isEmpty()) {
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
            throw new RuntimeException("La recuperación automática de contraseña está temporalmente deshabilitada por seguridad. Contacte al administrador.");
        }
        if (identificador == null || identificador.trim().isEmpty()) {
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
            throw new RuntimeException("La recuperación automática de contraseña está temporalmente deshabilitada por seguridad. Contacte al administrador.");
        }
        if (dto == null) {
            throw new RuntimeException("Los datos de restablecimiento son obligatorios.");
        }
        if (dto.getCodigoSms() == null || !dto.getCodigoSms().trim().matches("\\d{6}")) {
            throw new RuntimeException("El código de verificación OTP de 6 dígitos es obligatorio.");
        }

        String nuevaDescifrada = rsaCryptoService.decryptPassword(dto.getNuevaContrasenia());
        String confirmarDescifrada = rsaCryptoService.decryptPassword(dto.getConfirmarContrasenia());

        if (nuevaDescifrada == null || nuevaDescifrada.trim().isEmpty()) {
            throw new RuntimeException("La nueva contraseña no puede estar vacía.");
        }

        if (!nuevaDescifrada.equals(confirmarDescifrada)) {
            throw new RuntimeException("Las contraseñas no coinciden. Verifíquelas e intente nuevamente.");
        }

        if (nuevaDescifrada.length() < 8) {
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
            throw new RuntimeException("No se pudo identificar al usuario autenticado.");
        }
        if (dto == null) {
            throw new RuntimeException("Los datos de actualización son obligatorios.");
        }

        String nuevaDescifrada = rsaCryptoService.decryptPassword(dto.getNuevaContrasenia());
        String confirmarDescifrada = rsaCryptoService.decryptPassword(dto.getConfirmarContrasenia());
        PasswordRecoveryService.validarNuevaContrasenia(nuevaDescifrada, confirmarDescifrada);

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
            throw new RuntimeException("Error al generar código de verificación SMS.");
        }
    }

    /**
     * Valida un código OTP de 6 dígitos ingresado por el usuario
     */
    @Transactional
    public java.util.Map<String, Object> validarCodigoSms(String celular, String codigoIngresado, String tipoOperacion) {
        if (celular == null || celular.trim().length() != 9) {
            throw new RuntimeException("El número de celular debe tener exactamente 9 dígitos.");
        }
        if (codigoIngresado == null || codigoIngresado.trim().length() != 6) {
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