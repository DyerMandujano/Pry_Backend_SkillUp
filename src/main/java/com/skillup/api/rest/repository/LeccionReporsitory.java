package com.skillup.api.rest.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skillup.api.rest.model.Leccion;

/**
 * Repositorio Spring Data JPA para el acceso a datos de la entidad Leccion Reporsitory.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
public interface LeccionReporsitory extends JpaRepository<Leccion, Integer>{

}
