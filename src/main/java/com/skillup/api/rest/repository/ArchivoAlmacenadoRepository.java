package com.skillup.api.rest.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillup.api.rest.model.ArchivoAlmacenado;

@Repository
public interface ArchivoAlmacenadoRepository extends JpaRepository<ArchivoAlmacenado, Long> {

    Optional<ArchivoAlmacenado> findByNombreArchivo(String nombreArchivo);
}
