package com.skillup.api.rest.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Entidad JPA que mapea la tabla correspondiente a Evaluacion en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
@Entity
@Table(name = "Evaluacion")
public class Evaluacion {

    /** Campo que almacena id evaluacion (int). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name= "Id_Evaluacion")
    private int idEvaluacion;

    /** Campo que almacena id seccion (int). */
    @Column(name = "Id_Seccion")
    private int idSeccion;
    
    /** Campo que almacena titulo (String). */
    @Column(name = "Titulo", length = 50)
    private String titulo;

    /** Campo que almacena fecha creacion (LocalDate). */
    @Column(name = "Fecha_Creacion")
    private LocalDate fechaCreacion;

    /** Campo que almacena estado (int). */
    @Column(name = "Estado")
    private int estado;

    /**
     * Crea una nueva instancia de {@link Evaluacion} inicializando sus dependencias o atributos.
     */
    public Evaluacion() {
    }

    /**
     * Obtiene id evaluacion.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdEvaluacion() {
        return idEvaluacion;
    }

    /**
     * Asigna id evaluacion.
     * @param idEvaluacion parámetro de entrada (id evaluacion).
     */
    public void setIdEvaluacion(int idEvaluacion) {
        this.idEvaluacion = idEvaluacion;
    }

    /**
     * Obtiene id seccion.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdSeccion() {
        return idSeccion;
    }

    /**
     * Asigna id seccion.
     * @param idSeccion parámetro de entrada (id seccion).
     */
    public void setIdSeccion(int idSeccion) {
        this.idSeccion = idSeccion;
    }

    /**
     * Obtiene titulo.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getTitulo() {
        return titulo;
    }

    /**
     * Asigna titulo.
     * @param titulo parámetro de entrada (titulo).
     */
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    /**
     * Obtiene fecha creacion.
     * @return resultado de tipo {@code LocalDate} producido por la operación.
     */
    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }

    /**
     * Asigna fecha creacion.
     * @param fechaCreacion parámetro de entrada (fecha creacion).
     */
    public void setFechaCreacion(LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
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
