package com.skillup.api.rest.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad JPA que mapea la tabla correspondiente a Estudiante en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Entity 
@Table(name = "Estudiante") 
public class Estudiante {

    /** Campo que almacena id estudiante (int). */
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    @Column(name = "Id_Estudiante") 
    private int idEstudiante;
    
    /** Campo que almacena id persona (int). */
    @Column(name = "Id_Persona") 
    private int idPersona;
    
    /** Campo que almacena nivel educativo (String). */
    @Column(name = "Nivel_Educativo") 
    @JsonProperty("nivel_educativo")
    private String nivelEducativo;
    
    /** Campo que almacena estado (int). */
    @Column(name = "Estado")
    private int estado;

    /**
     * Crea una nueva instancia de {@link Estudiante} inicializando sus dependencias o atributos.
     */
    public Estudiante() {
    }

    /**
     * Crea una nueva instancia de {@link Estudiante} inicializando sus dependencias o atributos.
     * @param idEstudiante valor de tipo {@code int} para inicializar id estudiante.
     * @param idPersona valor de tipo {@code int} para inicializar id persona.
     * @param nivelEducativo valor de tipo {@code String} para inicializar nivel educativo.
     * @param estado valor de tipo {@code int} para inicializar estado.
     */
    public Estudiante(int idEstudiante, int idPersona, String nivelEducativo, int estado) {
        this.idEstudiante = idEstudiante;
        this.idPersona = idPersona;
        this.nivelEducativo = nivelEducativo;
        this.estado = estado;
    }

    /**
     * Obtiene id estudiante.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdEstudiante() {
        return idEstudiante;
    }

    /**
     * Asigna id estudiante.
     * @param idEstudiante parámetro de entrada (id estudiante).
     */
    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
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
     * Obtiene nivel educativo.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getNivelEducativo() {
        return nivelEducativo;
    }

    /**
     * Asigna nivel educativo.
     * @param nivelEducativo parámetro de entrada (nivel educativo).
     */
    public void setNivelEducativo(String nivelEducativo) {
        this.nivelEducativo = nivelEducativo;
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