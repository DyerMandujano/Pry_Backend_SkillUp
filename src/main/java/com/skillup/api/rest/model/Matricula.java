package com.skillup.api.rest.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Entidad JPA que mapea la tabla correspondiente a Matricula en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
@Entity
@Table(name = "Matricula")
public class Matricula {

    /** Campo que almacena id matricula (int). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id_Matricula")
    private int idMatricula;

    /** Campo que almacena id estudiante (int). */
    @Column(name = "Id_Estudiante")
    private int idEstudiante;

    /** Campo que almacena id curso (int). */
    @Column(name = "Id_Curso")
    private int idCurso;

    /** Campo que almacena fecha matricula (java.sql.Date). */
    @Column(name = "Fecha_Matricula")
    private java.sql.Date fechaMatricula;

    /** Campo que almacena estado (int). */
    @Column(name = "Estado")
    private int estado;

    /** Campo que almacena intentos examen (Integer). */
    @Column(name = "Intentos_Examen")
    private Integer intentosExamen;

    /**
     * Crea una nueva instancia de {@link Matricula} inicializando sus dependencias o atributos.
     */
    public Matricula() {
    }

    /**
     * Obtiene id matricula.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdMatricula() {
        return idMatricula;
    }

    /**
     * Asigna id matricula.
     * @param idMatricula parámetro de entrada (id matricula).
     */
    public void setIdMatricula(int idMatricula) {
        this.idMatricula = idMatricula;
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
     * Obtiene id curso.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdCurso() {
        return idCurso;
    }

    /**
     * Asigna id curso.
     * @param idCurso parámetro de entrada (id curso).
     */
    public void setIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }

    /**
     * Obtiene fecha matricula.
     * @return resultado de tipo {@code java.sql.Date} producido por la operación.
     */
    public java.sql.Date getFechaMatricula() {
        return fechaMatricula;
    }

    /**
     * Asigna fecha matricula.
     * @param fechaMatricula parámetro de entrada (fecha matricula).
     */
    public void setFechaMatricula(java.sql.Date fechaMatricula) {
        this.fechaMatricula = fechaMatricula;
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
     * Obtiene intentos examen.
     * @return resultado de tipo {@code Integer} producido por la operación.
     */
    public Integer getIntentosExamen() {
        return intentosExamen;
    }

    /**
     * Asigna intentos examen.
     * @param intentosExamen parámetro de entrada (intentos examen).
     */
    public void setIntentosExamen(Integer intentosExamen) {
        this.intentosExamen = intentosExamen;
    }
}
