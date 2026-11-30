package com.skillup.api.rest.dtos;

import lombok.Data;

/**
 * Objeto de transferencia de datos (DTO) para la comunicación de Certificado Por Estudiante.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
public class CertificadoPorEstudiante {
    /** Campo que almacena id curso (int). */
    private int idCurso;
    /** Campo que almacena nombre curso (String). */
    private String nombreCurso;
    /** Campo que almacena duracion min (int). */
    private int duracionMin;
    /** Campo que almacena id estudiante (int). */
    private int idEstudiante;
    /** Campo que almacena codigo certificado (String). */
    private String codigoCertificado;
    /** Campo que almacena fecha emision (String). */
    private String fechaEmision;

    /**
     * Crea una nueva instancia de {@link CertificadoPorEstudiante} inicializando sus dependencias o atributos.
     */
    public CertificadoPorEstudiante() {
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
     * Obtiene duracion min.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getDuracionMin() {
        return duracionMin;
    }

    /**
     * Asigna duracion min.
     * @param duracionMin parámetro de entrada (duracion min).
     */
    public void setDuracionMin(int duracionMin) {
        this.duracionMin = duracionMin;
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
     * Obtiene codigo certificado.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getCodigoCertificado() {
        return codigoCertificado;
    }

    /**
     * Asigna codigo certificado.
     * @param codigoCertificado parámetro de entrada (codigo certificado).
     */
    public void setCodigoCertificado(String codigoCertificado) {
        this.codigoCertificado = codigoCertificado;
    }

    /**
     * Obtiene fecha emision.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getFechaEmision() {
        return fechaEmision;
    }

    /**
     * Asigna fecha emision.
     * @param fechaEmision parámetro de entrada (fecha emision).
     */
    public void setFechaEmision(String fechaEmision) {
        this.fechaEmision = fechaEmision;
    }
}
