package com.skillup.api.rest.model;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Entidad JPA que mapea la tabla correspondiente a Material en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
@Entity
@Table(name = "Material")
public class Material {
    /** Campo que almacena id material (int). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id_Material")
    private int idMaterial;
    
    /** Campo que almacena url material (String). */
    @Column(name = "Url_Material", length = 500)
    private String urlMaterial;
    
    /** Campo que almacena nombre archivo (String). */
    @Column(name = "Nombre_Archivo", length = 200)
    private String nombreArchivo;
    
    /** Campo que almacena leccion (Leccion). */
    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "Id_Leccion")
    private Leccion leccion;

    /**
     * Crea una nueva instancia de {@link Material} inicializando sus dependencias o atributos.
     */
    public Material() {
    }

    /**
     * Obtiene id material.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdMaterial() {
        return idMaterial;
    }

    /**
     * Asigna id material.
     * @param idMaterial parámetro de entrada (id material).
     */
    public void setIdMaterial(int idMaterial) {
        this.idMaterial = idMaterial;
    }

    /**
     * Obtiene url material.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getUrlMaterial() {
        return urlMaterial;
    }

    /**
     * Asigna url material.
     * @param urlMaterial parámetro de entrada (url material).
     */
    public void setUrlMaterial(String urlMaterial) {
        this.urlMaterial = urlMaterial;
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
     * Obtiene leccion.
     * @return resultado de tipo {@code Leccion} producido por la operación.
     */
    public Leccion getLeccion() {
        return leccion;
    }

    /**
     * Asigna leccion.
     * @param leccion parámetro de entrada (leccion).
     */
    public void setLeccion(Leccion leccion) {
        this.leccion = leccion;
    }
}
