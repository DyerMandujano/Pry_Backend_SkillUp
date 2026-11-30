package com.skillup.api.rest.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillup.api.rest.dtos.CertificacionDocenteDTO;
import com.skillup.api.rest.service.CertificadosDocenteService;

/**
 * Controlador REST que expone los endpoints HTTP del módulo Certificados Docente Controller en SkillUp.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@RestController
@RequestMapping("/api/certificados")
public class CertificadosDocenteController {

    /** Referencia configurada para certificados docente service. */
	@Autowired
    private CertificadosDocenteService certificadosDocenteService;

    @GetMapping("/docente/{id}")
    public List<CertificacionDocenteDTO> listarCertificados(
            @PathVariable("id") int idDocente) {

        return certificadosDocenteService.listarPorDocente(idDocente);
    }
}
