package com.skillup.api.rest.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

/**
 * Entidad JPA que mapea la tabla correspondiente a Correo Recuperacion en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Entity
@Table(name = "correo_recuperacion")
public class CorreoRecuperacion {

    /** Campo que almacena id persona (Integer). */
    @Id
    @Column(name = "id_persona")
    private Integer idPersona;

    /** Campo que almacena correo (String). */
    @Column(name = "correo", nullable = false, length = 255)
    private String correo;

    /** Campo que almacena fecha actualizacion (Date). */
    @Column(name = "fecha_actualizacion", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaActualizacion;

    /**
     * Crea una nueva instancia de {@link CorreoRecuperacion} inicializando sus dependencias o atributos.
     */
    public CorreoRecuperacion() {
    }

    /**
     * Obtiene id persona.
     * @return resultado de tipo {@code Integer} producido por la operación.
     */
    public Integer getIdPersona() {
        return idPersona;
    }

    /**
     * Asigna id persona.
     * @param idPersona parámetro de entrada (id persona).
     */
    public void setIdPersona(Integer idPersona) {
        this.idPersona = idPersona;
    }

    /**
     * Obtiene correo.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getCorreo() {
        return correo;
    }

    /**
     * Asigna correo.
     * @param correo parámetro de entrada (correo).
     */
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /**
     * Obtiene fecha actualizacion.
     * @return resultado de tipo {@code Date} producido por la operación.
     */
    public Date getFechaActualizacion() {
        return fechaActualizacion;
    }

    /**
     * Asigna fecha actualizacion.
     * @param fechaActualizacion parámetro de entrada (fecha actualizacion).
     */
    public void setFechaActualizacion(Date fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}
