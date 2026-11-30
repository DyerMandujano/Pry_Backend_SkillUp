package com.skillup.api.rest.dtos;

import lombok.Data;

/**
 * Objeto de transferencia de datos (DTO) para la comunicación de Login Response.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
public class LoginResponse {

    /** Campo que almacena username (String). */
    private String username;
    /** Campo que almacena rol (String). */
    private String rol;
    /** Campo que almacena nombre completo (String). */
    private String nombreCompleto;
    /** Campo que almacena token (String). */
    private String token;

    /** Campo que almacena id usuario (int). */
    private int idUsuario;  
    /** Campo que almacena id persona (int). */
    private int idPersona;  
    
    private Integer idRolEspecifico; // El idDocente o idEstudiante

    /**
     * Crea una nueva instancia de {@link LoginResponse} inicializando sus dependencias o atributos.
     */
    public LoginResponse() {
    }

    /**
     * Crea una nueva instancia de {@link LoginResponse} inicializando sus dependencias o atributos.
     * @param username valor de tipo {@code String} para inicializar username.
     * @param rol valor de tipo {@code String} para inicializar rol.
     * @param nombreCompleto valor de tipo {@code String} para inicializar nombre completo.
     * @param token valor de tipo {@code String} para inicializar token.
     * @param idUsuario valor de tipo {@code int} para inicializar id usuario.
     * @param idPersona valor de tipo {@code int} para inicializar id persona.
     * @param idRolEspecifico valor de tipo {@code Integer} para inicializar id rol especifico.
     */
    public LoginResponse(String username, String rol, String nombreCompleto, String token, int idUsuario, int idPersona, Integer idRolEspecifico) {
        this.username = username;
        this.rol = rol;
        this.nombreCompleto = nombreCompleto;
        this.token = token;
        this.idUsuario = idUsuario;
        this.idPersona = idPersona;
        this.idRolEspecifico = idRolEspecifico;
    }

    /**
     * Obtiene username.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Asigna username.
     * @param username parámetro de entrada (username).
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Obtiene rol.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getRol() {
        return rol;
    }

    /**
     * Asigna rol.
     * @param rol parámetro de entrada (rol).
     */
    public void setRol(String rol) {
        this.rol = rol;
    }

    /**
     * Obtiene nombre completo.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getNombreCompleto() {
        return nombreCompleto;
    }

    /**
     * Asigna nombre completo.
     * @param nombreCompleto parámetro de entrada (nombre completo).
     */
    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    /**
     * Obtiene token.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getToken() {
        return token;
    }

    /**
     * Asigna token.
     * @param token parámetro de entrada (token).
     */
    public void setToken(String token) {
        this.token = token;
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
     * Obtiene id rol especifico.
     * @return resultado de tipo {@code Integer} producido por la operación.
     */
    public Integer getIdRolEspecifico() {
        return idRolEspecifico;
    }

    /**
     * Asigna id rol especifico.
     * @param idRolEspecifico parámetro de entrada (id rol especifico).
     */
    public void setIdRolEspecifico(Integer idRolEspecifico) {
        this.idRolEspecifico = idRolEspecifico;
    }
}
