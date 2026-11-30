package com.skillup.api.rest.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

/**
 * Entidad JPA que mapea la tabla correspondiente a Token Recuperacion Password en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Entity
@Table(name = "token_recuperacion_password")
public class TokenRecuperacionPassword {

    /** Campo que almacena id token (Long). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_token")
    private Long idToken;

    /** Campo que almacena id usuario (int). */
    @Column(name = "id_usuario", nullable = false)
    private int idUsuario;

    /** Campo que almacena id persona (int). */
    @Column(name = "id_persona", nullable = false)
    private int idPersona;

    /** Campo que almacena codigo hash (String). */
    @Column(name = "codigo_hash", nullable = false, length = 160)
    private String codigoHash;

    /** Campo que almacena expira en (Date). */
    @Column(name = "expira_en", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date expiraEn;

    /** Campo que almacena intentos (int). */
    @Column(name = "intentos", nullable = false)
    private int intentos;

    /** Campo que almacena usado (boolean). */
    @Column(name = "usado", nullable = false)
    private boolean usado;

    /** Campo que almacena creado en (Date). */
    @Column(name = "creado_en", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date creadoEn;

    /**
     * Crea una nueva instancia de {@link TokenRecuperacionPassword} inicializando sus dependencias o atributos.
     */
    public TokenRecuperacionPassword() {
    }

    /**
     * Obtiene id token.
     * @return resultado de tipo {@code Long} producido por la operación.
     */
    public Long getIdToken() {
        return idToken;
    }

    /**
     * Asigna id token.
     * @param idToken parámetro de entrada (id token).
     */
    public void setIdToken(Long idToken) {
        this.idToken = idToken;
    }

    /**
     * Obtiene id usuario.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdUsuario() {
        return idUsuario;
    }

    /**
     * Asigna id usuario.
     * @param idUsuario parámetro de entrada (id usuario).
     */
    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    /**
     * Obtiene id persona.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdPersona() {
        return idPersona;
    }

    /**
     * Asigna id persona.
     * @param idPersona parámetro de entrada (id persona).
     */
    public void setIdPersona(int idPersona) {
        this.idPersona = idPersona;
    }

    /**
     * Obtiene codigo hash.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getCodigoHash() {
        return codigoHash;
    }

    /**
     * Asigna codigo hash.
     * @param codigoHash parámetro de entrada (codigo hash).
     */
    public void setCodigoHash(String codigoHash) {
        this.codigoHash = codigoHash;
    }

    /**
     * Obtiene expira en.
     * @return resultado de tipo {@code Date} producido por la operación.
     */
    public Date getExpiraEn() {
        return expiraEn;
    }

    /**
     * Asigna expira en.
     * @param expiraEn parámetro de entrada (expira en).
     */
    public void setExpiraEn(Date expiraEn) {
        this.expiraEn = expiraEn;
    }

    /**
     * Obtiene intentos.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIntentos() {
        return intentos;
    }

    /**
     * Asigna intentos.
     * @param intentos parámetro de entrada (intentos).
     */
    public void setIntentos(int intentos) {
        this.intentos = intentos;
    }

    /**
     * Verifica si usado.
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    public boolean isUsado() {
        return usado;
    }

    /**
     * Asigna usado.
     * @param usado parámetro de entrada (usado).
     */
    public void setUsado(boolean usado) {
        this.usado = usado;
    }

    /**
     * Obtiene creado en.
     * @return resultado de tipo {@code Date} producido por la operación.
     */
    public Date getCreadoEn() {
        return creadoEn;
    }

    /**
     * Asigna creado en.
     * @param creadoEn parámetro de entrada (creado en).
     */
    public void setCreadoEn(Date creadoEn) {
        this.creadoEn = creadoEn;
    }
}
