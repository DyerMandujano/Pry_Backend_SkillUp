package com.skillup.api.rest.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillup.api.rest.config.ErrorSanitizer;
// Importa todas las clases necesarias
import com.skillup.api.rest.model.Docente;
import com.skillup.api.rest.service.DocenteService;

/**
 * Controlador REST que expone los endpoints HTTP del módulo Docente Controller en SkillUp.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@RestController
@RequestMapping("/api/docentes")
public class DocenteController {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(DocenteController.class);
    
    /** Referencia configurada para docente service. */
    @Autowired
    private DocenteService docenteService;
    
    /**
     * Endpoint para LISTAR TODOS los docentes.
     * GET http://localhost:8888/api/docentes
     */
    @GetMapping
    public ResponseEntity<?> listarTodosDocentes() {
        try {
            List<Docente> docentes = docenteService.listarTodosDocentes();
            return ResponseEntity.ok(docentes);
        } catch (Exception e) {
            log.warn("Error al listar docentes: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "Error al listar los docentes."));
        }
    }

    /**
     * Endpoint para OBTENER UN solo docente por ID.
     * GET http://localhost:8888/api/docentes/3
     */
    @GetMapping("/{idDocente}")
    public ResponseEntity<?> obtenerUno(@PathVariable int idDocente) {
        try {
            Docente docente = docenteService.obtenerDocente(idDocente);
            return ResponseEntity.ok(docente); // Devuelve el JSON del docente
        } catch (Exception e) {
            log.warn("Error al obtener docente id={}: {}", idDocente, e.getMessage());
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "No se pudo obtener la información del docente."));
        }
    }
    

}