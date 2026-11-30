package com.skillup.api.rest.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Objeto de transferencia de datos (DTO) para la comunicación de Rechazo Pago Request DTO.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
public class RechazoPagoRequestDTO {

    /** Campo que almacena observacion (String). */
    @NotBlank(message = "El motivo u observación de rechazo es obligatorio")
    private String observacion;

    /**
     * Crea una nueva instancia de {@link RechazoPagoRequestDTO} inicializando sus dependencias o atributos.
     */
    public RechazoPagoRequestDTO() {
    }

    /**
     * Crea una nueva instancia de {@link RechazoPagoRequestDTO} inicializando sus dependencias o atributos.
     * @param observacion valor de tipo {@code String} para inicializar observacion.
     */
    public RechazoPagoRequestDTO(String observacion) {
        this.observacion = observacion;
    }

    /**
     * Obtiene observacion.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getObservacion() {
        return observacion;
    }

    /**
     * Asigna observacion.
     * @param observacion parámetro de entrada (observacion).
     */
    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}
