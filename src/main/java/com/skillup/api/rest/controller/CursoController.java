package com.skillup.api.rest.controller;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.skillup.api.rest.config.ErrorSanitizer;

import com.skillup.api.rest.model.Curso;
import com.skillup.api.rest.model.CursoMatricula;
import com.skillup.api.rest.model.CursoNoMatricula;
import com.skillup.api.rest.service.CursoService;
import com.skillup.api.rest.service.DocenteOwnershipService;
import com.skillup.api.rest.service.FileStorageService;
import com.skillup.api.rest.service.JwtTokenService.JwtClaims;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Controlador REST que expone los endpoints HTTP del módulo Curso Controller en SkillUp.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@RestController
@RequestMapping("/api/cursos")
public class CursoController {

	private static final Logger log = LoggerFactory.getLogger(CursoController.class);
	  @Autowired
	    private CursoService cursoService;

	  @Autowired
	    private FileStorageService fileStorageService;

	  @Autowired(required = false)
	    private DocenteOwnershipService docenteOwnershipService;

	    /**
	     * Endpoint REST: Lista cursos.
	     * @return resultado de tipo {@code List<Curso>} producido por la operación.
	     */
	    @GetMapping
	    public List<Curso> listarCursos() {
	        return cursoService.listarCursos();
	    }
	    
	    /**
	     * Endpoint REST: Obtiene curso por id.
	     * @param id parámetro de entrada (id).
	     * @return resultado de tipo {@code Curso} producido por la operación.
	     */
	    @GetMapping("/{id}")
	    public Curso obtenerCursoPorId(@PathVariable int id) {
	        return cursoService.obtenerCursoPorId(id);
	    }
	    
	    /**
	     * Endpoint REST: Lista por docente.
	     * @param idDocente parámetro de entrada (id docente).
	     * @return resultado de tipo {@code List<Curso>} producido por la operación.
	     */
	    @GetMapping("/docente/{idDocente}")
	    public List<Curso> listarPorDocente(@PathVariable int idDocente) {
	        return cursoService.listarCursosPorDocente(idDocente);
	    }

	    /**
	     * Endpoint REST: Inserta curso.
	     * @param curso parámetro de entrada (curso).
	     * @param request parámetro de entrada (request).
	     * @return resultado de tipo {@code ResponseEntity<String>} producido por la operación.
	     */
	    @PostMapping
	    public ResponseEntity<String> insertarCurso(@RequestBody Curso curso, HttpServletRequest request) {
	        if (DocenteOwnershipService.esDocente(request)) {
	            JwtClaims claims = DocenteOwnershipService.obtenerClaims(request);
	            if (curso == null || claims == null || claims.idRolEspecifico() == null) {
	                return ResponseEntity.status(HttpStatus.FORBIDDEN)
	                        .body("Acceso denegado: no puedes registrar cursos sin un perfil docente válido.");
	            }
	            if (curso.getIdDocente() == null) {
	                curso.setIdDocente(claims.idRolEspecifico());
	            } else if (docenteOwnershipService == null
	                    || !docenteOwnershipService.tieneAccesoADocente(request, curso.getIdDocente())) {
	                return ResponseEntity.status(HttpStatus.FORBIDDEN)
	                        .body("Acceso denegado: solo puedes crear cursos asignados a tu propia cuenta docente.");
	            }
	        }
	        cursoService.insertarCurso(curso);
	        return ResponseEntity.ok("✅ Curso registrado correctamente mediante procedimiento almacenado.");
	    }
	    
	    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	    public ResponseEntity<?> subirImagenCurso(@RequestParam("archivo") MultipartFile archivo) {
	        try {
	            if (archivo == null || archivo.isEmpty()) {
	                return ResponseEntity.badRequest().body("El archivo está vacío.");
	            }

	            String originalName = archivo.getOriginalFilename();
	            if (originalName == null || originalName.trim().isEmpty()) {
	                originalName = "curso_" + System.currentTimeMillis() + ".jpg";
	            }
	            String uniqueName = UUID.randomUUID().toString().substring(0, 8) + "_" + originalName;
	            String safeName = fileStorageService.guardarArchivo(archivo, uniqueName);

	            Map<String, String> response = new HashMap<>();
	            response.put("fileName", safeName);
	            response.put("url", "/uploads/" + safeName);
	            return ResponseEntity.ok(response);
	        } catch (IllegalArgumentException e) {
	            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "Archivo no válido."));
	        } catch (IOException e) {
	            log.error("Error de almacenamiento al subir imagen de curso: {}", e.getMessage());
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                    .body("Error interno al subir la imagen del curso.");
	        }
	    }
	    
	 // 🔹 Actualizar curso por ID 
	    @PutMapping("/{id}")
	    public ResponseEntity<String> actualizarCurso(@PathVariable int id, @RequestBody Curso curso, HttpServletRequest request) {
	        if (DocenteOwnershipService.esDocente(request)) {
	            JwtClaims claims = DocenteOwnershipService.obtenerClaims(request);
	            if (docenteOwnershipService == null
	                    || !docenteOwnershipService.tieneAccesoACurso(request, id)) {
	                return ResponseEntity.status(HttpStatus.FORBIDDEN)
	                        .body("Acceso denegado: no puedes modificar un curso de otro docente.");
	            }
	            if (curso != null && curso.getIdDocente() != null
	                    && !docenteOwnershipService.tieneAccesoADocente(request, curso.getIdDocente())) {
	                return ResponseEntity.status(HttpStatus.FORBIDDEN)
	                        .body("Acceso denegado: no puedes reasignar el curso a otro docente.");
	            }
	            if (curso != null && curso.getIdDocente() == null && claims != null) {
	                curso.setIdDocente(claims.idRolEspecifico());
	            }
	        }
	        curso.setIdCurso(id); // asegurar que coincida el ID del body con el de la URL
	        cursoService.actualizarCurso(curso);
	        return ResponseEntity.ok("✅ Curso actualizado correctamente mediante procedimiento almacenado.");
	    }
	    
	 // 🔹 Eliminar curso por ID (SP_DeleteCursoPorID)
	    @DeleteMapping("/{id}")
	    public ResponseEntity<String> eliminarCurso(@PathVariable int id, HttpServletRequest request) {
	        if (DocenteOwnershipService.esDocente(request)
	                && (docenteOwnershipService == null || !docenteOwnershipService.tieneAccesoACurso(request, id))) {
	            return ResponseEntity.status(HttpStatus.FORBIDDEN)
	                    .body("Acceso denegado: no puedes eliminar un curso de otro docente.");
	        }
	        cursoService.eliminarCurso(id);
	        return ResponseEntity.ok("🗑️ Curso eliminado correctamente (Estado cambiado a 0).");
	    }
	    
	 // 🔹 Listar cursos matriculados por estudiante
	    @GetMapping("/matricula/estudiante/{idEstudiante}")
	    public List<CursoMatricula> listarCursosPorEstudiante(@PathVariable int idEstudiante) {
	        return cursoService.listarCursosPorMatriculaEst(idEstudiante);
	    }
	    
	    // 🔹 Listar cursos NO matriculados por estudiante
	    @GetMapping("/no-matricula/{idEstudiante}")
	    public List<CursoNoMatricula> listarCursosNoMatriculaEstudiante(@PathVariable int idEstudiante) {
	        return cursoService.listarCursosSinMatricularse(idEstudiante);
	    }

}
