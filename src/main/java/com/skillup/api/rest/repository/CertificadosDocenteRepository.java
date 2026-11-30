package com.skillup.api.rest.repository;

import java.util.List;

import com.skillup.api.rest.dtos.CertificacionDocenteDTO;

/**
 * Repositorio Spring Data JPA para el acceso a datos de la entidad Certificados Docente Repository.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
public interface CertificadosDocenteRepository {

	/**
	 * Consulta JPA: Lista certificados por docente.
	 * @param idDocente parámetro de entrada (id docente).
	 * @return resultado de tipo {@code List<CertificacionDocenteDTO>} producido por la operación.
	 */
	List<CertificacionDocenteDTO> listarCertificadosPorDocente(int idDocente);
}
