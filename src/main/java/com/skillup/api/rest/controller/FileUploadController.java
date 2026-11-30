package com.skillup.api.rest.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.skillup.api.rest.config.JwtAuthFilter;
import com.skillup.api.rest.model.ArchivoAlmacenado;
import com.skillup.api.rest.repository.SolicitudPagoRepository;
import com.skillup.api.rest.service.FileStorageService;
import com.skillup.api.rest.service.JwtTokenService.JwtClaims;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Sirve los archivos subidos en la ruta /uploads/{fileName} directamente desde Azure SQL,
 * con fallback a la carpeta local uploads/ para compatibilidad con archivos legacy en desarrollo.
 * Los comprobantes de pago (pago_*) exigen autenticación y control de acceso por propietario o admin (H08).
 */
@RestController
public class FileUploadController {

    private static final Logger log = LoggerFactory.getLogger(FileUploadController.class);

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired(required = false)
    private SolicitudPagoRepository solicitudPagoRepository;

    @GetMapping("/uploads/{fileName:.+}")
    public ResponseEntity<byte[]> servirArchivo(@PathVariable String fileName, HttpServletRequest request) {
        String safeName = fileStorageService.sanitizarNombreArchivo(fileName);
        boolean esComprobante = esNombreComprobante(safeName);

        if (esComprobante) {
            JwtClaims claims = (request != null && request.getAttribute(JwtAuthFilter.ATTR_JWT_CLAIMS) instanceof JwtClaims c)
                    ? c
                    : null;
            if (claims == null) {
                log.warn("[SECURITY] COMPROBANTE_401 archivo={}", safeName);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            boolean esAdmin = "admin".equals(claims.rol());
            boolean esPropietario = "estudiante".equals(claims.rol())
                    && claims.idRolEspecifico() != null
                    && solicitudPagoRepository != null
                    && solicitudPagoRepository.existsByIdEstudianteAndImagenComprobanteContainingIgnoreCase(
                            claims.idRolEspecifico(), safeName);

            if (!esAdmin && !esPropietario) {
                log.warn("[SECURITY] COMPROBANTE_403 archivo={} usuario={} rol={}",
                        safeName, claims.username(), claims.rol());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        }

        Optional<ArchivoAlmacenado> archivoOpt = fileStorageService.obtenerArchivo(safeName);
        if (archivoOpt.isPresent()) {
            ArchivoAlmacenado archivo = archivoOpt.get();
            MediaType mediaType = parseMediaType(archivo.getContentType());
            return construirRespuestaArchivo(archivo.getDatos(), safeName, mediaType, esComprobante);
        }

        // Fallback seguro a carpeta local uploads/ (solo si existe en entorno local)
        try {
            Path uploadRoot = Paths.get("uploads").toAbsolutePath().normalize();
            Path filePath = uploadRoot.resolve(safeName).normalize();
            if (filePath.startsWith(uploadRoot) && Files.exists(filePath) && Files.isRegularFile(filePath)) {
                byte[] bytes = Files.readAllBytes(filePath);
                String contentType = fileStorageService.resolverContentType(safeName, Files.probeContentType(filePath));
                return construirRespuestaArchivo(bytes, safeName, parseMediaType(contentType), esComprobante);
            }
        } catch (Exception ignored) {
            // Si falla la lectura local, devolvemos 404
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    private ResponseEntity<byte[]> construirRespuestaArchivo(
            byte[] bytes, String safeName, MediaType mediaType, boolean esComprobante) {

        CacheControl cacheControl = esComprobante
                ? CacheControl.noStore().cachePrivate()
                : CacheControl.maxAge(1, TimeUnit.DAYS).cachePublic();

        String dispositionType = esTipoInlineSeguro(mediaType) ? "inline" : "attachment";

        ResponseEntity.BodyBuilder builder = ResponseEntity.ok()
                .contentType(mediaType)
                .cacheControl(cacheControl)
                .header(HttpHeaders.CONTENT_DISPOSITION, dispositionType + "; filename=\"" + safeName + "\"");

        if (esComprobante) {
            builder.header(HttpHeaders.PRAGMA, "no-cache");
        }
        return builder.body(bytes);
    }

    private boolean esNombreComprobante(String safeName) {
        if (safeName == null) {
            return false;
        }
        String lower = safeName.toLowerCase(Locale.ROOT);
        return lower.startsWith("pago_") || lower.matches("^[a-f0-9]{8}_pago_.+");
    }

    private boolean esTipoInlineSeguro(MediaType mediaType) {
        if (mediaType == null) {
            return false;
        }
        String mime = mediaType.getType().toLowerCase(Locale.ROOT)
                + "/" + mediaType.getSubtype().toLowerCase(Locale.ROOT);
        return mime.equals("image/png")
                || mime.equals("image/jpeg")
                || mime.equals("image/gif")
                || mime.equals("image/webp")
                || mime.equals("application/pdf")
                || mime.equals("text/vtt")
                || mime.equals("text/plain");
    }

    private MediaType parseMediaType(String raw) {
        try {
            return MediaType.parseMediaType(raw);
        } catch (Exception e) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }
}
