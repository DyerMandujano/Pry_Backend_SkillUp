package com.skillup.api.rest.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillup.api.rest.model.CorreoRecuperacion;

@Repository
public interface CorreoRecuperacionRepository extends JpaRepository<CorreoRecuperacion, Integer> {
    Optional<CorreoRecuperacion> findByCorreoIgnoreCase(String correo);
}
