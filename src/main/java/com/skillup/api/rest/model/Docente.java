package com.skillup.api.rest.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad JPA que mapea la tabla correspondiente a Docente en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Entity 
@Table(name = "Docente") 
public class Docente {

    /** Campo que almacena id docente (int). */
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    @Column(name = "Id_Docente") 
    private int idDocente; 

    /** Campo que almacena id persona (int). */
    @Column(name = "Id_Persona")
    private int idPersona; 

    /** Campo que almacena especialidad (String). */
    @Column(name = "Especialidad")
    private String especialidad; 

    /** Campo que almacena grado academico (String). */
    @Column(name = "Grado_Academico") 
    @JsonProperty("grado_academico")
    private String gradoAcademico; 

    /** Campo que almacena firma (String). */
    @Column(name = "Firma")
    private String firma; 

    /** Campo que almacena estado (int). */
    @Column(name = "Estado")
    private int estado;

    /**
     * Crea una nueva instancia de {@link Docente} inicializando sus dependencias o atributos.
     */
    public Docente() {
    }

    /**
     * Crea una nueva instancia de {@link Docente} inicializando sus dependencias o atributos.
     * @param idDocente valor de tipo {@code int} para inicializar id docente.
     * @param idPersona valor de tipo {@code int} para inicializar id persona.
     * @param especialidad valor de tipo {@code String} para inicializar especialidad.
     * @param gradoAcademico valor de tipo {@code String} para inicializar grado academico.
     * @param firma valor de tipo {@code String} para inicializar firma.
     * @param estado valor de tipo {@code int} para inicializar estado.
     */
    public Docente(int idDocente, int idPersona, String especialidad, String gradoAcademico, String firma, int estado) {
        this.idDocente = idDocente;
        this.idPersona = idPersona;
        this.especialidad = especialidad;
        this.gradoAcademico = gradoAcademico;
        this.firma = firma;
        this.estado = estado;
    }

    /**
     * Obtiene id docente.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdDocente() {
        return idDocente;
    }

    /**
     * Asigna id docente.
     * @param idDocente parámetro de entrada (id docente).
     */
    public void setIdDocente(int idDocente) {
        this.idDocente = idDocente;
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
     * Obtiene especialidad.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getEspecialidad() {
        return especialidad;
    }

    /**
     * Asigna especialidad.
     * @param especialidad parámetro de entrada (especialidad).
     */
    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    /**
     * Obtiene grado academico.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getGradoAcademico() {
        return gradoAcademico;
    }

    /**
     * Asigna grado academico.
     * @param gradoAcademico parámetro de entrada (grado academico).
     */
    public void setGradoAcademico(String gradoAcademico) {
        this.gradoAcademico = gradoAcademico;
    }

    /**
     * Obtiene firma.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getFirma() {
        return firma;
    }

    /**
     * Asigna firma.
     * @param firma parámetro de entrada (firma).
     */
    public void setFirma(String firma) {
        this.firma = firma;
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
}