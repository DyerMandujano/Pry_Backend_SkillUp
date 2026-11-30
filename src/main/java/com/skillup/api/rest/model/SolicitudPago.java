package com.skillup.api.rest.model;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad JPA que mapea la tabla correspondiente a Solicitud Pago en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
@NoArgsConstructor
@Entity
@Table(name = "Solicitud_Pago")
public class SolicitudPago {

    /** Campo que almacena id solicitud (int). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id_Solicitud")
    private int idSolicitud;

    /** Campo que almacena id estudiante (int). */
    @Column(name = "Id_Estudiante")
    @JsonProperty("id_estudiante")
    private int idEstudiante;

    /** Campo que almacena id usuario (Integer). */
    @Column(name = "Id_Usuario")
    @JsonProperty("id_usuario")
    private Integer idUsuario;

    /** Campo que almacena num operacion (String). */
    @Column(name = "Num_Operacion")
    @JsonProperty("num_operacion")
    private String numOperacion;

    /** Campo que almacena monto (BigDecimal). */
    @Column(name = "Monto")
    private BigDecimal monto;

    /** Campo que almacena metodo pago (String). */
    @Column(name = "Metodo_Pago")
    @JsonProperty("metodo_pago")
    private String metodoPago;

    /** Campo que almacena fecha subida (Date). */
    @Column(name = "Fecha_Subida")
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonProperty("fecha_subida")
    private Date fechaSubida;

    /** Campo que almacena fecha revision (Date). */
    @Column(name = "Fecha_Revision")
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonProperty("fecha_revision")
    private Date fechaRevision;

    /** Campo que almacena observacion (String). */
    @Column(name = "Observacion")
    private String observacion;

    /** Campo que almacena imagen comprobante (String). */
    @Column(name = "Imagen_Comprobante")
    @JsonProperty("imagen_comprobante")
    private String imagenComprobante;

    /** Campo que almacena estado (String). */
    @Column(name = "Estado")
    private String estado;

    public int getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(int idSolicitud) { this.idSolicitud = idSolicitud; }

    public int getIdEstudiante() { return idEstudiante; }
    public void setIdEstudiante(int idEstudiante) { this.idEstudiante = idEstudiante; }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }

    public String getNumOperacion() { return numOperacion; }
    public void setNumOperacion(String numOperacion) { this.numOperacion = numOperacion; }

    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public Date getFechaSubida() { return fechaSubida; }
    public void setFechaSubida(Date fechaSubida) { this.fechaSubida = fechaSubida; }

    public Date getFechaRevision() { return fechaRevision; }
    public void setFechaRevision(Date fechaRevision) { this.fechaRevision = fechaRevision; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public String getImagenComprobante() { return imagenComprobante; }
    public void setImagenComprobante(String imagenComprobante) { this.imagenComprobante = imagenComprobante; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
