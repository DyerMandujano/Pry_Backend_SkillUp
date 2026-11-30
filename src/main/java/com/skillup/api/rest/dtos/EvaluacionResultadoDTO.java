package com.skillup.api.rest.dtos;

import java.util.List;
import lombok.Data;

/**
 * Objeto de transferencia de datos (DTO) para la comunicación de Evaluacion Resultado DTO.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
public class EvaluacionResultadoDTO {
    /** Campo que almacena total preguntas (int). */
    private int totalPreguntas;
    /** Campo que almacena correctas (int). */
    private int correctas;
    /** Campo que almacena incorrectas (int). */
    private int incorrectas;
    /** Campo que almacena contador (String). */
    private String contador;
    /** Campo que almacena puntaje total (int). */
    private int puntajeTotal;
    /** Campo que almacena puntaje maximo (int). */
    private int puntajeMaximo;
    /** Campo que almacena aprobado (boolean). */
    private boolean aprobado;
    /** Campo que almacena intentos restantes (int). */
    private int intentosRestantes;
    /** Campo que almacena cuenta deshabilitada (boolean). */
    private boolean cuentaDeshabilitada;
    /** Campo que almacena mensaje (String). */
    private String mensaje;
    /** Campo que almacena detalles (List<DetallePreguntaDTO>). */
    private List<DetallePreguntaDTO> detalles;

    /**
     * Crea una nueva instancia de {@link EvaluacionResultadoDTO} inicializando sus dependencias o atributos.
     */
    public EvaluacionResultadoDTO() {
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
     * Obtiene correctas.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getCorrectas() {
        return correctas;
    }

    /**
     * Asigna correctas.
     * @param correctas parámetro de entrada (correctas).
     */
    public void setCorrectas(int correctas) {
        this.correctas = correctas;
    }

    /**
     * Obtiene incorrectas.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIncorrectas() {
        return incorrectas;
    }

    /**
     * Asigna incorrectas.
     * @param incorrectas parámetro de entrada (incorrectas).
     */
    public void setIncorrectas(int incorrectas) {
        this.incorrectas = incorrectas;
    }

    /**
     * Obtiene contador.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getContador() {
        return contador;
    }

    /**
     * Asigna contador.
     * @param contador parámetro de entrada (contador).
     */
    public void setContador(String contador) {
        this.contador = contador;
    }

    /**
     * Obtiene puntaje total.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getPuntajeTotal() {
        return puntajeTotal;
    }

    /**
     * Asigna puntaje total.
     * @param puntajeTotal parámetro de entrada (puntaje total).
     */
    public void setPuntajeTotal(int puntajeTotal) {
        this.puntajeTotal = puntajeTotal;
    }

    /**
     * Obtiene puntaje maximo.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getPuntajeMaximo() {
        return puntajeMaximo;
    }

    /**
     * Asigna puntaje maximo.
     * @param puntajeMaximo parámetro de entrada (puntaje maximo).
     */
    public void setPuntajeMaximo(int puntajeMaximo) {
        this.puntajeMaximo = puntajeMaximo;
    }

    /**
     * Verifica si aprobado.
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    public boolean isAprobado() {
        return aprobado;
    }

    /**
     * Asigna aprobado.
     * @param aprobado parámetro de entrada (aprobado).
     */
    public void setAprobado(boolean aprobado) {
        this.aprobado = aprobado;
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

    /**
     * Obtiene detalles.
     * @return resultado de tipo {@code List<DetallePreguntaDTO>} producido por la operación.
     */
    public List<DetallePreguntaDTO> getDetalles() {
        return detalles;
    }

    /**
     * Asigna detalles.
     * @param detalles parámetro de entrada (detalles).
     */
    public void setDetalles(List<DetallePreguntaDTO> detalles) {
        this.detalles = detalles;
    }

    /**
     * Objeto de transferencia de datos (DTO) para la comunicación de Detalle Pregunta DTO.
     *
     * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
     */
    @Data
    public static class DetallePreguntaDTO {
        private int idPregunta;
        private int idOpSeleccionada;
        private boolean esCorrecta;
        private Integer idOpCorrecta;

        /**
         * Detalle pregunta dto.
         * @return resultado de tipo {@code public} producido por la operación.
         */
        public DetallePreguntaDTO() {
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
         * Obtiene id op seleccionada.
         * @return resultado de tipo {@code int} producido por la operación.
         */
        public int getIdOpSeleccionada() {
            return idOpSeleccionada;
        }

        /**
         * Asigna id op seleccionada.
         * @param idOpSeleccionada parámetro de entrada (id op seleccionada).
         */
        public void setIdOpSeleccionada(int idOpSeleccionada) {
            this.idOpSeleccionada = idOpSeleccionada;
        }

        /**
         * Verifica si es correcta.
         * @return resultado de tipo {@code boolean} producido por la operación.
         */
        public boolean isEsCorrecta() {
            return esCorrecta;
        }

        /**
         * Asigna es correcta.
         * @param esCorrecta parámetro de entrada (Verifica si es correcta).
         */
        public void setEsCorrecta(boolean esCorrecta) {
            this.esCorrecta = esCorrecta;
        }

        /**
         * Obtiene id op correcta.
         * @return resultado de tipo {@code Integer} producido por la operación.
         */
        public Integer getIdOpCorrecta() {
            return idOpCorrecta;
        }

        /**
         * Asigna id op correcta.
         * @param idOpCorrecta parámetro de entrada (id op correcta).
         */
        public void setIdOpCorrecta(Integer idOpCorrecta) {
            this.idOpCorrecta = idOpCorrecta;
        }
    }
}
