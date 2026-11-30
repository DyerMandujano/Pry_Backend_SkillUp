package com.skillup.api.rest.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillup.api.rest.model.CorreoRecuperacion;

/**
 * Repositorio Spring Data JPA para el acceso a datos de la entidad Correo Recuperacion Repository.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Repository
public interface CorreoRecuperacionRepository extends JpaRepository<CorreoRecuperacion, Integer> {
    /**
     * Consulta JPA: Consulta en base de datos by correo ignore case.
     * @param correo parámetro de entrada (correo).
     * @return resultado de tipo {@code Optional<CorreoRecuperacion>} producido por la operación.
     */
    Optional<CorreoRecuperacion> findByCorreoIgnoreCase(String correo);
}
