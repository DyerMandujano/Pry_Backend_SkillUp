package com.skillup.api.rest.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillup.api.rest.config.ErrorSanitizer;
import com.skillup.api.rest.dtos.EvaluacionCursoDTO;
import com.skillup.api.rest.service.EvaluacionCursoService;

/**
 * Controlador REST que expone los endpoints HTTP del módulo Evaluacion Curso Controller en SkillUp.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@RestController
@RequestMapping("/api/evaluacion")
public class EvaluacionCursoController {

	private static final Logger log = LoggerFactory.getLogger(EvaluacionCursoController.class);

	 @Autowired
	    private EvaluacionCursoService evaluacionCursoService;

	    /**
	     * Endpoint REST: Lista evaluacion.
	     * @param idSeccion parámetro de entrada (id seccion).
	     * @return resultado de tipo {@code List<EvaluacionCursoDTO>} producido por la operación.
	     */
	    @GetMapping("/seccion/{idSeccion}")
	    public List<EvaluacionCursoDTO> listarEvaluacion(@PathVariable int idSeccion) {
	        return evaluacionCursoService.listarEvaluacion(idSeccion);
	    }

	    @GetMapping("/seccion/{idSeccion}/estado")
	    public org.springframework.http.ResponseEntity<?> obtenerEstadoEvaluacion(
	            @PathVariable int idSeccion,
	            @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "0") int idEstudiante) {
	        try {
	            com.skillup.api.rest.dtos.EvaluacionEstadoDTO estado = evaluacionCursoService.obtenerEstadoEvaluacion(idSeccion, idEstudiante);
	            return org.springframework.http.ResponseEntity.ok(estado);
	        } catch (Exception e) {
	            log.warn("Error al consultar estado de evaluación seccion={} estudiante={}: {}", idSeccion, idEstudiante, e.getMessage());
	            return org.springframework.http.ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "Error al consultar el estado de la evaluación."));
	        }
	    }

	    @org.springframework.web.bind.annotation.PostMapping("/seccion/{idSeccion}/enviar")
	    public org.springframework.http.ResponseEntity<?> enviarEvaluacion(
	            @PathVariable int idSeccion,
	            @org.springframework.web.bind.annotation.RequestBody com.skillup.api.rest.dtos.EvaluacionSubmitDTO submitDTO,
	            jakarta.servlet.http.HttpServletRequest request) {
	        try {
	            Integer idEstudiante = submitDTO != null ? submitDTO.getIdEstudiante() : null;
	            if (com.skillup.api.rest.config.JwtAuthFilter.isEstudianteSinAcceso(request, idEstudiante)) {
	                return org.springframework.http.ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN)
	                        .body("Acceso denegado: no puedes enviar evaluaciones de otro estudiante.");
	            }
	            com.skillup.api.rest.dtos.EvaluacionResultadoDTO resultado = evaluacionCursoService.evaluarYGuardarRespuestas(idSeccion, submitDTO);
	            return org.springframework.http.ResponseEntity.ok(resultado);
	        } catch (Exception e) {
	            log.warn("Error al enviar evaluación seccion={}: {}", idSeccion, e.getMessage());
	            return org.springframework.http.ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "No se pudo procesar la evaluación."));
	        }
	    }
}
