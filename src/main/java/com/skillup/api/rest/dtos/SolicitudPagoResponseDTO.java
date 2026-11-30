package com.skillup.api.rest.dtos;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

/**
 * Objeto de transferencia de datos (DTO) para la comunicación de Solicitud Pago Response DTO.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
public class SolicitudPagoResponseDTO {

    /** Campo que almacena id solicitud (int). */
    @JsonProperty("id_solicitud")
    private int idSolicitud;

    /** Campo que almacena id estudiante (int). */
    @JsonProperty("id_estudiante")
    private int idEstudiante;

    /** Campo que almacena id usuario (Integer). */
    @JsonProperty("id_usuario")
    private Integer idUsuario;

    /** Campo que almacena estudiante nombre (String). */
    private String estudianteNombre;
    /** Campo que almacena estudiante dni (String). */
    private String estudianteDni;
    /** Campo que almacena username (String). */
    private String username;

    /** Campo que almacena num operacion (String). */
    @JsonProperty("num_operacion")
    private String numOperacion;

    /** Campo que almacena monto (BigDecimal). */
    private BigDecimal monto;

    /** Campo que almacena metodo pago (String). */
    @JsonProperty("metodo_pago")
    private String metodoPago;

    /** Campo que almacena fecha subida (Date). */
    @JsonProperty("fecha_subida")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date fechaSubida;

    /** Campo que almacena fecha revision (Date). */
    @JsonProperty("fecha_revision")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date fechaRevision;

    /** Campo que almacena observacion (String). */
    private String observacion;

    /** Campo que almacena imagen comprobante (String). */
    @JsonProperty("imagen_comprobante")
    private String imagenComprobante;

    /** Campo que almacena estado (String). */
    private String estado;

    /**
     * Crea una nueva instancia de {@link SolicitudPagoResponseDTO} inicializando sus dependencias o atributos.
     */
    public SolicitudPagoResponseDTO() {
    }

    /**
     * Obtiene id solicitud.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdSolicitud() {
        return idSolicitud;
    }

    /**
     * Asigna id solicitud.
     * @param idSolicitud parámetro de entrada (id solicitud).
     */
    public void setIdSolicitud(int idSolicitud) {
        this.idSolicitud = idSolicitud;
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
     * Obtiene id usuario.
     * @return resultado de tipo {@code Integer} producido por la operación.
     */
    public Integer getIdUsuario() {
        return idUsuario;
    }

    /**
     * Asigna id usuario.
     * @param idUsuario parámetro de entrada (id usuario).
     */
    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    /**
     * Obtiene estudiante nombre.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getEstudianteNombre() {
        return estudianteNombre;
    }

    /**
     * Asigna estudiante nombre.
     * @param estudianteNombre parámetro de entrada (estudiante nombre).
     */
    public void setEstudianteNombre(String estudianteNombre) {
        this.estudianteNombre = estudianteNombre;
    }

    /**
     * Obtiene estudiante dni.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getEstudianteDni() {
        return estudianteDni;
    }

    /**
     * Asigna estudiante dni.
     * @param estudianteDni parámetro de entrada (estudiante dni).
     */
    public void setEstudianteDni(String estudianteDni) {
        this.estudianteDni = estudianteDni;
    }

    /**
     * Obtiene username.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Asigna username.
     * @param username parámetro de entrada (username).
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Obtiene num operacion.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getNumOperacion() {
        return numOperacion;
    }

    /**
     * Asigna num operacion.
     * @param numOperacion parámetro de entrada (num operacion).
     */
    public void setNumOperacion(String numOperacion) {
        this.numOperacion = numOperacion;
    }

    /**
     * Obtiene monto.
     * @return resultado de tipo {@code BigDecimal} producido por la operación.
     */
    public BigDecimal getMonto() {
        return monto;
    }

    /**
     * Asigna monto.
     * @param monto parámetro de entrada (monto).
     */
    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    /**
     * Obtiene metodo pago.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getMetodoPago() {
        return metodoPago;
    }

    /**
     * Asigna metodo pago.
     * @param metodoPago parámetro de entrada (metodo pago).
     */
    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    /**
     * Obtiene fecha subida.
     * @return resultado de tipo {@code Date} producido por la operación.
     */
    public Date getFechaSubida() {
        return fechaSubida;
    }

    /**
     * Asigna fecha subida.
     * @param fechaSubida parámetro de entrada (fecha subida).
     */
    public void setFechaSubida(Date fechaSubida) {
        this.fechaSubida = fechaSubida;
    }

    /**
     * Obtiene fecha revision.
     * @return resultado de tipo {@code Date} producido por la operación.
     */
    public Date getFechaRevision() {
        return fechaRevision;
    }

    /**
     * Asigna fecha revision.
     * @param fechaRevision parámetro de entrada (fecha revision).
     */
    public void setFechaRevision(Date fechaRevision) {
        this.fechaRevision = fechaRevision;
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

    /**
     * Obtiene imagen comprobante.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getImagenComprobante() {
        return imagenComprobante;
    }

    /**
     * Asigna imagen comprobante.
     * @param imagenComprobante parámetro de entrada (imagen comprobante).
     */
    public void setImagenComprobante(String imagenComprobante) {
        this.imagenComprobante = imagenComprobante;
    }

    /**
     * Obtiene estado.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getEstado() {
        return estado;
    }

    /**
     * Asigna estado.
     * @param estado parámetro de entrada (estado).
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }
}
