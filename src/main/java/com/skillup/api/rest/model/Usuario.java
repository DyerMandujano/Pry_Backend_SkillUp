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
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad JPA que mapea la tabla correspondiente a Usuario en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data 
@NoArgsConstructor 
@Entity 
@Table(name = "Usuario") 
public class Usuario {

    /** Campo que almacena id usuario (int). */
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    @Column(name = "Id_Usuario")
    private int idUsuario;
    
    /** Campo que almacena id persona (int). */
    @Column(name = "Id_Persona")
    private int idPersona;
    
    /** Campo que almacena username (String). */
    @Column(name = "Usuario")
    private String username;
    
    /** Campo que almacena contrasenia (String). */
    @Column(name = "Contrasenia")
    private String contrasenia;
    
    /** Campo que almacena rol (String). */
    @Column(name = "Rol")
    private String rol;
    
    /** Campo que almacena fec registro (Date). */
    @Column(name = "Fec_Registro")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fecRegistro;

    /** Campo que almacena intentos fallidos (int). */
    @Column(name = "Intentos_Fallidos")
    private int intentosFallidos;

    /** Campo que almacena fec bloqueo hasta (Date). */
    @Column(name = "Fec_Bloqueo_Hasta")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fecBloqueoHasta;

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
     * Obtiene contrasenia.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getContrasenia() {
        return contrasenia;
    }

    /**
     * Asigna contrasenia.
     * @param contrasenia parámetro de entrada (contrasenia).
     */
    public void setContrasenia(String contrasenia) {
        this.contrasenia = contrasenia;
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
     * Obtiene fec registro.
     * @return resultado de tipo {@code Date} producido por la operación.
     */
    public Date getFecRegistro() {
        return fecRegistro;
    }

    /**
     * Asigna fec registro.
     * @param fecRegistro parámetro de entrada (fec registro).
     */
    public void setFecRegistro(Date fecRegistro) {
        this.fecRegistro = fecRegistro;
    }

    /**
     * Obtiene intentos fallidos.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIntentosFallidos() {
        return intentosFallidos;
    }

    /**
     * Asigna intentos fallidos.
     * @param intentosFallidos parámetro de entrada (intentos fallidos).
     */
    public void setIntentosFallidos(int intentosFallidos) {
        this.intentosFallidos = intentosFallidos;
    }

    /**
     * Obtiene fec bloqueo hasta.
     * @return resultado de tipo {@code Date} producido por la operación.
     */
    public Date getFecBloqueoHasta() {
        return fecBloqueoHasta;
    }

    /**
     * Asigna fec bloqueo hasta.
     * @param fecBloqueoHasta parámetro de entrada (fec bloqueo hasta).
     */
    public void setFecBloqueoHasta(Date fecBloqueoHasta) {
        this.fecBloqueoHasta = fecBloqueoHasta;
    }
}