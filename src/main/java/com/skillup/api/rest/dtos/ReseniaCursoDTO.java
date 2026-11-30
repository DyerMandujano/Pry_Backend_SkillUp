package com.skillup.api.rest.dtos;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Objeto de transferencia de datos (DTO) para la comunicación de Resenia Curso DTO.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReseniaCursoDTO {
    /** Campo que almacena id resenia curso (Integer). */
    private Integer idReseniaCurso;
    /** Campo que almacena id curso (Integer). */
    private Integer idCurso;
    /** Campo que almacena id estudiante (Integer). */
    private Integer idEstudiante;
    /** Campo que almacena nombre estudiante (String). */
    private String nombreEstudiante;
    /** Campo que almacena calificacion (Integer). */
    private Integer calificacion;
    /** Campo que almacena comentario (String). */
    private String comentario;
    /** Campo que almacena fecha resenia (Date). */
    private Date fechaResenia;
    /** Campo que almacena estado (Integer). */
    private Integer estado;

    /**
     * Obtiene id resenia curso.
     * @return resultado de tipo {@code Integer} producido por la operación.
     */
    public Integer getIdReseniaCurso() {
        return idReseniaCurso;
    }

    /**
     * Asigna id resenia curso.
     * @param idReseniaCurso parámetro de entrada (id resenia curso).
     */
    public void setIdReseniaCurso(Integer idReseniaCurso) {
        this.idReseniaCurso = idReseniaCurso;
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
     * Obtiene id estudiante.
     * @return resultado de tipo {@code Integer} producido por la operación.
     */
    public Integer getIdEstudiante() {
        return idEstudiante;
    }

    /**
     * Asigna id estudiante.
     * @param idEstudiante parámetro de entrada (id estudiante).
     */
    public void setIdEstudiante(Integer idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    /**
     * Obtiene nombre estudiante.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getNombreEstudiante() {
        return nombreEstudiante;
    }

    /**
     * Asigna nombre estudiante.
     * @param nombreEstudiante parámetro de entrada (nombre estudiante).
     */
    public void setNombreEstudiante(String nombreEstudiante) {
        this.nombreEstudiante = nombreEstudiante;
    }

    /**
     * Obtiene calificacion.
     * @return resultado de tipo {@code Integer} producido por la operación.
     */
    public Integer getCalificacion() {
        return calificacion;
    }

    /**
     * Asigna calificacion.
     * @param calificacion parámetro de entrada (calificacion).
     */
    public void setCalificacion(Integer calificacion) {
        this.calificacion = calificacion;
    }

    /**
     * Obtiene comentario.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getComentario() {
        return comentario;
    }

    /**
     * Asigna comentario.
     * @param comentario parámetro de entrada (comentario).
     */
    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    /**
     * Obtiene fecha resenia.
     * @return resultado de tipo {@code Date} producido por la operación.
     */
    public Date getFechaResenia() {
        return fechaResenia;
    }

    /**
     * Asigna fecha resenia.
     * @param fechaResenia parámetro de entrada (fecha resenia).
     */
    public void setFechaResenia(Date fechaResenia) {
        this.fechaResenia = fechaResenia;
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
