package com.skillup.api.rest.dtos;

import lombok.Data;

/**
 * Objeto de transferencia de datos (DTO) para la comunicación de Evaluacion Estado DTO.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
public class EvaluacionEstadoDTO {
    /** Campo que almacena id seccion (int). */
    private int idSeccion;
    /** Campo que almacena id curso (int). */
    private int idCurso;
    /** Campo que almacena nombre curso (String). */
    private String nombreCurso;
    /** Campo que almacena total preguntas (int). */
    private int totalPreguntas;
    /** Campo que almacena intentos restantes (int). */
    private int intentosRestantes;
    /** Campo que almacena ya aprobado (boolean). */
    private boolean yaAprobado;
    /** Campo que almacena cuenta deshabilitada (boolean). */
    private boolean cuentaDeshabilitada;
    /** Campo que almacena mensaje (String). */
    private String mensaje;

    /**
     * Crea una nueva instancia de {@link EvaluacionEstadoDTO} inicializando sus dependencias o atributos.
     */
    public EvaluacionEstadoDTO() {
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
     * Obtiene total preguntas.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getTotalPreguntas() {
        return totalPreguntas;
    }

    /**
     * Asigna total preguntas.
     * @param totalPreguntas parámetro de entrada (total preguntas).
     */
    public void setTotalPreguntas(int totalPreguntas) {
        this.totalPreguntas = totalPreguntas;
    }

    /**
     * Obtiene intentos restantes.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIntentosRestantes() {
        return intentosRestantes;
    }

    /**
     * Asigna intentos restantes.
     * @param intentosRestantes parámetro de entrada (intentos restantes).
     */
    public void setIntentosRestantes(int intentosRestantes) {
        this.intentosRestantes = intentosRestantes;
    }

    /**
     * Verifica si ya aprobado.
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    public boolean isYaAprobado() {
        return yaAprobado;
    }

    /**
     * Asigna ya aprobado.
     * @param yaAprobado parámetro de entrada (ya aprobado).
     */
    public void setYaAprobado(boolean yaAprobado) {
        this.yaAprobado = yaAprobado;
    }

    /**
     * Verifica si cuenta deshabilitada.
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    public boolean isCuentaDeshabilitada() {
        return cuentaDeshabilitada;
    }

    /**
     * Asigna cuenta deshabilitada.
     * @param cuentaDeshabilitada parámetro de entrada (cuenta deshabilitada).
     */
    public void setCuentaDeshabilitada(boolean cuentaDeshabilitada) {
        this.cuentaDeshabilitada = cuentaDeshabilitada;
    }

    /**
     * Obtiene mensaje.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getMensaje() {
        return mensaje;
    }

    /**
     * Asigna mensaje.
     * @param mensaje parámetro de entrada (mensaje).
     */
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
