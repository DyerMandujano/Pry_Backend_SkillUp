package com.skillup.api.rest.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad JPA que mapea la tabla correspondiente a Certificado en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Entity
@Table(name = "Certificado")
public class Certificado {

    /** Campo que almacena id certificado (int). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id_Certificado")
    private int idCertificado;

    /** Campo que almacena id matricula (int). */
    @Column(name = "Id_Matricula")
    private int idMatricula;

    /** Campo que almacena mensaje (String). */
    @Column(name = "Mensaje")
    private String mensaje;

    /** Campo que almacena codigo certificado (String). */
    @Column(name = "Codigo_Certificado")
    private String codigoCertificado;

    /** Campo que almacena fecha emision (LocalDate). */
    @Column(name = "Fecha_Emision")
    private LocalDate fechaEmision;

    /**
     * Crea una nueva instancia de {@link Certificado} inicializando sus dependencias o atributos.
     */
    public Certificado() {
    }

    /**
     * Crea una nueva instancia de {@link Certificado} inicializando sus dependencias o atributos.
     * @param idCertificado valor de tipo {@code int} para inicializar id certificado.
     * @param idMatricula valor de tipo {@code int} para inicializar id matricula.
     * @param mensaje valor de tipo {@code String} para inicializar mensaje.
     * @param codigoCertificado valor de tipo {@code String} para inicializar codigo certificado.
     * @param fechaEmision valor de tipo {@code LocalDate} para inicializar fecha emision.
     */
    public Certificado(int idCertificado, int idMatricula, String mensaje, String codigoCertificado, LocalDate fechaEmision) {
        this.idCertificado = idCertificado;
        this.idMatricula = idMatricula;
        this.mensaje = mensaje;
        this.codigoCertificado = codigoCertificado;
        this.fechaEmision = fechaEmision;
    }

    /**
     * Obtiene id certificado.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdCertificado() {
        return idCertificado;
    }

    /**
     * Asigna id certificado.
     * @param idCertificado parámetro de entrada (id certificado).
     */
    public void setIdCertificado(int idCertificado) {
        this.idCertificado = idCertificado;
    }

    /**
     * Obtiene id matricula.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdMatricula() {
        return idMatricula;
    }

    /**
     * Asigna id matricula.
     * @param idMatricula parámetro de entrada (id matricula).
     */
    public void setIdMatricula(int idMatricula) {
        this.idMatricula = idMatricula;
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
     * @return resultado de tipo {@code LocalDate} producido por la operación.
     */
    public LocalDate getFechaEmision() {
        return fechaEmision;
    }

    /**
     * Asigna fecha emision.
     * @param fechaEmision parámetro de entrada (fecha emision).
     */
    public void setFechaEmision(LocalDate fechaEmision) {
        this.fechaEmision = fechaEmision;
    }
}
