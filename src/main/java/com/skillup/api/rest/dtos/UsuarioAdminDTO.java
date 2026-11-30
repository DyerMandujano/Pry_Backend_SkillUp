package com.skillup.api.rest.dtos;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

/**
 * Objeto de transferencia de datos (DTO) para la comunicación de Usuario Admin DTO.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
public class UsuarioAdminDTO {

    /** Campo que almacena id usuario (int). */
    @JsonProperty("id_usuario")
    private int idUsuario;

    /** Campo que almacena id persona (int). */
    @JsonProperty("id_persona")
    private int idPersona;

    /** Campo que almacena username (String). */
    private String username;
    /** Campo que almacena dni (String). */
    private String dni;
    /** Campo que almacena nombres (String). */
    private String nombres;
    /** Campo que almacena apellidos (String). */
    private String apellidos;

    /** Campo que almacena nombre completo (String). */
    @JsonProperty("nombre_completo")
    private String nombreCompleto;

    /** Campo que almacena genero (String). */
    private String genero;
    /** Campo que almacena rol (String). */
    private String rol;
    /** Campo que almacena estado (int). */
    private int estado;

    /** Campo que almacena fecha registro (Date). */
    @JsonProperty("fecha_registro")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date fechaRegistro;

    /**
     * Crea una nueva instancia de {@link UsuarioAdminDTO} inicializando sus dependencias o atributos.
     */
    public UsuarioAdminDTO() {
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
     * Obtiene dni.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getDni() {
        return dni;
    }

    /**
     * Asigna dni.
     * @param dni parámetro de entrada (dni).
     */
    public void setDni(String dni) {
        this.dni = dni;
    }

    /**
     * Obtiene nombres.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getNombres() {
        return nombres;
    }

    /**
     * Asigna nombres.
     * @param nombres parámetro de entrada (nombres).
     */
    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    /**
     * Obtiene apellidos.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getApellidos() {
        return apellidos;
    }

    /**
     * Asigna apellidos.
     * @param apellidos parámetro de entrada (apellidos).
     */
    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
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
     * Obtiene genero.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getGenero() {
        return genero;
    }

    /**
     * Asigna genero.
     * @param genero parámetro de entrada (genero).
     */
    public void setGenero(String genero) {
        this.genero = genero;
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
     * Obtiene estado.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getEstado() {
        return estado;
    }

    /**
     * Asigna estado.
     * @param estado parámetro de entrada (estado).
     */
    public void setEstado(int estado) {
        this.estado = estado;
    }

    /**
     * Obtiene fecha registro.
     * @return resultado de tipo {@code Date} producido por la operación.
     */
    public Date getFechaRegistro() {
        return fechaRegistro;
    }

    /**
     * Asigna fecha registro.
     * @param fechaRegistro parámetro de entrada (fecha registro).
     */
    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
