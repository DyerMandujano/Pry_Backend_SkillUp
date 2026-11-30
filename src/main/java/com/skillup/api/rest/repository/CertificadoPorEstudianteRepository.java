package com.skillup.api.rest.repository;

import java.util.List;

import com.skillup.api.rest.dtos.CertificadoPorEstudiante;

/**
 * Repositorio Spring Data JPA para el acceso a datos de la entidad Certificado Por Estudiante Repository.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
public interface CertificadoPorEstudianteRepository {

	/**
	 * Consulta JPA: Lista certificados por estudiante.
	 * @param idEstudiante parámetro de entrada (id estudiante).
	 * @return resultado de tipo {@code List<CertificadoPorEstudiante>} producido por la operación.
	 */
	List<CertificadoPorEstudiante> listarCertificadosPorEstudiante(int idEstudiante);
}
