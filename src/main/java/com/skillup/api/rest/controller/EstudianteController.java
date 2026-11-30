package com.skillup.api.rest.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping; // ¡Asegúrate de importar GET!
import org.springframework.web.bind.annotation.PathVariable; // ¡Importante!
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillup.api.rest.config.ErrorSanitizer;
// ... (tus importaciones @Autowired, ResponseEntity, etc.)
import com.skillup.api.rest.model.Estudiante;
import com.skillup.api.rest.service.EstudianteService;
//ACA ESTA PARA ENCONTRAR A UN ESTUDIANTE
@RestController
@RequestMapping("/api/estudiantes")
public class EstudianteController {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(EstudianteController.class);

    /** Referencia configurada para estudiante service. */
    @Autowired
    private EstudianteService estudianteService;


    /**
     * Endpoint REST: Lista todos.
     * @return resultado de tipo {@code ResponseEntity<?>} producido por la operación.
     */
    @GetMapping
    public ResponseEntity<?> listarTodos() {
       try {
            
            List<Estudiante> estudiantes = estudianteService.listarEstudiantes();
            
            
            return ResponseEntity.ok(estudiantes);
            
        } catch (Exception e) {
            log.warn("Error al listar estudiantes: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "Error al listar los estudiantes."));
        }
    }

    // --- ¡¡NUEVO ENDPOINT!! ---
    // GET http://localhost:8888/api/estudiantes/15
    @GetMapping("/{idEstudiante}")
    public ResponseEntity<?> obtenerUno(@PathVariable int idEstudiante) {
        try {
            Estudiante estudiante = estudianteService.obtenerEstudiante(idEstudiante);
            return ResponseEntity.ok(estudiante); 
        } catch (Exception e) {
            log.warn("Error al obtener estudiante id={}: {}", idEstudiante, e.getMessage());
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "No se pudo obtener el estudiante."));
        }
    }
    
    
}