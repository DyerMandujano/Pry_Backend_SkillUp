package com.skillup.api.rest.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
import com.skillup.api.rest.model.PreguntaEvaluacion;
import com.skillup.api.rest.service.DocenteOwnershipService;
import com.skillup.api.rest.service.PreguntaEvaluacionService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Controlador REST que expone los endpoints HTTP del módulo Pregunta Evaluacion Controller en SkillUp.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@RestController
@RequestMapping("/api/preguntas")
public class PreguntaEvaluacionController {

    /** Referencia configurada para pregunta evaluacion service. */
    @Autowired
    private PreguntaEvaluacionService preguntaEvaluacionService;

    /** Referencia configurada para docente ownership service. */
    @Autowired(required = false)
    private DocenteOwnershipService docenteOwnershipService;

    // 1. Listar todas las preguntas de evaluación
    @GetMapping
    public List<PreguntaEvaluacion> listarPreguntas() {
        return preguntaEvaluacionService.listarPreguntas();
    }

    // 2. Buscar una pregunta por ID
    @GetMapping("/{id}")
    public ResponseEntity<PreguntaEvaluacion> buscarPorId(@PathVariable int id) {
        try {
            PreguntaEvaluacion pregunta = preguntaEvaluacionService.buscarPorId(id);
            return ResponseEntity.ok(pregunta);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // 3. Crear una nueva pregunta
    @PostMapping
    public ResponseEntity<PreguntaEvaluacion> crearPregunta(@RequestBody PreguntaEvaluacion pregunta, HttpServletRequest request) {
        if (DocenteOwnershipService.esDocente(request)) {
            Integer idEval = (pregunta != null && pregunta.getEvaluacion() != null)
                    ? pregunta.getEvaluacion().getIdEvaluacion()
                    : null;
            if (docenteOwnershipService == null || !docenteOwnershipService.tieneAccesoAEvaluacion(request, idEval)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        }
        try {
            PreguntaEvaluacion nuevaPregunta = preguntaEvaluacionService.guardarPreguntaEvaluacion(pregunta);
            return ResponseEntity.ok(nuevaPregunta);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // 4. Actualizar una pregunta existente
    @PutMapping("/{id}")
    public ResponseEntity<PreguntaEvaluacion> actualizarPregunta(
            @PathVariable int id,
            @RequestBody PreguntaEvaluacion datosNuevos,
            HttpServletRequest request) {
        if (DocenteOwnershipService.esDocente(request)) {
            boolean okPreg = docenteOwnershipService != null && docenteOwnershipService.tieneAccesoAPregunta(request, id);
            boolean okEvalDestino = datosNuevos == null || datosNuevos.getEvaluacion() == null
                    || (docenteOwnershipService != null
                        && docenteOwnershipService.tieneAccesoAEvaluacion(request, datosNuevos.getEvaluacion().getIdEvaluacion()));
            if (!okPreg || !okEvalDestino) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        }
        try {
            PreguntaEvaluacion preguntaActualizada = preguntaEvaluacionService.actualizarPreguntaEvaluacion(id, datosNuevos);
            return ResponseEntity.ok(preguntaActualizada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // 5. Eliminar (cambiar estado a 0)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarPregunta(@PathVariable int id, HttpServletRequest request) {
        if (DocenteOwnershipService.esDocente(request)
                && (docenteOwnershipService == null || !docenteOwnershipService.tieneAccesoAPregunta(request, id))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado: no puedes eliminar preguntas de otro docente.");
        }
        try {
            preguntaEvaluacionService.eliminarPregEvaluacion(id);
            return ResponseEntity.ok("Pregunta eliminada correctamente");
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "No se pudo eliminar la pregunta."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
