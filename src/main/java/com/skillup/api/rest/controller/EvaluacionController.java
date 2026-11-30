package com.skillup.api.rest.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillup.api.rest.model.Evaluacion;
import com.skillup.api.rest.service.EvaluacionService;

/**
 * Controlador REST que expone los endpoints HTTP del módulo Evaluacion Controller en SkillUp.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@RestController
@RequestMapping("/api/evaluaciones")
public class EvaluacionController {

    /** Referencia configurada para evaluacion service. */
    @Autowired
    private EvaluacionService evaluacionService;


    /**
     * Endpoint REST: Lista por seccion.
     * @param idSeccion parámetro de entrada (id seccion).
     * @return resultado de tipo {@code List<Evaluacion>} producido por la operación.
     */
    @GetMapping("/seccion/{idSeccion}")
    public List<Evaluacion> listarPorSeccion(@PathVariable int idSeccion) {
        return evaluacionService.MostrarTituloEvaluacionPorSeccion(idSeccion);
    }
    
}
