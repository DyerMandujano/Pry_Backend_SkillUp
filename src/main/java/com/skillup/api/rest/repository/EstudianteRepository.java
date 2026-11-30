package com.skillup.api.rest.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillup.api.rest.model.Estudiante;

/**
 * Repositorio Spring Data JPA para el acceso a datos de la entidad Estudiante Repository.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Repository
public interface EstudianteRepository extends JpaRepository<Estudiante, Integer> {
    // No necesita nada.
    
    Estudiante findByIdPersona(int idPersona);
}
