package com.skillup.api.rest.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillup.api.rest.config.ErrorSanitizer;
import com.skillup.api.rest.model.Persona;
import com.skillup.api.rest.service.UsuarioService;

/**
 * Controlador REST que expone los endpoints HTTP del módulo Usuario Controller en SkillUp.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@RestController
@RequestMapping("/api/usuarios") // URL base: http://localhost:8080/api/usuarios
public class UsuarioController {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(UsuarioController.class);

    /** Referencia configurada para usuario service. */
    @Autowired
    private UsuarioService usuarioService;

    // --- Endpoint para obtener el perfil de un usuario ---
    // GET http://localhost:8080/api/usuarios/perfil/5 
    @GetMapping("/perfil/{idPersona}")
    public ResponseEntity<?> obtenerPerfil(@PathVariable int idPersona) {
        try {
            Persona persona = usuarioService.obtenerPerfil(idPersona);
            return ResponseEntity.ok(persona);
        } catch (Exception e) {
            log.warn("Error al obtener perfil idPersona={}: {}", idPersona, e.getMessage());
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "No se pudo obtener el perfil del usuario."));
        }
    }

    // --- Endpoint para actualizar el perfil de un usuario ---
    // PUT http://localhost:8080/api/usuarios/perfil/5
    @PutMapping("/perfil/{idPersona}")
    public ResponseEntity<?> actualizarPerfil(@PathVariable int idPersona, @RequestBody Persona persona) {
        try {
            usuarioService.actualizarPerfil(idPersona, persona);
            return ResponseEntity.ok().body("Perfil actualizado correctamente");
        } catch (Exception e) {
            log.warn("Error al actualizar perfil idPersona={}: {}", idPersona, e.getMessage());
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "No se pudo actualizar el perfil."));
        }
    }
    
    // --- Endpoint para que un Admin liste todas las personas ---
    // GET http://localhost:8080/api/usuarios/listar-personas
    @GetMapping("/listar-personas")
    public ResponseEntity<List<Persona>> listarPersonas() {
        // (En un futuro, esto debería estar protegido para que solo 'Admin' pueda verlo)
        List<Persona> personas = usuarioService.listarTodasLasPersonas();
        return ResponseEntity.ok(personas);
    }
}
