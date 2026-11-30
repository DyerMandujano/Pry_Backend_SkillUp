package com.skillup.api.rest.repository;

import java.util.Date;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.skillup.api.rest.model.Usuario;

/**
 * Repositorio Spring Data JPA para el acceso a datos de la entidad Usuario Repository.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    /**
     * Consulta JPA: Consulta en base de datos by username.
     * @param username parámetro de entrada (username).
     * @return resultado de tipo {@code Usuario} producido por la operación.
     */
    Usuario findByUsername(String username);

    /**
     * Consulta JPA: Consulta en base de datos by id persona.
     * @param idPersona parámetro de entrada (id persona).
     * @return resultado de tipo {@code java.util.Optional<Usuario>} producido por la operación.
     */
    java.util.Optional<Usuario> findByIdPersona(int idPersona);

    /**
     * Consulta JPA: Comprueba la existencia de by username.
     * @param username parámetro de entrada (username).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    boolean existsByUsername(String username);

    /**
     * Consulta JPA: Actualiza password.
     * @param idUsuario parámetro de entrada (id usuario).
     * @param nuevaPassword parámetro de entrada (nueva password).
     */
    @Modifying
    @Query("UPDATE Usuario u SET u.contrasenia = ?2 WHERE u.idUsuario = ?1")
    void actualizarPassword(Integer idUsuario, String nuevaPassword);

    /**
     * Actualización condicional para migración progresiva a BCrypt sin sobrescribir cambios simultáneos.
     */
    @Modifying
    @Query("UPDATE Usuario u SET u.contrasenia = :nuevoHash WHERE u.idUsuario = :idUsuario AND u.contrasenia = :hashAnterior")
    int actualizarPasswordSiCoincide(
            @Param("idUsuario") Integer idUsuario,
            @Param("hashAnterior") String hashAnterior,
            @Param("nuevoHash") String nuevoHash);

    /**
     * Incremento atómico de intentos fallidos y bloqueo de 30 min al llegar a 3 fallos.
     * Si un bloqueo previo ya venció, reinicia el conteo a 1.
     */
    @Modifying
    @Query("UPDATE Usuario u SET "
            + "u.intentosFallidos = CASE WHEN u.fecBloqueoHasta IS NOT NULL AND u.fecBloqueoHasta <= :ahora THEN 1 ELSE COALESCE(u.intentosFallidos, 0) + 1 END, "
            + "u.fecBloqueoHasta = CASE WHEN (CASE WHEN u.fecBloqueoHasta IS NOT NULL AND u.fecBloqueoHasta <= :ahora THEN 1 ELSE COALESCE(u.intentosFallidos, 0) + 1 END) >= 3 THEN :bloqueoHasta ELSE NULL END "
            + "WHERE u.idUsuario = :idUsuario")
    int registrarFalloLoginAtomico(
            @Param("idUsuario") Integer idUsuario,
            @Param("ahora") Date ahora,
            @Param("bloqueoHasta") Date bloqueoHasta);

    @Modifying
    @Query("UPDATE Usuario u SET u.intentosFallidos = 0, u.fecBloqueoHasta = NULL WHERE u.idUsuario = :idUsuario")
    int limpiarIntentosFallidos(@Param("idUsuario") Integer idUsuario);

    /**
     * Consulta JPA: sp delete estudiante.
     * @param idUsuario parámetro de entrada (id usuario).
     */
    @Procedure(name = "SP_DeleteEstudiante")
    void spDeleteEstudiante(Integer idUsuario);
}
