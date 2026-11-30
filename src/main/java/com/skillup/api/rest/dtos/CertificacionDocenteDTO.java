package com.skillup.api.rest.dtos;

import lombok.Data;

/**
 * Objeto de transferencia de datos (DTO) para la comunicación de Certificacion Docente DTO.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
public class CertificacionDocenteDTO {
    /** Campo que almacena docente (String). */
    private String docente;
    /** Campo que almacena id curso (Integer). */
    private Integer idCurso;
    /** Campo que almacena nombre curso (String). */
    private String nombreCurso;
    /** Campo que almacena nivel (String). */
    private String nivel;
    /** Campo que almacena estudiante (String). */
    private String estudiante;
    /** Campo que almacena codigo certificado (String). */
    private String codigoCertificado;
    /** Campo que almacena fecha emision (String). */
    private String fechaEmision;

    /**
     * Crea una nueva instancia de {@link CertificacionDocenteDTO} inicializando sus dependencias o atributos.
     */
    public CertificacionDocenteDTO() {
    }

    /**
     * Obtiene docente.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getDocente() {
        return docente;
    }

    /**
     * Asigna docente.
     * @param docente parámetro de entrada (docente).
     */
    public void setDocente(String docente) {
        this.docente = docente;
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
     * Obtiene nivel.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getNivel() {
        return nivel;
    }

    /**
     * Asigna nivel.
     * @param nivel parámetro de entrada (nivel).
     */
    public void setNivel(String nivel) {
        this.nivel = nivel;
    }

    /**
     * Obtiene estudiante.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getEstudiante() {
        return estudiante;
    }

    /**
     * Asigna estudiante.
     * @param estudiante parámetro de entrada (estudiante).
     */
    public void setEstudiante(String estudiante) {
        this.estudiante = estudiante;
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
