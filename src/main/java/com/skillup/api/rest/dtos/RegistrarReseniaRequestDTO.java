package com.skillup.api.rest.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Objeto de transferencia de datos (DTO) para la comunicación de Registrar Resenia Request DTO.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistrarReseniaRequestDTO {

    /** Campo que almacena id estudiante (Integer). */
    @NotNull(message = "El identificador del estudiante es obligatorio")
    private Integer idEstudiante;

    /** Campo que almacena calificacion (Integer). */
    @NotNull(message = "La calificación es obligatoria y debe ser de 1 a 5 estrellas")
    @Min(value = 1, message = "La calificación mínima es 1 estrella")
    @Max(value = 5, message = "La calificación máxima es 5 estrellas")
    private Integer calificacion;

    /** Campo que almacena comentario (String). */
    @NotBlank(message = "El comentario de la reseña es obligatorio")
    private String comentario;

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
}
