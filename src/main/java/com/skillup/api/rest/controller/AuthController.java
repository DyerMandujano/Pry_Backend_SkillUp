package com.skillup.api.rest.controller;

// 1. Importaciones de Spring
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillup.api.rest.config.ErrorSanitizer;
// 2. Importaciones de tus DTOs
import com.skillup.api.rest.dtos.LoginRequest;
import com.skillup.api.rest.dtos.LoginResponse;
import com.skillup.api.rest.dtos.RegistroRequest;
import com.skillup.api.rest.exception.TooManyLoginAttemptsException;
// 3. Importaciones de tu Servicio
import com.skillup.api.rest.service.AuthService;
import com.skillup.api.rest.service.PasswordRecoveryService;
import com.skillup.api.rest.service.RsaCryptoService;

/**
 Controlador REST para manejar la autenticación (Login) y el Registro.
  Esta es la "puerta de entrada" (endpoint) para Angular.
  Reemplaza a LoginServlet.
 */
@RestController // (Spring) Marca esta clase como un Controlador REST (devuelve JSON)
@RequestMapping("/api/auth") // (Spring) URL base para todos los métodos: http://localhost:8080/api/auth
public class AuthController {

    // 4. Inyecta el servicio (la cocina)
    @Autowired
    private AuthService authService;

    /** Referencia configurada para rsa crypto service. */
    @Autowired
    private RsaCryptoService rsaCryptoService;

    /** Referencia configurada para password recovery service. */
    @Autowired(required = false)
    private PasswordRecoveryService passwordRecoveryService;

    /**
     * Expone la llave pública RSA (SPKI Base64) y la hora del servidor para cifrado RSA-OAEP en Angular.
     * Escucha en: GET http://localhost:8080/api/auth/public-key
     */
    @GetMapping("/public-key")
    public ResponseEntity<java.util.Map<String, Object>> obtenerLlavePublica() {
        java.util.Map<String, Object> resp = new java.util.HashMap<>();
        resp.put("publicKey", rsaCryptoService.getPublicKeyBase64());
        resp.put("algorithm", "RSA-OAEP-256");
        resp.put("serverTime", System.currentTimeMillis());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(resp);
    }

    /**
     * Endpoint para el Login de usuario.
     * Escucha en: POST http://localhost:8080/api/auth/login
     * Reemplaza tu antiguo LoginServlet.doPost()
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest loginRequest,
            jakarta.servlet.http.HttpServletRequest request) {
        
        try {
            // 1. Llama a la cocina (servicio) para validar (con rate limit por IP y login híbrido BCrypt)
            LoginResponse response = authService.validarLogin(loginRequest, resolveClientIp(request));
            

            return ResponseEntity.ok(response);
            
        } catch (TooManyLoginAttemptsException e) {

            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                                 .header(HttpHeaders.RETRY_AFTER, String.valueOf(e.getRetryAfterSeconds()))
                                 .body(ErrorSanitizer.sanitizar(e, "Cuenta bloqueada temporalmente por exceso de intentos."));

        } catch (RuntimeException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                 .body(ErrorSanitizer.sanitizar(e, "Credenciales incorrectas."));
        }
    }

    /**
     * Endpoint para el Registro de un nuevo usuario.
     * Escucha en: POST http://localhost:8080/api/auth/registrar
     * Reemplaza la lógica de registro de tu UsuarioDAO
     */
    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(@RequestBody RegistroRequest request) {
        
        try {
            // 1. Llama al servicio para ejecutar el registro transaccional
            authService.registrarUsuario(request);
            
            // 2. Si tiene éxito: Devuelve 200 OK con un mensaje
            return ResponseEntity.ok().body("Usuario registrado exitosamente");
            
        } catch (RuntimeException e) {

            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "No se pudo completar el registro."));
        }
    }

    /**
     * Endpoint exclusivo para que un ADMIN pueda crear otro usuario ADMIN.
     * Escucha en: POST http://localhost:8080/api/auth/registrar-admin
     */
    @PostMapping("/registrar-admin")
    public ResponseEntity<?> registrarAdmin(
            @RequestBody RegistroRequest request,
            @org.springframework.web.bind.annotation.RequestHeader(value = "X-User-Role", required = false) String rolHeader,
            @org.springframework.web.bind.annotation.RequestParam(value = "rolEjecutor", required = false) String rolParam) {
        
        try {
            // El rol ejecutor se puede enviar por Header HTTP o por query param
            String rolEjecutor = (rolHeader != null && !rolHeader.trim().isEmpty()) ? rolHeader : rolParam;
            
            authService.registrarAdmin(request, rolEjecutor);
            return ResponseEntity.ok().body("Administrador registrado exitosamente");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ErrorSanitizer.sanitizar(e, "Acceso denegado."));
        }
    }

    /**
     * Solicita el envío de un código OTP de 6 dígitos al correo personal de recuperación.
     */
    @PostMapping("/recuperar-password/solicitar")
    public ResponseEntity<?> solicitarRecuperacion(
            @RequestBody(required = false) java.util.Map<String, String> body,
            jakarta.servlet.http.HttpServletRequest request) {
        if (passwordRecoveryService == null) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(java.util.Map.of("mensaje", "El servicio de recuperación por correo no está disponible."));
        }
        try {
            String identificador = body != null ? body.get("identificador") : null;
            String mensaje = passwordRecoveryService.solicitarCodigoRecuperacion(identificador, resolveClientIp(request));
            return ResponseEntity.ok(java.util.Map.of("mensaje", mensaje));
        } catch (TooManyLoginAttemptsException e) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header(HttpHeaders.RETRY_AFTER, String.valueOf(e.getRetryAfterSeconds()))
                    .body(java.util.Map.of("mensaje", ErrorSanitizer.sanitizar(e, "Espera unos minutos antes de solicitar otro código.")));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(java.util.Map.of("mensaje", ErrorSanitizer.sanitizar(e, "La recuperación por correo aún no está configurada.")));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(java.util.Map.of("mensaje", ErrorSanitizer.sanitizar(e, "No se pudo procesar la solicitud de recuperación.")));
        }
    }

    /**
     * HU-22: Valida el código OTP de 6 dígitos antes de pasar a la pantalla de nueva contraseña.
     * Escucha en: POST /api/auth/recuperar-password/validar-codigo
     */
    @PostMapping("/recuperar-password/validar-codigo")
    public ResponseEntity<?> validarCodigoRecuperacion(@RequestBody java.util.Map<String, String> body) {
        if (passwordRecoveryService == null) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(java.util.Map.of("mensaje", "El servicio de recuperación por correo no está disponible."));
        }
        try {
            String identificador = body != null ? body.get("identificador") : null;
            String codigoOtp = body != null ? body.get("codigoOtp") : null;
            passwordRecoveryService.verificarCodigoOtp(identificador, codigoOtp);
            return ResponseEntity.ok(java.util.Map.of(
                    "mensaje", "Código verificado correctamente. Ahora puedes definir tu nueva contraseña."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(java.util.Map.of("mensaje", ErrorSanitizer.sanitizar(e, "Código de verificación inválido o expirado.")));
        }
    }

    /**
     * HU-22: Verifica si un identificador (username o DNI) existe para recuperar contraseña.
     * Escucha en: POST http://localhost:8080/api/auth/recuperar-password/verificar
     */
    @PostMapping("/recuperar-password/verificar")
    public ResponseEntity<?> verificarIdentificador(@RequestBody java.util.Map<String, String> body) {
        try {
            String identificador = body != null ? body.get("identificador") : null;
            java.util.Map<String, Object> detalle = authService.verificarIdentificadorDetallado(identificador);
            detalle.put("mensaje", "Usuario verificado exitosamente");
            return ResponseEntity.ok(detalle);
        } catch (RuntimeException e) {
            java.util.Map<String, String> err = new java.util.HashMap<>();
            err.put("mensaje", ErrorSanitizer.sanitizar(e, "No se pudo verificar el identificador."));
            return ResponseEntity.badRequest().body(err);
        }
    }

    /**
     * HU-22: Restablece la contraseña del usuario mediante OTP enviado al correo de recuperación.
     * Escucha en: POST http://localhost:8080/api/auth/recuperar-password/cambiar
     */
    @PostMapping("/recuperar-password/cambiar")
    public ResponseEntity<?> restablecerPassword(@RequestBody com.skillup.api.rest.dtos.RecuperarPasswordDTO dto) {
        try {
            if (passwordRecoveryService != null) {
                passwordRecoveryService.restablecerConCorreoOtp(dto);
            } else {
                authService.restablecerContrasenia(dto);
            }
            java.util.Map<String, String> resp = new java.util.HashMap<>();
            resp.put("mensaje", "Contraseña actualizada exitosamente. Ahora puede iniciar sesión con su nueva clave.");
            return ResponseEntity.ok(resp);
        } catch (RuntimeException e) {
            java.util.Map<String, String> err = new java.util.HashMap<>();
            err.put("mensaje", ErrorSanitizer.sanitizar(e, "No se pudo restablecer la contraseña."));
            return ResponseEntity.badRequest().body(err);
        }
    }

    /**
     * Actualiza la contraseña del usuario actualmente autenticado mediante JWT.
     */
    @PostMapping("/cambiar-password")
    public ResponseEntity<?> cambiarPasswordAutenticado(
            @RequestBody com.skillup.api.rest.dtos.RecuperarPasswordDTO dto,
            jakarta.servlet.http.HttpServletRequest request) {
        Object attr = request != null
                ? request.getAttribute(com.skillup.api.rest.config.JwtAuthFilter.ATTR_JWT_CLAIMS)
                : null;
        if (!(attr instanceof com.skillup.api.rest.service.JwtTokenService.JwtClaims claims)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(java.util.Map.of("mensaje", "No autenticado o sesión expirada."));
        }
        try {
            authService.cambiarPasswordAutenticado(claims.username(), dto);
            return ResponseEntity.ok(java.util.Map.of("mensaje", "Contraseña actualizada exitosamente."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(java.util.Map.of("mensaje", ErrorSanitizer.sanitizar(e, "No se pudo actualizar la contraseña.")));
        }
    }

    /**
     * Endpoint REST: resolve client ip.
     * @param request parámetro de entrada (request).
     * @return resultado de tipo {@code String} producido por la operación.
     */
    private String resolveClientIp(jakarta.servlet.http.HttpServletRequest request) {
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
     * Endpoint para generar un código OTP vía SMS (válido por 5 minutos).
     * Escucha en: POST http://localhost:8080/api/auth/sms/generar
     */
    @PostMapping("/sms/generar")
    public ResponseEntity<?> generarCodigoSms(@RequestBody java.util.Map<String, Object> body) {
        try {
            String celular = body != null && body.get("celular") != null ? body.get("celular").toString() : null;
            String tipoOperacion = body != null && body.get("tipoOperacion") != null ? body.get("tipoOperacion").toString() : "REGISTRO";
            String identificador = body != null && body.get("identificador") != null ? body.get("identificador").toString() : null;

            // Si se proporciona un identificador (en recuperación), resolver el celular internamente sin exponerlo
            if ((celular == null || celular.trim().isEmpty()) && identificador != null && !identificador.trim().isEmpty()) {
                java.util.Map<String, Object> resp = authService.generarCodigoSmsPorIdentificador(identificador, tipoOperacion);
                return ResponseEntity.ok(resp);
            }

            java.util.Map<String, Object> resp = authService.generarCodigoSms(celular, tipoOperacion, null);
            return ResponseEntity.ok(resp);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("mensaje", ErrorSanitizer.sanitizar(e, "No se pudo generar el código SMS.")));
        }
    }

    /**
     * Endpoint para validar el código OTP ingresado por el usuario.
     * Escucha en: POST http://localhost:8080/api/auth/sms/validar
     */
    @PostMapping("/sms/validar")
    public ResponseEntity<?> validarCodigoSms(@RequestBody java.util.Map<String, String> body) {
        try {
            String celular = body != null ? body.get("celular") : null;
            String codigoIngresado = body != null ? body.get("codigoIngresado") : null;
            String tipoOperacion = body != null ? body.get("tipoOperacion") : "REGISTRO";

            java.util.Map<String, Object> resp = authService.validarCodigoSms(celular, codigoIngresado, tipoOperacion);
            return ResponseEntity.ok(resp);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("mensaje", ErrorSanitizer.sanitizar(e, "No se pudo validar el código SMS.")));
        }
    }
}
