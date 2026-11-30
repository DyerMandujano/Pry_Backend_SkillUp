package com.skillup.api.rest.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillup.api.rest.model.TokenRecuperacionPassword;

@Repository
public interface TokenRecuperacionPasswordRepository extends JpaRepository<TokenRecuperacionPassword, Long> {
    Optional<TokenRecuperacionPassword> findTopByIdUsuarioAndUsadoFalseOrderByCreadoEnDesc(int idUsuario);
    List<TokenRecuperacionPassword> findByIdUsuarioAndUsadoFalse(int idUsuario);
}
