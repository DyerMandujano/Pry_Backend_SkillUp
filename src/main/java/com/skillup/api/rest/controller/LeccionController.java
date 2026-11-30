package com.skillup.api.rest.controller;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillup.api.rest.config.ErrorSanitizer;
import com.skillup.api.rest.model.Leccion;
import com.skillup.api.rest.service.DocenteOwnershipService;
import com.skillup.api.rest.service.FileStorageService;
import com.skillup.api.rest.service.LeccionService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Controlador REST que expone los endpoints HTTP del módulo Leccion Controller en SkillUp.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@RestController
@RequestMapping("/api/lecciones")
public class LeccionController {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(LeccionController.class);
    /** Referencia configurada para object mapper. */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final Pattern PAT_YOUTUBE_VIDEO_ID =
            Pattern.compile("(?:youtu\\.be/|watch\\?v=|embed/)([A-Za-z0-9_-]{11})(?:[&#?/]|$)");

    /** Referencia configurada para leccion service. */
    @Autowired
    private LeccionService leccionService;

    /** Referencia configurada para file storage service. */
    @Autowired
    private FileStorageService fileStorageService;

    /** Referencia configurada para docente ownership service. */
    @Autowired(required = false)
    private DocenteOwnershipService docenteOwnershipService;

    /**
     * Endpoint REST: Lista por seccion.
     * @param idSeccion parámetro de entrada (id seccion).
     * @return resultado de tipo {@code ResponseEntity<List<Leccion>>} producido por la operación.
     */
    @GetMapping("/seccion/{idSeccion}")
    public ResponseEntity<List<Leccion>> listarPorSeccion(@PathVariable int idSeccion) {
        List<Leccion> lecciones = leccionService.listarLeccionesPorSeccion(idSeccion);
        return new ResponseEntity<>(lecciones, HttpStatus.OK);
    }

    /**
     * Endpoint REST: Obtiene por id.
     * @param id parámetro de entrada (id).
     * @return resultado de tipo {@code ResponseEntity<Leccion>} producido por la operación.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Leccion> obtenerPorId(@PathVariable int id) {
        Leccion leccion = leccionService.obtenerLeccionPorId(id);
        if (leccion != null) {
            return new ResponseEntity<>(leccion, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // 🔹 MODIFICADO: Ahora recibe FormData (Leccion en JSON + Archivos físicos)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> insertar(
            @RequestPart("leccion") Leccion nuevaLeccion,
            @RequestPart(value = "archivos", required = false) List<MultipartFile> archivos,
            @RequestPart(value = "subtitulos", required = false) MultipartFile subtitulos,
            HttpServletRequest request) {
        if (DocenteOwnershipService.esDocente(request)
                && (docenteOwnershipService == null
                    || !docenteOwnershipService.tieneAccesoASeccion(request, nuevaLeccion != null ? nuevaLeccion.getIdSeccion() : null))) {
            return new ResponseEntity<>("Acceso denegado: no puedes crear lecciones en un curso de otro docente.", HttpStatus.FORBIDDEN);
        }
        try {
            guardarArchivosFisicos(nuevaLeccion, archivos);
            procesarArchivoSubtitulos(nuevaLeccion, subtitulos);
            if ((nuevaLeccion.getTranscripcionTexto() == null || nuevaLeccion.getTranscripcionTexto().trim().isEmpty()) && nuevaLeccion.getUrlVideo() != null) {
                String ytTranscript = obtenerTranscripcionRealYouTube(nuevaLeccion.getUrlVideo());
                if (ytTranscript != null) {
                    nuevaLeccion.setTranscripcionTexto(ytTranscript);
                }
            }
            leccionService.insertarLeccion(nuevaLeccion);
            return new ResponseEntity<>("Lección creada correctamente.", HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(ErrorSanitizer.sanitizar(e, "Archivo o datos inválidos."), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("Error al crear la lección: {}", e.getMessage());
            return new ResponseEntity<>(ErrorSanitizer.sanitizar(e, "Error interno al crear la lección."), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 🔹 MODIFICADO: Ahora recibe FormData
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> actualizar(
            @PathVariable int id,
            @RequestPart("leccion") Leccion leccionActualizada,
            @RequestPart(value = "archivos", required = false) List<MultipartFile> archivos,
            @RequestPart(value = "subtitulos", required = false) MultipartFile subtitulos,
            HttpServletRequest request) {
        if (DocenteOwnershipService.esDocente(request)) {
            boolean okLeccion = docenteOwnershipService != null && docenteOwnershipService.tieneAccesoALeccion(request, id);
            boolean okSeccionDestino = leccionActualizada == null || leccionActualizada.getIdSeccion() <= 0
                    || (docenteOwnershipService != null && docenteOwnershipService.tieneAccesoASeccion(request, leccionActualizada.getIdSeccion()));
            if (!okLeccion || !okSeccionDestino) {
                return new ResponseEntity<>("Acceso denegado: no puedes modificar lecciones de otro docente.", HttpStatus.FORBIDDEN);
            }
        }
        try {
            leccionActualizada.setIdLeccion(id);
            guardarArchivosFisicos(leccionActualizada, archivos);
            procesarArchivoSubtitulos(leccionActualizada, subtitulos);
            if ((leccionActualizada.getTranscripcionTexto() == null || leccionActualizada.getTranscripcionTexto().trim().isEmpty()) && leccionActualizada.getUrlVideo() != null) {
                String ytTranscript = obtenerTranscripcionRealYouTube(leccionActualizada.getUrlVideo());
                if (ytTranscript != null) {
                    leccionActualizada.setTranscripcionTexto(ytTranscript);
                }
            }
            leccionService.actualizarLeccion(leccionActualizada);
            return new ResponseEntity<>("Lección actualizada correctamente.", HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(ErrorSanitizer.sanitizar(e, "Archivo o datos inválidos."), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("Error al actualizar la lección id={}: {}", id, e.getMessage());
            return new ResponseEntity<>(ErrorSanitizer.sanitizar(e, "Error interno al actualizar la lección."), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Endpoint REST: Elimina.
     * @param id parámetro de entrada (id).
     * @param request parámetro de entrada (request).
     * @return resultado de tipo {@code ResponseEntity<String>} producido por la operación.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminar(@PathVariable int id, HttpServletRequest request) {
        if (DocenteOwnershipService.esDocente(request)
                && (docenteOwnershipService == null || !docenteOwnershipService.tieneAccesoALeccion(request, id))) {
            return new ResponseEntity<>("Acceso denegado: no puedes eliminar lecciones de otro docente.", HttpStatus.FORBIDDEN);
        }
        try {
            leccionService.eliminarLeccion(id);
            return new ResponseEntity<>("Lección eliminada correctamente.", HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error al eliminar la lección id={}: {}", id, e.getMessage());
            return new ResponseEntity<>(ErrorSanitizer.sanitizar(e, "Error interno al eliminar la lección."), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 🛠️ FUNCIÓN UTILITARIA: Persiste los archivos en Azure SQL y asigna la URL (Refactorizado: máx. anidamiento <= 2)
    private void guardarArchivosFisicos(Leccion leccion, List<MultipartFile> archivos) {
        // Cláusula de guarda para evitar anidamiento innecesario (Nivel 1)
        if (archivos == null || archivos.isEmpty() || leccion.getMateriales() == null) {
            return;
        }

        int archivoIndex = 0;

        for (com.skillup.api.rest.model.Material mat : leccion.getMateriales()) {
            if (archivoIndex >= archivos.size()) {
                break;
            }

            // Solo procesamos si no tiene URL o se marcó vacía para subir nuevo archivo
            if (mat.getUrlMaterial() != null && !mat.getUrlMaterial().trim().isEmpty()) {
                continue;
            }

            MultipartFile file = archivos.get(archivoIndex);
            guardarArchivoPersistente(mat, file);
            archivoIndex++;
        }
    }

    /**
     * Endpoint REST: Guarda archivo persistente.
     * @param mat parámetro de entrada (mat).
     * @param file parámetro de entrada (file).
     */
    private void guardarArchivoPersistente(com.skillup.api.rest.model.Material mat, MultipartFile file) {
        try {
            // Generamos un nombre único para evitar sobreescribir archivos con el mismo nombre
            String nombreUnico = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            String safeName = fileStorageService.guardarArchivo(file, nombreUnico);

            // Guardamos la ruta relativa en el objeto que irá a SQL Server
            mat.setUrlMaterial("uploads/" + safeName);
            if (mat.getNombreArchivo() == null || mat.getNombreArchivo().trim().isEmpty()) {
                mat.setNombreArchivo(file.getOriginalFilename());
            }
        } catch (IOException e) {
            log.error("Error al almacenar material adjunto {}: {}", file.getOriginalFilename(), e.getMessage());
            /**
             * Endpoint REST: runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Error al almacenar el archivo adjunto de la lección.");
        }
    }

    @PutMapping(value = "/{id}/transcripcion")
    public ResponseEntity<String> actualizarTranscripcion(
            @PathVariable int id,
            @org.springframework.web.bind.annotation.RequestBody Map<String, String> payload,
            HttpServletRequest request) {
        if (DocenteOwnershipService.esDocente(request)
                && (docenteOwnershipService == null || !docenteOwnershipService.tieneAccesoALeccion(request, id))) {
            return new ResponseEntity<>("Acceso denegado: no puedes modificar la transcripción de una lección de otro docente.", HttpStatus.FORBIDDEN);
        }
        try {
            Leccion leccion = leccionService.obtenerLeccionPorId(id);
            if (leccion == null) {
                return new ResponseEntity<>("Lección no encontrada.", HttpStatus.NOT_FOUND);
            }
            String texto = payload.get("transcripcionTexto");
            leccion.setTranscripcionTexto(texto);
            leccionService.actualizarLeccion(leccion);
            return new ResponseEntity<>("Transcripción actualizada correctamente.", HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error al actualizar transcripción de lección id={}: {}", id, e.getMessage());
            return new ResponseEntity<>(ErrorSanitizer.sanitizar(e, "Error interno al actualizar la transcripción."), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Endpoint REST: Procesa archivo subtitulos.
     * @param leccion parámetro de entrada (leccion).
     * @param subtitulos parámetro de entrada (subtitulos).
     */
    private void procesarArchivoSubtitulos(Leccion leccion, MultipartFile subtitulos) {
        if (subtitulos == null || subtitulos.isEmpty()) {
            return;
        }
        try {
            String nombreUnico = System.currentTimeMillis() + "_" + subtitulos.getOriginalFilename();
            String safeName = fileStorageService.guardarArchivo(subtitulos, nombreUnico);
            leccion.setUrlSubtitulos("uploads/" + safeName);

            // Si no tiene transcripción en texto, intentamos extraer del archivo VTT/SRT/TXT
            if (leccion.getTranscripcionTexto() == null || leccion.getTranscripcionTexto().trim().isEmpty()) {
                String contenido = new String(subtitulos.getBytes(), java.nio.charset.StandardCharsets.UTF_8);
                leccion.setTranscripcionTexto(contenido);
            }
        } catch (IOException e) {
            log.error("Error al almacenar archivo de subtítulos {}: {}", subtitulos.getOriginalFilename(), e.getMessage());
            /**
             * Endpoint REST: runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Error al almacenar el archivo de subtítulos de la lección.");
        }
    }

    @GetMapping("/transcripcion-youtube")
    public ResponseEntity<String> obtenerTranscripcionPorUrl(@org.springframework.web.bind.annotation.RequestParam("url") String urlVideo) {
        String transcripcion = obtenerTranscripcionRealYouTube(urlVideo);
        if (transcripcion != null && !transcripcion.trim().isEmpty()) {
            return new ResponseEntity<>(transcripcion, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("No se pudieron extraer subtítulos para este video.", HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Endpoint REST: Obtiene transcripcion real you tube.
     * @param urlVideo parámetro de entrada (url video).
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String obtenerTranscripcionRealYouTube(String urlVideo) {
        try {
            String videoId = extraerVideoId(urlVideo);
            if (videoId == null) {
                return null;
            }

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .followRedirects(HttpClient.Redirect.NEVER)
                    .build();

            String payload = OBJECT_MAPPER.writeValueAsString(Map.of(
                    "context", Map.of("client", Map.of(
                            "clientName", "ANDROID",
                            "clientVersion", "20.10.38"
                    )),
                    "videoId", videoId
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://www.youtube.com/youtubei/v1/player?prettyPrint=false"))
                    .timeout(Duration.ofSeconds(8))
                    .header("Content-Type", "application/json")
                    .header("User-Agent", "com.google.android.youtube/20.10.38 (Linux; U; Android 14)")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return null;
            }

            String body = response.body();
            int idx = body.indexOf("\"baseUrl\":\"");
            if (idx == -1) {
                return null;
            }
            int endIdx = body.indexOf("\"", idx + 11);
            if (endIdx == -1) {
                return null;
            }
            String baseUrl = body.substring(idx + 11, endIdx).replace("\\u0026", "&");
            if (!esUrlYouTubePermitida(baseUrl)) {
                log.warn("[SECURITY] SSRF_BLOCKED_YOUTUBE_URL url rechazada en transcripción");
                return null;
            }

            HttpRequest xmlReq = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl))
                    .timeout(Duration.ofSeconds(8))
                    .header("User-Agent", "Mozilla/5.0")
                    .GET()
                    .build();

            HttpResponse<String> xmlRes = client.send(xmlReq, HttpResponse.BodyHandlers.ofString());
            if (xmlRes.statusCode() != 200) {
                return null;
            }
            String xml = xmlRes.body();

            Pattern p = Pattern.compile("<text start=\"([^\"]*)\" dur=\"([^\"]*)\">([^<]*)</text>");
            Matcher m = p.matcher(xml);

            StringBuilder sb = new StringBuilder();
            while (m.find()) {
                double startSec = Double.parseDouble(m.group(1));
                String rawText = m.group(3).replace("&amp;", "&").replace("&#39;", "'").replace("&quot;", "\"").trim();
                if (rawText.isEmpty() || rawText.equals("[Música]")) continue;
                int totalSec = (int) Math.floor(startSec);
                int mins = totalSec / 60;
                int secs = totalSec % 60;
                sb.append(String.format("[%02d:%02d] %s\n", mins, secs, rawText));
            }
            return sb.length() > 0 ? sb.toString() : null;
        } catch (Exception e) {
            log.warn("No se pudo obtener transcripción automática de YouTube: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Endpoint REST: Verifica si es url you tube permitida.
     * @param rawUrl parámetro de entrada (raw url).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    boolean esUrlYouTubePermitida(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return false;
        }
        try {
            URI uri = URI.create(rawUrl.trim());
            if (!"https".equalsIgnoreCase(uri.getScheme())) {
                return false;
            }
            if (uri.getUserInfo() != null) {
                return false;
            }
            int port = uri.getPort();
            if (port != -1 && port != 443) {
                return false;
            }
            String host = uri.getHost();
            if (host == null) {
                return false;
            }
            String lowerHost = host.toLowerCase(Locale.ROOT);
            return lowerHost.equals("youtube.com")
                    || lowerHost.endsWith(".youtube.com")
                    || lowerHost.endsWith(".googlevideo.com");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Endpoint REST: extraer video id.
     * @param url parámetro de entrada (url).
     * @return resultado de tipo {@code String} producido por la operación.
     */
    String extraerVideoId(String url) {
        if (url == null) return null;
        Matcher m = PAT_YOUTUBE_VIDEO_ID.matcher(url);
        return m.find() ? m.group(1) : null;
    }

}
