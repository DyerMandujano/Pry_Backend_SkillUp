package com.skillup.api.rest.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skillup.api.rest.dtos.CertificacionDocenteDTO;
import com.skillup.api.rest.repository.CertificadosDocenteRepository;

/**
 * Servicio de lógica de negocio encargado de gestionar las operaciones de Certificados Docente Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Service
public class CertificadosDocenteService {
    /** Referencia configurada para certificados docente repository. */
	@Autowired
    private CertificadosDocenteRepository certificadosDocenteRepository;

    /**
     * Lista por docente.
     * @param idDocente parámetro de entrada (id docente).
     * @return resultado de tipo {@code List<CertificacionDocenteDTO>} producido por la operación.
     */
    public List<CertificacionDocenteDTO> listarPorDocente(int idDocente) {
        return certificadosDocenteRepository.listarCertificadosPorDocente(idDocente);
    }
}
