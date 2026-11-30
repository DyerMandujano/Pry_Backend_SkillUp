package com.skillup.api.rest.controller;

import com.skillup.api.rest.config.ErrorSanitizer;
import com.skillup.api.rest.service.DocenteDashboardService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST que expone los endpoints HTTP del módulo Docente Dashboard Controller en SkillUp.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@RestController
@RequestMapping("/api/docente-dashboard")
public class DocenteDashboardController {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(DocenteDashboardController.class);

    /** Referencia configurada para docente dashboard service. */
    @Autowired
    private DocenteDashboardService docenteDashboardService;

    /**
     * Endpoint REST: Obtiene certificados por curso.
     * @param idDocente parámetro de entrada (id docente).
     * @return resultado de tipo {@code ResponseEntity<?>} producido por la operación.
     */
    @GetMapping("/certificados-por-curso/{idDocente}")
    public ResponseEntity<?> getCertificadosPorCurso(@PathVariable int idDocente) {
        try {
            List<Map<String, Object>> result = docenteDashboardService.getCertificadosPorCurso(idDocente);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.warn("Error en dashboard certificados-por-curso idDocente={}: {}", idDocente, e.getMessage());
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "Error al consultar métricas de certificados."));
        }
    }

    /**
     * Endpoint REST: Obtiene ranking cursos.
     * @param idDocente parámetro de entrada (id docente).
     * @return resultado de tipo {@code ResponseEntity<?>} producido por la operación.
     */
    @GetMapping("/ranking-cursos/{idDocente}")
    public ResponseEntity<?> getRankingCursos(@PathVariable int idDocente) {
        try {
            List<Map<String, Object>> result = docenteDashboardService.getRankingCursos(idDocente);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.warn("Error en dashboard ranking-cursos idDocente={}: {}", idDocente, e.getMessage());
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "Error al consultar el ranking de cursos."));
        }
    }

    /**
     * Endpoint REST: Obtiene tendencia certificados.
     * @param idDocente parámetro de entrada (id docente).
     * @return resultado de tipo {@code ResponseEntity<?>} producido por la operación.
     */
    @GetMapping("/tendencia-certificados/{idDocente}")
    public ResponseEntity<?> getTendenciaCertificados(@PathVariable int idDocente) {
        try {
            List<Map<String, Object>> result = docenteDashboardService.getTendenciaCertificados(idDocente);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.warn("Error en dashboard tendencia-certificados idDocente={}: {}", idDocente, e.getMessage());
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "Error al consultar la tendencia de certificados."));
        }
    }

    /**
     * Endpoint REST: Obtiene tendencia matriculas.
     * @param idDocente parámetro de entrada (id docente).
     * @return resultado de tipo {@code ResponseEntity<?>} producido por la operación.
     */
    @GetMapping("/tendencia-matriculas/{idDocente}")
    public ResponseEntity<?> getTendenciaMatriculas(@PathVariable int idDocente) {
        try {
            List<Map<String, Object>> result = docenteDashboardService.getTendenciaMatriculas(idDocente);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.warn("Error en dashboard tendencia-matriculas idDocente={}: {}", idDocente, e.getMessage());
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "Error al consultar la tendencia de matrículas."));
        }
    }

    /**
     * Endpoint REST: Obtiene estudiantes por curso.
     * @param idDocente parámetro de entrada (id docente).
     * @return resultado de tipo {@code ResponseEntity<?>} producido por la operación.
     */
    @GetMapping("/estudiantes-por-curso/{idDocente}")
    public ResponseEntity<?> getEstudiantesPorCurso(@PathVariable int idDocente) {
        try {
            List<Map<String, Object>> result = docenteDashboardService.getEstudiantesPorCurso(idDocente);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.warn("Error en dashboard estudiantes-por-curso idDocente={}: {}", idDocente, e.getMessage());
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "Error al consultar estudiantes por curso."));
        }
    }
}