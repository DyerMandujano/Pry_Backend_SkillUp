package com.skillup.api.rest.dtos;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

/**
 * Objeto de transferencia de datos (DTO) para la comunicación de Matricula Seguimiento DTO.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
public class MatriculaSeguimientoDTO {

    /** Campo que almacena id matricula (int). */
    @JsonProperty("id_matricula")
    private int idMatricula;

    /** Campo que almacena id estudiante (int). */
    @JsonProperty("id_estudiante")
    private int idEstudiante;

    /** Campo que almacena estudiante nombre (String). */
    @JsonProperty("estudiante_nombre")
    private String estudianteNombre;

    /** Campo que almacena estudiante dni (String). */
    @JsonProperty("estudiante_dni")
    private String estudianteDni;

    /** Campo que almacena estudiante username (String). */
    @JsonProperty("estudiante_username")
    private String estudianteUsername;

    /** Campo que almacena id curso (int). */
    @JsonProperty("id_curso")
    private int idCurso;

    /** Campo que almacena nombre curso (String). */
    @JsonProperty("nombre_curso")
    private String nombreCurso;

    /** Campo que almacena fecha matricula (Date). */
    @JsonProperty("fecha_matricula")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private Date fechaMatricula;

    /** Campo que almacena estado (int). */
    private int estado;

    /** Campo que almacena estado descripcion (String). */
    @JsonProperty("estado_descripcion")
    private String estadoDescripcion;

    /** Campo que almacena porcentaje avance (int). */
    @JsonProperty("porcentaje_avance")
    private int porcentajeAvance;

    /**
     * Crea una nueva instancia de {@link MatriculaSeguimientoDTO} inicializando sus dependencias o atributos.
     */
    public MatriculaSeguimientoDTO() {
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
     * Obtiene estudiante nombre.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getEstudianteNombre() {
        return estudianteNombre;
    }

    /**
     * Asigna estudiante nombre.
     * @param estudianteNombre parámetro de entrada (estudiante nombre).
     */
    public void setEstudianteNombre(String estudianteNombre) {
        this.estudianteNombre = estudianteNombre;
    }

    /**
     * Obtiene estudiante dni.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getEstudianteDni() {
        return estudianteDni;
    }

    /**
     * Asigna estudiante dni.
     * @param estudianteDni parámetro de entrada (estudiante dni).
     */
    public void setEstudianteDni(String estudianteDni) {
        this.estudianteDni = estudianteDni;
    }

    /**
     * Obtiene estudiante username.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getEstudianteUsername() {
        return estudianteUsername;
    }

    /**
     * Asigna estudiante username.
     * @param estudianteUsername parámetro de entrada (estudiante username).
     */
    public void setEstudianteUsername(String estudianteUsername) {
        this.estudianteUsername = estudianteUsername;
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
     * Obtiene nombre curso.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getNombreCurso() {
        return nombreCurso;
    }

    /**
     * Asigna nombre curso.
     * @param nombreCurso parámetro de entrada (nombre curso).
     */
    public void setNombreCurso(String nombreCurso) {
        this.nombreCurso = nombreCurso;
    }

    /**
     * Obtiene fecha matricula.
     * @return resultado de tipo {@code Date} producido por la operación.
     */
    public Date getFechaMatricula() {
        return fechaMatricula;
    }

    /**
     * Asigna fecha matricula.
     * @param fechaMatricula parámetro de entrada (fecha matricula).
     */
    public void setFechaMatricula(Date fechaMatricula) {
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
     * Obtiene estado descripcion.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getEstadoDescripcion() {
        return estadoDescripcion;
    }

    /**
     * Asigna estado descripcion.
     * @param estadoDescripcion parámetro de entrada (estado descripcion).
     */
    public void setEstadoDescripcion(String estadoDescripcion) {
        this.estadoDescripcion = estadoDescripcion;
    }

    /**
     * Obtiene porcentaje avance.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getPorcentajeAvance() {
        return porcentajeAvance;
    }

    /**
     * Asigna porcentaje avance.
     * @param porcentajeAvance parámetro de entrada (porcentaje avance).
     */
    public void setPorcentajeAvance(int porcentajeAvance) {
        this.porcentajeAvance = porcentajeAvance;
    }
}
