package com.skillup.api.rest.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillup.api.rest.model.TokenRecuperacionPassword;

/**
 * Repositorio Spring Data JPA para el acceso a datos de la entidad Token Recuperacion Password Repository.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Repository
public interface TokenRecuperacionPasswordRepository extends JpaRepository<TokenRecuperacionPassword, Long> {
    /**
     * Consulta JPA: Consulta en base de datos top by id usuario and usado false order by creado en desc.
     * @param idUsuario parámetro de entrada (id usuario).
     * @return resultado de tipo {@code Optional<TokenRecuperacionPassword>} producido por la operación.
     */
    Optional<TokenRecuperacionPassword> findTopByIdUsuarioAndUsadoFalseOrderByCreadoEnDesc(int idUsuario);
    /**
     * Consulta JPA: Consulta en base de datos by id usuario and usado false.
     * @param idUsuario parámetro de entrada (id usuario).
     * @return resultado de tipo {@code List<TokenRecuperacionPassword>} producido por la operación.
     */
    List<TokenRecuperacionPassword> findByIdUsuarioAndUsadoFalse(int idUsuario);
}
