package com.skillup.api.rest.repository;

import java.util.List;

import com.skillup.api.rest.dtos.EvaluacionCursoDTO;

/**
 * Repositorio Spring Data JPA para el acceso a datos de la entidad Evaluacion Curso Repository.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
public interface EvaluacionCursoRepository {
	/**
	 * Consulta JPA: Lista evaluacion por seccion.
	 * @param idSeccion parámetro de entrada (id seccion).
	 * @return resultado de tipo {@code List<EvaluacionCursoDTO>} producido por la operación.
	 */
	List<EvaluacionCursoDTO> listarEvaluacionPorSeccion(int idSeccion);
}
