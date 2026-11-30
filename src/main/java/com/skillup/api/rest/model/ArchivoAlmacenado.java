package com.skillup.api.rest.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

/**
 * Entidad JPA que mapea la tabla correspondiente a Archivo Almacenado en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Entity
@Table(name = "archivo_almacenado")
public class ArchivoAlmacenado {

    /** Campo que almacena id archivo (Long). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_archivo")
    private Long idArchivo;

    /** Campo que almacena nombre archivo (String). */
    @Column(name = "nombre_archivo", nullable = false, unique = true, length = 300)
    private String nombreArchivo;

    /** Campo que almacena content type (String). */
    @Column(name = "content_type", nullable = false, length = 150)
    private String contentType;

    /** Campo que almacena tamano (Long). */
    @Column(name = "tamano", nullable = false)
    private Long tamano;

    /** Campo que almacena datos (byte[]). */
    @Lob
    @Column(name = "datos", nullable = false, columnDefinition = "VARBINARY(MAX)")
    private byte[] datos;

    /** Campo que almacena fecha creacion (Date). */
    @Column(name = "fecha_creacion", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCreacion;

    /**
     * Crea una nueva instancia de {@link ArchivoAlmacenado} inicializando sus dependencias o atributos.
     */
    public ArchivoAlmacenado() {
    }

    /**
     * Obtiene id archivo.
     * @return resultado de tipo {@code Long} producido por la operación.
     */
    public Long getIdArchivo() {
        return idArchivo;
    }

    /**
     * Asigna id archivo.
     * @param idArchivo parámetro de entrada (id archivo).
     */
    public void setIdArchivo(Long idArchivo) {
        this.idArchivo = idArchivo;
    }

    /**
     * Obtiene nombre archivo.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getNombreArchivo() {
        return nombreArchivo;
    }

    /**
     * Asigna nombre archivo.
     * @param nombreArchivo parámetro de entrada (nombre archivo).
     */
    public void setNombreArchivo(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    /**
     * Obtiene content type.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getContentType() {
        return contentType;
    }

    /**
     * Asigna content type.
     * @param contentType parámetro de entrada (content type).
     */
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    /**
     * Obtiene tamano.
     * @return resultado de tipo {@code Long} producido por la operación.
     */
    public Long getTamano() {
        return tamano;
    }

    /**
     * Asigna tamano.
     * @param tamano parámetro de entrada (tamano).
     */
    public void setTamano(Long tamano) {
        this.tamano = tamano;
    }

    /**
     * Obtiene datos.
     * @return resultado de tipo {@code byte[]} producido por la operación.
     */
    public byte[] getDatos() {
        return datos;
    }

    /**
     * Asigna datos.
     * @param datos parámetro de entrada (datos).
     */
    public void setDatos(byte[] datos) {
        this.datos = datos;
    }

    /**
     * Obtiene fecha creacion.
     * @return resultado de tipo {@code Date} producido por la operación.
     */
    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    /**
     * Asigna fecha creacion.
     * @param fechaCreacion parámetro de entrada (fecha creacion).
     */
    public void setFechaCreacion(Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}
