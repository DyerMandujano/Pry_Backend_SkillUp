package com.skillup.api.rest.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.skillup.api.rest.model.ArchivoAlmacenado;
import com.skillup.api.rest.service.FileStorageService;

/**
 * Sirve los archivos subidos en la ruta /uploads/{fileName} directamente desde Azure SQL,
 * con fallback a la carpeta local uploads/ para compatibilidad con archivos legacy en desarrollo.
 */
@RestController
public class FileUploadController {

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping("/uploads/{fileName:.+}")
    public ResponseEntity<byte[]> servirArchivo(@PathVariable String fileName) {
        String safeName = fileStorageService.sanitizarNombreArchivo(fileName);

        Optional<ArchivoAlmacenado> archivoOpt = fileStorageService.obtenerArchivo(safeName);
        if (archivoOpt.isPresent()) {
            ArchivoAlmacenado archivo = archivoOpt.get();
            MediaType mediaType = parseMediaType(archivo.getContentType());

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .cacheControl(CacheControl.maxAge(1, TimeUnit.DAYS).cachePublic())
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + safeName + "\"")
                    .body(archivo.getDatos());
        }

        // Fallback seguro a carpeta local uploads/ (solo si existe en entorno local)
        try {
            Path uploadRoot = Paths.get("uploads").toAbsolutePath().normalize();
            Path filePath = uploadRoot.resolve(safeName).normalize();
            if (filePath.startsWith(uploadRoot) && Files.exists(filePath) && Files.isRegularFile(filePath)) {
                byte[] bytes = Files.readAllBytes(filePath);
                String contentType = fileStorageService.resolverContentType(safeName, Files.probeContentType(filePath));
                return ResponseEntity.ok()
                        .contentType(parseMediaType(contentType))
                        .cacheControl(CacheControl.maxAge(1, TimeUnit.DAYS).cachePublic())
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + safeName + "\"")
                        .body(bytes);
            }
        } catch (Exception ignored) {
            // Si falla la lectura local, devolvemos 404
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    private MediaType parseMediaType(String raw) {
        try {
            return MediaType.parseMediaType(raw);
        } catch (Exception e) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }
}
