package com.skillup.api.rest.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillup.api.rest.config.ErrorSanitizer;
import com.skillup.api.rest.dtos.RegistrarReseniaRequestDTO;
import com.skillup.api.rest.dtos.ReseniaCursoDTO;
import com.skillup.api.rest.service.ReseniaCursoService;

import jakarta.validation.Valid;

/**
 * Controlador REST que expone los endpoints HTTP del módulo Resenia Curso Controller en SkillUp.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@RestController
@RequestMapping("/api/cursos")
public class ReseniaCursoController {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(ReseniaCursoController.class);

    /** Referencia configurada para resenia curso service. */
    @Autowired
    private ReseniaCursoService reseniaCursoService;

    /**
     * HU20: Listar reseñas públicas de un curso
     */
    @GetMapping("/{idCurso}/resenias")
    public ResponseEntity<?> listarResenias(@PathVariable("idCurso") Integer idCurso) {
        try {
            List<ReseniaCursoDTO> lista = reseniaCursoService.listarReseniasPorCurso(idCurso);
            return ResponseEntity.ok(lista);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "No se pudieron obtener las reseñas."));
        } catch (Exception e) {
            log.error("Error al obtener reseñas idCurso={}: {}", idCurso, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno al obtener las reseñas.");
        }
    }

    /**
     * HU20 - RF-28: Publicar nueva reseña de un estudiante matriculado
     */
    @PostMapping("/{idCurso}/resenias")
    public ResponseEntity<?> registrarResenia(
            @PathVariable("idCurso") Integer idCurso,
            @Valid @RequestBody RegistrarReseniaRequestDTO request,
            jakarta.servlet.http.HttpServletRequest httpRequest) {
        if (com.skillup.api.rest.config.JwtAuthFilter.isEstudianteSinAcceso(
                httpRequest, request != null ? request.getIdEstudiante() : null)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado: no puedes publicar reseñas a nombre de otro estudiante.");
        }
        try {
            ReseniaCursoDTO nueva = reseniaCursoService.registrarResenia(idCurso, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "No se pudo publicar la reseña."));
        } catch (Exception e) {
            log.error("Error al publicar reseña idCurso={}: {}", idCurso, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno al publicar la reseña.");
        }
    }
}
