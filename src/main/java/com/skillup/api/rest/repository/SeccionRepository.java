package com.skillup.api.rest.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.skillup.api.rest.model.Seccion;

/**
 * Repositorio Spring Data JPA para el acceso a datos de la entidad Seccion Repository.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
public interface SeccionRepository extends JpaRepository<Seccion, Integer> {

}
