package com.skillup.api.rest.dtos;

import java.util.List;
import lombok.Data;

/**
 * Objeto de transferencia de datos (DTO) para la comunicación de Evaluacion Submit DTO.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
public class EvaluacionSubmitDTO {
    /** Campo que almacena id estudiante (int). */
    private int idEstudiante;
    /** Campo que almacena id curso (Integer). */
    private Integer idCurso;
    /** Campo que almacena respuestas (List<RespuestaItemDTO>). */
    private List<RespuestaItemDTO> respuestas;

    /**
     * Crea una nueva instancia de {@link EvaluacionSubmitDTO} inicializando sus dependencias o atributos.
     */
    public EvaluacionSubmitDTO() {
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
     * Obtiene respuestas.
     * @return resultado de tipo {@code List<RespuestaItemDTO>} producido por la operación.
     */
    public List<RespuestaItemDTO> getRespuestas() {
        return respuestas;
    }

    /**
     * Asigna respuestas.
     * @param respuestas parámetro de entrada (respuestas).
     */
    public void setRespuestas(List<RespuestaItemDTO> respuestas) {
        this.respuestas = respuestas;
    }

    /**
     * Objeto de transferencia de datos (DTO) para la comunicación de Respuesta Item DTO.
     *
     * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
     */
    @Data
    public static class RespuestaItemDTO {
        private int idPregunta;
        private int idOpPregunta;

        /**
         * Respuesta item dto.
         * @return resultado de tipo {@code public} producido por la operación.
         */
        public RespuestaItemDTO() {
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
         * Obtiene id op pregunta.
         * @return resultado de tipo {@code int} producido por la operación.
         */
        public int getIdOpPregunta() {
            return idOpPregunta;
        }

        /**
         * Asigna id op pregunta.
         * @param idOpPregunta parámetro de entrada (id op pregunta).
         */
        public void setIdOpPregunta(int idOpPregunta) {
            this.idOpPregunta = idOpPregunta;
        }
    }
}
