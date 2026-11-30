package com.skillup.api.rest.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skillup.api.rest.model.Evaluacion;

/**
 * Repositorio Spring Data JPA para el acceso a datos de la entidad Evaluacion Repository.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
public interface EvaluacionRepository extends JpaRepository<Evaluacion, Integer> {
   
}

