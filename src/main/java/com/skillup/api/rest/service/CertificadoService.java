package com.skillup.api.rest.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skillup.api.rest.dtos.CertificadoPorEstudiante;
import com.skillup.api.rest.repository.CertificadoPorEstudianteRepository;

/**
 * Servicio de lógica de negocio encargado de gestionar las operaciones de Certificado Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Service
public class CertificadoService {
	
    /** Referencia configurada para certificado repository. */
	@Autowired
    private CertificadoPorEstudianteRepository certificadoRepository;

    /**
     * Lista certificados.
     * @param idEstudiante parámetro de entrada (id estudiante).
     * @return resultado de tipo {@code List<CertificadoPorEstudiante>} producido por la operación.
     */
    public List<CertificadoPorEstudiante> listarCertificados(int idEstudiante) {
        return certificadoRepository.listarCertificadosPorEstudiante(idEstudiante);
    }
}
