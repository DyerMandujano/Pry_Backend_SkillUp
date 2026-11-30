package com.skillup.api.rest.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillup.api.rest.config.ErrorSanitizer;
import com.skillup.api.rest.model.RespuestaEstudiante;
import com.skillup.api.rest.service.RespuestaEstudianteService;

/**
 * Controlador REST que expone los endpoints HTTP del módulo Respuesta Estudiante Controller en SkillUp.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@RestController
@RequestMapping("/api/respuestas")
public class RespuestaEstudianteController {

    /** Referencia configurada para respuesta service. */
    @Autowired
    private RespuestaEstudianteService respuestaService;

    /**
     * Endpoint REST: Lista respuestas.
     * @return resultado de tipo {@code List<RespuestaEstudiante>} producido por la operación.
     */
    @GetMapping
    public List<RespuestaEstudiante> listarRespuestas() {
        return respuestaService.listarRespuestas();
    }

    /**
     * Endpoint REST: Busca por id.
     * @param id parámetro de entrada (id).
     * @return resultado de tipo {@code ResponseEntity<RespuestaEstudiante>} producido por la operación.
     */
    @GetMapping("/{id}")
    public ResponseEntity<RespuestaEstudiante> buscarPorId(@PathVariable int id) {
        try {
            RespuestaEstudiante respuesta = respuestaService.buscarPorId(id);
            return ResponseEntity.ok(respuesta);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Endpoint REST: Crea respuesta.
     * @param respuesta parámetro de entrada (respuesta).
     * @return resultado de tipo {@code ResponseEntity<RespuestaEstudiante>} producido por la operación.
     */
    @PostMapping
    public ResponseEntity<RespuestaEstudiante> crearRespuesta(@RequestBody RespuestaEstudiante respuesta) {
        RespuestaEstudiante nueva = respuestaService.guardarRespuesta(respuesta);
        return ResponseEntity.ok(nueva);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RespuestaEstudiante> actualizarRespuesta(
            @PathVariable int id,
            @RequestBody RespuestaEstudiante nueva) {
        try {
            RespuestaEstudiante actualizada = respuestaService.actualizarRespuesta(id, nueva);
            return ResponseEntity.ok(actualizada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Endpoint REST: Elimina respuesta.
     * @param id parámetro de entrada (id).
     * @return resultado de tipo {@code ResponseEntity<String>} producido por la operación.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarRespuesta(@PathVariable int id) {
        try {
            respuestaService.eliminarRespuesta(id);
            return ResponseEntity.ok("Respuesta eliminada correctamente");
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "No se pudo eliminar la respuesta."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
