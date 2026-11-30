package com.skillup.api.rest.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillup.api.rest.model.DocenteC;
import com.skillup.api.rest.service.DocenteCService;

/**
 * Controlador REST que expone los endpoints HTTP del módulo Docente CController en SkillUp.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@RestController
@RequestMapping("/api/docentess")
public class DocenteCController {

	
    /** Referencia configurada para docente cservice. */
	@Autowired
    private DocenteCService docenteCService;

    // 🔹 GET: Listar docentes (SP_ListarDocentes)
    @GetMapping
    public List<DocenteC> listarDocentes() {
        return docenteCService.listarDocentes();
    }
}
