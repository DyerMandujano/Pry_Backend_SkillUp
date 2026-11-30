package com.skillup.api.rest.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Entidad JPA que mapea la tabla correspondiente a Leccion en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
@Entity
@Table(name = "Leccion")
public class Leccion {
    /** Campo que almacena id leccion (int). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id_Leccion")
    private int idLeccion;

    /** Campo que almacena id seccion (int). */
    @Column(name = "Id_Seccion")
    private int idSeccion;

    /** Campo que almacena nombre leccion (String). */
    @Column(name = "Nombre_Leccion", length = 50)
    private String nombreLeccion;

    /** Campo que almacena duracion (int). */
    @Column(name = "Duracion")
    private int duracion;

    /** Campo que almacena orden leccion (int). */
    @Column(name = "Orden_Leccion")
    private int ordenLeccion;

    /** Campo que almacena estado (int). */
    @Column(name = "Estado")
    private int estado;
    
    /** Campo que almacena url video (String). */
    @Column(name = "url_video", length = 500)
    private String urlVideo;

    /** Campo que almacena url subtitulos (String). */
    @Column(name = "url_subtitulos", length = 500)
    private String urlSubtitulos;

    /** Campo que almacena transcripcion texto (String). */
    @Column(name = "transcripcion_texto", columnDefinition = "NVARCHAR(MAX)")
    private String transcripcionTexto;

    /** Campo que almacena materiales (List<Material>). */
    @JsonManagedReference
    @OneToMany(mappedBy = "leccion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Material> materiales;

    /**
     * Crea una nueva instancia de {@link Leccion} inicializando sus dependencias o atributos.
     */
    public Leccion() {
    }

    /**
     * Obtiene id leccion.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdLeccion() {
        return idLeccion;
    }

    /**
     * Asigna id leccion.
     * @param idLeccion parámetro de entrada (id leccion).
     */
    public void setIdLeccion(int idLeccion) {
        this.idLeccion = idLeccion;
    }

    /**
     * Obtiene id seccion.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdSeccion() {
        return idSeccion;
    }

    /**
     * Asigna id seccion.
     * @param idSeccion parámetro de entrada (id seccion).
     */
    public void setIdSeccion(int idSeccion) {
        this.idSeccion = idSeccion;
    }

    /**
     * Obtiene nombre leccion.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getNombreLeccion() {
        return nombreLeccion;
    }

    /**
     * Asigna nombre leccion.
     * @param nombreLeccion parámetro de entrada (nombre leccion).
     */
    public void setNombreLeccion(String nombreLeccion) {
        this.nombreLeccion = nombreLeccion;
    }

    /**
     * Obtiene duracion.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getDuracion() {
        return duracion;
    }

    /**
     * Asigna duracion.
     * @param duracion parámetro de entrada (duracion).
     */
    public void setDuracion(int duracion) {
        this.duracion = duracion;
    }

    /**
     * Obtiene orden leccion.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getOrdenLeccion() {
        return ordenLeccion;
    }

    /**
     * Asigna orden leccion.
     * @param ordenLeccion parámetro de entrada (orden leccion).
     */
    public void setOrdenLeccion(int ordenLeccion) {
        this.ordenLeccion = ordenLeccion;
    }

    /**
     * Obtiene estado.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getEstado() {
        return estado;
    }

    /**
     * Asigna estado.
     * @param estado parámetro de entrada (estado).
     */
    public void setEstado(int estado) {
        this.estado = estado;
    }

    /**
     * Obtiene url video.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getUrlVideo() {
        return urlVideo;
    }

    /**
     * Asigna url video.
     * @param urlVideo parámetro de entrada (url video).
     */
    public void setUrlVideo(String urlVideo) {
        this.urlVideo = urlVideo;
    }

    /**
     * Obtiene materiales.
     * @return resultado de tipo {@code List<Material>} producido por la operación.
     */
    public List<Material> getMateriales() {
        return materiales;
    }

    /**
     * Asigna materiales.
     * @param materiales parámetro de entrada (materiales).
     */
    public void setMateriales(List<Material> materiales) {
        this.materiales = materiales;
    }

    /**
     * Obtiene url subtitulos.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getUrlSubtitulos() {
        return urlSubtitulos;
    }

    /**
     * Asigna url subtitulos.
     * @param urlSubtitulos parámetro de entrada (url subtitulos).
     */
    public void setUrlSubtitulos(String urlSubtitulos) {
        this.urlSubtitulos = urlSubtitulos;
    }

    /**
     * Obtiene transcripcion texto.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getTranscripcionTexto() {
        return transcripcionTexto;
    }

    /**
     * Asigna transcripcion texto.
     * @param transcripcionTexto parámetro de entrada (transcripcion texto).
     */
    public void setTranscripcionTexto(String transcripcionTexto) {
        this.transcripcionTexto = transcripcionTexto;
    }

}
