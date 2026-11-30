package com.skillup.api.rest.service;

import java.io.IOException;
import java.util.Date;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.skillup.api.rest.model.ArchivoAlmacenado;
import com.skillup.api.rest.repository.ArchivoAlmacenadoRepository;

import jakarta.annotation.PostConstruct;

/**
 * Servicio centralizado de almacenamiento persistente de archivos (imágenes, PDF, Word, Excel,
 * subtítulos y comprobantes de pago) en Azure SQL (VARBINARY(MAX)).
 * Garantiza persistencia en entornos efímeros como Render.
 */
@Service
public class FileStorageService {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "png", "jpg", "jpeg", "gif", "webp",
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
            "vtt", "srt", "txt"
    );

    /** Referencia configurada para archivo repository. */
    @Autowired
    private ArchivoAlmacenadoRepository archivoRepository;

    /** Referencia configurada para jdbc template. */
    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    /** Referencia configurada para tabla verificada. */
    private volatile boolean tablaVerificada = false;

    /**
     * Asegurar tabla existe.
     */
    @PostConstruct
    public synchronized void asegurarTablaExiste() {
        if (tablaVerificada || jdbcTemplate == null) {
            return;
        }
        try {
            jdbcTemplate.execute(
                "IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'archivo_almacenado' AND schema_id = SCHEMA_ID('dbo')) " +
                "BEGIN " +
                "  CREATE TABLE dbo.archivo_almacenado (" +
                "    id_archivo BIGINT IDENTITY(1,1) PRIMARY KEY, " +
                "    nombre_archivo NVARCHAR(300) NOT NULL UNIQUE, " +
                "    content_type NVARCHAR(150) NOT NULL, " +
                "    tamano BIGINT NOT NULL, " +
                "    datos VARBINARY(MAX) NOT NULL, " +
                "    fecha_creacion DATETIME2 NOT NULL DEFAULT GETDATE()" +
                "  ); " +
                "END"
            );
            tablaVerificada = true;
            log.info("Tabla dbo.archivo_almacenado verificada/lista para almacenamiento persistente.");
        } catch (Exception e) {
            log.warn("No se pudo verificar/crear automáticamente la tabla archivo_almacenado: {}", e.getMessage());
        }
    }

    /**
     * Guarda un archivo nuevo en Azure SQL validando extensión permitida y evitando sobrescrituras.
     */
    @Transactional
    public String guardarArchivo(MultipartFile archivo, String nombreDeseado) throws IOException {
        if (archivo == null || archivo.isEmpty()) {
            /**
             * Illegal argument exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new IllegalArgumentException("El archivo está vacío.");
        }
        if (!tablaVerificada) {
            asegurarTablaExiste();
        }

        String baseName = (nombreDeseado != null && !nombreDeseado.trim().isEmpty())
                ? nombreDeseado
                : archivo.getOriginalFilename();

        String safeName = sanitizarNombreArchivo(baseName);
        validarExtensionPermitida(safeName);

        while (archivoRepository.findByNombreArchivo(safeName).isPresent()) {
            String prefix = UUID.randomUUID().toString().substring(0, 8);
            if (safeName.toLowerCase(Locale.ROOT).startsWith("pago_")) {
                safeName = sanitizarNombreArchivo("pago_" + prefix + "_" + safeName.substring(5));
            } else {
                safeName = sanitizarNombreArchivo(prefix + "_" + safeName);
            }
        }

        byte[] bytes = archivo.getBytes();
        String contentType = resolverContentType(safeName, archivo.getContentType());

        ArchivoAlmacenado entidad = new ArchivoAlmacenado();
        entidad.setNombreArchivo(safeName);
        entidad.setContentType(contentType);
        entidad.setTamano((long) bytes.length);
        entidad.setDatos(bytes);
        entidad.setFechaCreacion(new Date());

        archivoRepository.save(entidad);
        return safeName;
    }

    /**
     * Valida extension permitida.
     * @param fileName parámetro de entrada (file name).
     */
    private void validarExtensionPermitida(String fileName) {
        int dotIdx = fileName != null ? fileName.lastIndexOf('.') : -1;
        if (dotIdx <= 0 || dotIdx == fileName.length() - 1) {
            /**
             * Illegal argument exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new IllegalArgumentException("Tipo de archivo no permitido: falta extensión válida.");
        }
        String ext = fileName.substring(dotIdx + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            /**
             * Illegal argument exception.
             * @param ext parámetro de entrada (ext).
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new IllegalArgumentException("Tipo de archivo no permitido: ." + ext);
        }
    }

    /**
     * Obtiene archivo.
     * @param nombreArchivo parámetro de entrada (nombre archivo).
     * @return resultado de tipo {@code Optional<ArchivoAlmacenado>} producido por la operación.
     */
    @Transactional
    public Optional<ArchivoAlmacenado> obtenerArchivo(String nombreArchivo) {
        if (nombreArchivo == null || nombreArchivo.trim().isEmpty()) {
            return Optional.empty();
        }
        if (!tablaVerificada) {
            asegurarTablaExiste();
        }
        String safeName = sanitizarNombreArchivo(nombreArchivo);
        return archivoRepository.findByNombreArchivo(safeName);
    }

    /**
     * Sanitiza nombre archivo.
     * @param rawName parámetro de entrada (raw name).
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String sanitizarNombreArchivo(String rawName) {
        if (rawName == null || rawName.trim().isEmpty()) {
            return "archivo_" + System.currentTimeMillis();
        }
        // Quitar cualquier ruta (Windows o Unix) para evitar Path Traversal
        String soloNombre = rawName.replace("\\", "/");
        int lastSlash = soloNombre.lastIndexOf('/');
        if (lastSlash >= 0) {
            soloNombre = soloNombre.substring(lastSlash + 1);
        }
        soloNombre = soloNombre.trim().replaceAll("\\s+", "_").replace("..", "");
        if (soloNombre.isEmpty()) {
            return "archivo_" + System.currentTimeMillis();
        }
        if (soloNombre.length() > 280) {
            soloNombre = soloNombre.substring(soloNombre.length() - 280);
        }
        return soloNombre;
    }

    /**
     * Resolver content type.
     * @param fileName parámetro de entrada (file name).
     * @param rawContentType parámetro de entrada (raw content type).
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String resolverContentType(String fileName, String rawContentType) {
        String lower = fileName != null ? fileName.toLowerCase(Locale.ROOT) : "";

        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        if (lower.endsWith(".pdf")) return "application/pdf";
        if (lower.endsWith(".docx")) return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        if (lower.endsWith(".doc")) return "application/msword";
        if (lower.endsWith(".xlsx")) return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        if (lower.endsWith(".xls")) return "application/vnd.ms-excel";
        if (lower.endsWith(".pptx")) return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
        if (lower.endsWith(".vtt")) return "text/vtt; charset=UTF-8";
        if (lower.endsWith(".srt") || lower.endsWith(".txt")) return "text/plain; charset=UTF-8";

        if (rawContentType != null && !rawContentType.trim().isEmpty()) {
            return rawContentType;
        }
        return "application/octet-stream";
    }
}
