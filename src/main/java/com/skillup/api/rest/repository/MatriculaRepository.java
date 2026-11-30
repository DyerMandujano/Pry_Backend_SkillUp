package com.skillup.api.rest.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skillup.api.rest.model.Matricula;

/**
 * Repositorio Spring Data JPA para el acceso a datos de la entidad Matricula Repository.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
public interface MatriculaRepository extends JpaRepository<Matricula, Integer> {
    /**
     * Consulta JPA: Comprueba la existencia de by id estudiante and id curso.
     * @param idEstudiante parámetro de entrada (id estudiante).
     * @param idCurso parámetro de entrada (id curso).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    boolean existsByIdEstudianteAndIdCurso(int idEstudiante, int idCurso);
    /**
     * Consulta JPA: Consulta en base de datos by id estudiante and id curso.
     * @param idEstudiante parámetro de entrada (id estudiante).
     * @param idCurso parámetro de entrada (id curso).
     * @return resultado de tipo {@code List<Matricula>} producido por la operación.
     */
    List<Matricula> findByIdEstudianteAndIdCurso(int idEstudiante, int idCurso);
    /**
     * Consulta JPA: Consulta en base de datos first by id estudiante and id curso.
     * @param idEstudiante parámetro de entrada (id estudiante).
     * @param idCurso parámetro de entrada (id curso).
     * @return resultado de tipo {@code java.util.Optional<Matricula>} producido por la operación.
     */
    java.util.Optional<Matricula> findFirstByIdEstudianteAndIdCurso(int idEstudiante, int idCurso);
    /**
     * Consulta JPA: Consulta en base de datos by id estudiante.
     * @param idEstudiante parámetro de entrada (id estudiante).
     * @return resultado de tipo {@code List<Matricula>} producido por la operación.
     */
    List<Matricula> findByIdEstudiante(int idEstudiante);
}
