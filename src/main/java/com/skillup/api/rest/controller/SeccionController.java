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

import com.skillup.api.rest.model.Seccion;
import com.skillup.api.rest.service.DocenteOwnershipService;
import com.skillup.api.rest.service.SeccionService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/secciones")
public class SeccionController {

	@Autowired
    private SeccionService seccionService;

	@Autowired(required = false)
    private DocenteOwnershipService docenteOwnershipService;

	@GetMapping("/curso/{idCurso}")
    public List<Seccion> listarPorCurso(@PathVariable int idCurso) {
        return seccionService.listarSeccionesPorCurso(idCurso);
    }
	
	@GetMapping("/cursoAC/{idCurso}")
    public List<Seccion> listarActivosPorCurso(@PathVariable int idCurso) {
        return seccionService.listarSeccionesActivasPorCurso(idCurso);
    }
	
	@GetMapping("/seccion/{id}")
    public Seccion obtenerSeccionPorId(@PathVariable int id) {
        return seccionService.obtenerSeccionPorId(id);
    }
	
	@PostMapping
    public ResponseEntity<String> insertarSeccion(@RequestBody Seccion seccion, HttpServletRequest request) {
        if (DocenteOwnershipService.esDocente(request)
                && (docenteOwnershipService == null
                    || !docenteOwnershipService.tieneAccesoACurso(request, seccion != null ? seccion.getIdCurso() : null))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado: no puedes crear secciones en un curso de otro docente.");
        }
        seccionService.insertarSeccion(seccion);
        return ResponseEntity.ok("✅ Sección registrada correctamente mediante procedimiento almacenado.");
    }
	
	//Actualizar seccion por ID 
    @PutMapping("/seccion/{id}")
    public ResponseEntity<String> actualizarSeccion(@PathVariable int id, @RequestBody Seccion seccion, HttpServletRequest request) {
        if (DocenteOwnershipService.esDocente(request)) {
            boolean okSeccion = docenteOwnershipService != null && docenteOwnershipService.tieneAccesoASeccion(request, id);
            boolean okCursoDestino = seccion == null || seccion.getIdCurso() == null
                    || (docenteOwnershipService != null && docenteOwnershipService.tieneAccesoACurso(request, seccion.getIdCurso()));
            if (!okSeccion || !okCursoDestino) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Acceso denegado: no puedes modificar secciones de otro docente.");
            }
        }
        seccion.setIdSeccion(id); // asegurar que coincida el ID del body con el de la URL
        seccionService.actualizarSeccion(seccion);
        return ResponseEntity.ok("✅ Sección actualizada correctamente mediante procedimiento almacenado.");
    }
    
	 //Eliminar seccion por ID
	    @DeleteMapping("/seccion/{id}")
	    public ResponseEntity<String> eliminarSeccion(@PathVariable int id, HttpServletRequest request) {
	    	if (DocenteOwnershipService.esDocente(request)
	    	        && (docenteOwnershipService == null || !docenteOwnershipService.tieneAccesoASeccion(request, id))) {
	    	    return ResponseEntity.status(HttpStatus.FORBIDDEN)
	    	            .body("Acceso denegado: no puedes eliminar secciones de otro docente.");
	    	}
	    	seccionService.eliminarSeccion(id);
	        return ResponseEntity.ok("🗑️ Sección eliminada correctamente (Estado cambiado a 0).");
	    }
}
