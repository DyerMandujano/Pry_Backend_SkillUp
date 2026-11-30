package com.skillup.api.rest.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillup.api.rest.model.ArchivoAlmacenado;

/**
 * Repositorio Spring Data JPA para el acceso a datos de la entidad Archivo Almacenado Repository.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Repository
public interface ArchivoAlmacenadoRepository extends JpaRepository<ArchivoAlmacenado, Long> {

    /**
     * Consulta JPA: Consulta en base de datos by nombre archivo.
     * @param nombreArchivo parámetro de entrada (nombre archivo).
     * @return resultado de tipo {@code Optional<ArchivoAlmacenado>} producido por la operación.
     */
    Optional<ArchivoAlmacenado> findByNombreArchivo(String nombreArchivo);
}
