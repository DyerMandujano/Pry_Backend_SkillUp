package com.skillup.api.rest.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Entidad JPA que mapea la tabla correspondiente a Seccion en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Entity
@Data
@Table(name = "Seccion")
public class Seccion {

    /** Campo que almacena id seccion (Integer). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id_Seccion")
    private Integer idSeccion;
	
    /** Campo que almacena id curso (Integer). */
    @Column(name = "Id_Curso")
    private Integer idCurso;

    /** Campo que almacena nombre seccion (String). */
    @Column(name = "Nombre_Seccion")
    private String nombreSeccion;

    /** Campo que almacena orden seccion (Integer). */
    @Column(name = "Orden_Seccion")
    private Integer ordenSeccion;

    /** Campo que almacena estado (Integer). */
    @Column(name = "Estado")
    private Integer estado;

    /**
     * Crea una nueva instancia de {@link Seccion} inicializando sus dependencias o atributos.
     */
    public Seccion() {
    }

    /**
     * Obtiene id seccion.
     * @return resultado de tipo {@code Integer} producido por la operación.
     */
    public Integer getIdSeccion() {
        return idSeccion;
    }

    /**
     * Asigna id seccion.
     * @param idSeccion parámetro de entrada (id seccion).
     */
    public void setIdSeccion(Integer idSeccion) {
        this.idSeccion = idSeccion;
    }

    /**
     * Obtiene id curso.
     * @return resultado de tipo {@code Integer} producido por la operación.
     */
    public Integer getIdCurso() {
        return idCurso;
    }

    /**
     * Asigna id curso.
     * @param idCurso parámetro de entrada (id curso).
     */
    public void setIdCurso(Integer idCurso) {
        this.idCurso = idCurso;
    }

    /**
     * Obtiene nombre seccion.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getNombreSeccion() {
        return nombreSeccion;
    }

    /**
     * Asigna nombre seccion.
     * @param nombreSeccion parámetro de entrada (nombre seccion).
     */
    public void setNombreSeccion(String nombreSeccion) {
        this.nombreSeccion = nombreSeccion;
    }

    /**
     * Obtiene orden seccion.
     * @return resultado de tipo {@code Integer} producido por la operación.
     */
    public Integer getOrdenSeccion() {
        return ordenSeccion;
    }

    /**
     * Asigna orden seccion.
     * @param ordenSeccion parámetro de entrada (orden seccion).
     */
    public void setOrdenSeccion(Integer ordenSeccion) {
        this.ordenSeccion = ordenSeccion;
    }

    /**
     * Obtiene estado.
     * @return resultado de tipo {@code Integer} producido por la operación.
     */
    public Integer getEstado() {
        return estado;
    }

    /**
     * Asigna estado.
     * @param estado parámetro de entrada (estado).
     */
    public void setEstado(Integer estado) {
        this.estado = estado;
    }
}
