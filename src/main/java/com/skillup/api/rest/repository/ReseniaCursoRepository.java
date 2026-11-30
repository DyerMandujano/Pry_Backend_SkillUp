package com.skillup.api.rest.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillup.api.rest.model.ReseniaCurso;

/**
 * Repositorio Spring Data JPA para el acceso a datos de la entidad Resenia Curso Repository.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Repository
public interface ReseniaCursoRepository extends JpaRepository<ReseniaCurso, Integer> {
    /**
     * Consulta JPA: Consulta en base de datos by id curso and estado order by fecha resenia desc.
     * @param idCurso parámetro de entrada (id curso).
     * @param estado parámetro de entrada (estado).
     * @return resultado de tipo {@code List<ReseniaCurso>} producido por la operación.
     */
    List<ReseniaCurso> findByIdCursoAndEstadoOrderByFechaReseniaDesc(Integer idCurso, Integer estado);
    /**
     * Consulta JPA: Consulta en base de datos by id curso order by fecha resenia desc.
     * @param idCurso parámetro de entrada (id curso).
     * @return resultado de tipo {@code List<ReseniaCurso>} producido por la operación.
     */
    List<ReseniaCurso> findByIdCursoOrderByFechaReseniaDesc(Integer idCurso);
}
