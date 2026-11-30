package com.skillup.api.rest.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

/**
 * Entidad JPA que mapea la tabla correspondiente a Respuesta Estudiante en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Entity
@Table(name = "Respuesta_Estudiante")
public class RespuestaEstudiante {

    /** Campo que almacena id resp estudiante (int). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id_Resp_Estudiante")
    private int idRespEstudiante;

    /** Campo que almacena estudiante (Estudiante). */
    @ManyToOne
    @JoinColumn(name = "Id_Estudiante", nullable = false)
    private Estudiante estudiante;

    /** Campo que almacena opcion pregunta (OpcionPregunta). */
    @ManyToOne
    @JoinColumn(name = "Id_Op_Pregunta", nullable = false)
    private OpcionPregunta opcionPregunta;

    /** Campo que almacena texto respuesta (String). */
    @Column(name = "Texto_Respuesta")
    private String textoRespuesta;

    /** Campo que almacena puntaje (int). */
    @Column(name = "Puntaje", nullable = false)
    private int puntaje;

    /** Campo que almacena fec respuesta (Date). */
    @Column(name = "Fec_Respuesta", nullable = false)
    @Temporal(TemporalType.DATE)
    private Date fecRespuesta;

    /** Campo que almacena estado (int). */
    @Column(name = "Estado", nullable = false)
    private int estado;

    // Getters y Setters
    public int getIdRespEstudiante() {
        return idRespEstudiante;
    }

    /**
     * Asigna id resp estudiante.
     * @param idRespEstudiante parámetro de entrada (id resp estudiante).
     */
    public void setIdRespEstudiante(int idRespEstudiante) {
        this.idRespEstudiante = idRespEstudiante;
    }

    /**
     * Obtiene estudiante.
     * @return resultado de tipo {@code Estudiante} producido por la operación.
     */
    public Estudiante getEstudiante() {
        return estudiante;
    }

    /**
     * Asigna estudiante.
     * @param estudiante parámetro de entrada (estudiante).
     */
    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
    }

    /**
     * Obtiene opcion pregunta.
     * @return resultado de tipo {@code OpcionPregunta} producido por la operación.
     */
    public OpcionPregunta getOpcionPregunta() {
        return opcionPregunta;
    }

    /**
     * Asigna opcion pregunta.
     * @param opcionPregunta parámetro de entrada (opcion pregunta).
     */
    public void setOpcionPregunta(OpcionPregunta opcionPregunta) {
        this.opcionPregunta = opcionPregunta;
    }

    /**
     * Obtiene texto respuesta.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getTextoRespuesta() {
        return textoRespuesta;
    }

    /**
     * Asigna texto respuesta.
     * @param textoRespuesta parámetro de entrada (texto respuesta).
     */
    public void setTextoRespuesta(String textoRespuesta) {
        this.textoRespuesta = textoRespuesta;
    }

    /**
     * Obtiene puntaje.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getPuntaje() {
        return puntaje;
    }

    /**
     * Asigna puntaje.
     * @param puntaje parámetro de entrada (puntaje).
     */
    public void setPuntaje(int puntaje) {
        this.puntaje = puntaje;
    }

    /**
     * Obtiene fec respuesta.
     * @return resultado de tipo {@code Date} producido por la operación.
     */
    public Date getFecRespuesta() {
        return fecRespuesta;
    }

    /**
     * Asigna fec respuesta.
     * @param fecRespuesta parámetro de entrada (fec respuesta).
     */
    public void setFecRespuesta(Date fecRespuesta) {
        this.fecRespuesta = fecRespuesta;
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
