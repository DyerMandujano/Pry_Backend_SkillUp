package com.skillup.api.rest.dtos;

import lombok.Data;

/**
 * Objeto de transferencia de datos (DTO) para la comunicación de Evaluacion Curso DTO.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
public class EvaluacionCursoDTO {

    /** Campo que almacena id pregunta (int). */
    private int idPregunta;
    /** Campo que almacena enunciado (String). */
    private String enunciado;

    /** Campo que almacena opcion1 (String). */
    private String opcion1;
    /** Campo que almacena opcion2 (String). */
    private String opcion2;
    /** Campo que almacena opcion3 (String). */
    private String opcion3;

    /** Campo que almacena id op1 (Integer). */
    private Integer idOp1;
    /** Campo que almacena id op2 (Integer). */
    private Integer idOp2;
    /** Campo que almacena id op3 (Integer). */
    private Integer idOp3;

    /**
     * Crea una nueva instancia de {@link EvaluacionCursoDTO} inicializando sus dependencias o atributos.
     */
    public EvaluacionCursoDTO() {
    }

    /**
     * Obtiene id pregunta.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdPregunta() {
        return idPregunta;
    }

    /**
     * Asigna id pregunta.
     * @param idPregunta parámetro de entrada (id pregunta).
     */
    public void setIdPregunta(int idPregunta) {
        this.idPregunta = idPregunta;
    }

    /**
     * Obtiene enunciado.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getEnunciado() {
        return enunciado;
    }

    /**
     * Asigna enunciado.
     * @param enunciado parámetro de entrada (enunciado).
     */
    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    /**
     * Obtiene opcion1.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getOpcion1() {
        return opcion1;
    }

    /**
     * Asigna opcion1.
     * @param opcion1 parámetro de entrada (opcion1).
     */
    public void setOpcion1(String opcion1) {
        this.opcion1 = opcion1;
    }

    /**
     * Obtiene opcion2.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getOpcion2() {
        return opcion2;
    }

    /**
     * Asigna opcion2.
     * @param opcion2 parámetro de entrada (opcion2).
     */
    public void setOpcion2(String opcion2) {
        this.opcion2 = opcion2;
    }

    /**
     * Obtiene opcion3.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getOpcion3() {
        return opcion3;
    }

    /**
     * Asigna opcion3.
     * @param opcion3 parámetro de entrada (opcion3).
     */
    public void setOpcion3(String opcion3) {
        this.opcion3 = opcion3;
    }

    /**
     * Obtiene id op1.
     * @return resultado de tipo {@code Integer} producido por la operación.
     */
    public Integer getIdOp1() {
        return idOp1;
    }

    /**
     * Asigna id op1.
     * @param idOp1 parámetro de entrada (id op1).
     */
    public void setIdOp1(Integer idOp1) {
        this.idOp1 = idOp1;
    }

    /**
     * Obtiene id op2.
     * @return resultado de tipo {@code Integer} producido por la operación.
     */
    public Integer getIdOp2() {
        return idOp2;
    }

    /**
     * Asigna id op2.
     * @param idOp2 parámetro de entrada (id op2).
     */
    public void setIdOp2(Integer idOp2) {
        this.idOp2 = idOp2;
    }

    /**
     * Obtiene id op3.
     * @return resultado de tipo {@code Integer} producido por la operación.
     */
    public Integer getIdOp3() {
        return idOp3;
    }

    /**
     * Asigna id op3.
     * @param idOp3 parámetro de entrada (id op3).
     */
    public void setIdOp3(Integer idOp3) {
        this.idOp3 = idOp3;
    }
}
