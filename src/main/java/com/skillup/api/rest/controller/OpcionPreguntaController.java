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
import com.skillup.api.rest.model.OpcionPregunta;
import com.skillup.api.rest.service.DocenteOwnershipService;
import com.skillup.api.rest.service.OpcionPreguntaService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Controlador REST que expone los endpoints HTTP del módulo Opcion Pregunta Controller en SkillUp.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@RestController
@RequestMapping("/api/opcionpreguntas")
public class OpcionPreguntaController {

    /** Referencia configurada para opcion pregunta service. */
    @Autowired
    private OpcionPreguntaService opcionPreguntaService;

    /** Referencia configurada para docente ownership service. */
    @Autowired(required = false)
    private DocenteOwnershipService docenteOwnershipService;

    // 1. Listar todas las opciones de pregunta
    @GetMapping
    public List<OpcionPregunta> listarOpcionPreguntas() {
        return opcionPreguntaService.listarOpcionPreguntas();
    }

    // 2. Buscar por ID
    @GetMapping("/{id}")
    public ResponseEntity<OpcionPregunta> buscarPorId(@PathVariable int id) {
        try {
            OpcionPregunta opcion = opcionPreguntaService.buscarPorId(id);
            return ResponseEntity.ok(opcion);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // 3. Crear nueva opción de pregunta
    @PostMapping
    public ResponseEntity<OpcionPregunta> crearOpcionPregunta(@RequestBody OpcionPregunta opcionPregunta, HttpServletRequest request) {
        if (DocenteOwnershipService.esDocente(request)) {
            Integer idPreg = (opcionPregunta != null && opcionPregunta.getPregEvaluacion() != null)
                    ? opcionPregunta.getPregEvaluacion().getIdPregunta()
                    : null;
            if (docenteOwnershipService == null || !docenteOwnershipService.tieneAccesoAPregunta(request, idPreg)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        }
        OpcionPregunta nuevaOpcion = opcionPreguntaService.guardarOpcionPregunta(opcionPregunta);
        return ResponseEntity.ok(nuevaOpcion);
    }

    // 4. Actualizar opción de pregunta
    @PutMapping("/{id}")
    public ResponseEntity<OpcionPregunta> actualizarOpcionPregunta(
            @PathVariable int id,
            @RequestBody OpcionPregunta datosNuevos,
            HttpServletRequest request) {
        if (DocenteOwnershipService.esDocente(request)) {
            boolean okOpc = docenteOwnershipService != null && docenteOwnershipService.tieneAccesoAOpcion(request, id);
            boolean okPregDestino = datosNuevos == null || datosNuevos.getPregEvaluacion() == null
                    || (docenteOwnershipService != null
                        && docenteOwnershipService.tieneAccesoAPregunta(request, datosNuevos.getPregEvaluacion().getIdPregunta()));
            if (!okOpc || !okPregDestino) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        }
        try {
            OpcionPregunta opcionActualizada = opcionPreguntaService.actualizarOpcionPregunta(id, datosNuevos);
            return ResponseEntity.ok(opcionActualizada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // 5. Eliminar opción de pregunta (cambio de estado)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarOpcionPregunta(@PathVariable int id, HttpServletRequest request) {
        if (DocenteOwnershipService.esDocente(request)
                && (docenteOwnershipService == null || !docenteOwnershipService.tieneAccesoAOpcion(request, id))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado: no puedes eliminar opciones de otro docente.");
        }
        try {
            opcionPreguntaService.eliminarOpcPregunta(id);
            return ResponseEntity.ok("Opción eliminada correctamente");
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "No se pudo eliminar la opción."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
