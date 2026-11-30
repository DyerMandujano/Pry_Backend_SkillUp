package com.skillup.api.rest.model;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonAlias;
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
import jakarta.persistence.Transient;

/**
 * Entidad JPA que mapea la tabla correspondiente a Persona en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Entity 
@Table(name = "Persona") 
public class Persona {

    /** Campo que almacena id persona (int). */
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    @Column(name = "Id_Persona")
    private int idPersona;
    
    /** Campo que almacena nombres (String). */
    @Column(name = "Nombres")
    private String nombres;
    
    /** Campo que almacena apellidos (String). */
    @Column(name = "Apellidos")
    private String apellidos;
    
    /** Campo que almacena dni (String). */
    @Column(name = "Dni")
    @JsonProperty("dni")
    private String dni;
    
    /** Campo que almacena fecha de nacimiento (Date). */
    @Column(name = "Fecha_de_nacimiento")
    @Temporal(TemporalType.DATE) 
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @JsonProperty("fecha_nacimiento")
    @JsonAlias({"fechaDeNacimiento", "fecha_nacimiento", "fechaNacimiento"})
    private Date fechaDeNacimiento;
    
    /** Campo que almacena genero (String). */
    @Column(name = "Genero")
    private String genero;
    
    /** Campo que almacena estado (int). */
    @Column(name = "Estado")
    private int estado;

    /** Campo que almacena celular (String). */
    @Column(name = "Celular")
    @JsonProperty("celular")
    private String celular;

    /** Campo que almacena celular verificado (Boolean). */
    @Column(name = "Celular_Verificado")
    @JsonProperty("celular_verificado")
    private Boolean celularVerificado;

    /** Campo que almacena correo recuperacion (String). */
    @Transient
    @JsonProperty("correo_recuperacion")
    @JsonAlias({"correoRecuperacion", "correo_recuperacion"})
    private String correoRecuperacion;

    /**
     * Crea una nueva instancia de {@link Persona} inicializando sus dependencias o atributos.
     */
    public Persona() {
    }

    /**
     * Crea una nueva instancia de {@link Persona} inicializando sus dependencias o atributos.
     * @param idPersona valor de tipo {@code int} para inicializar id persona.
     * @param nombres valor de tipo {@code String} para inicializar nombres.
     * @param apellidos valor de tipo {@code String} para inicializar apellidos.
     * @param dni valor de tipo {@code String} para inicializar dni.
     * @param fechaDeNacimiento valor de tipo {@code Date} para inicializar fecha de nacimiento.
     * @param genero valor de tipo {@code String} para inicializar genero.
     * @param estado valor de tipo {@code int} para inicializar estado.
     * @param celular valor de tipo {@code String} para inicializar celular.
     * @param celularVerificado valor de tipo {@code Boolean} para inicializar celular verificado.
     */
    public Persona(int idPersona, String nombres, String apellidos, String dni, Date fechaDeNacimiento, String genero, int estado, String celular, Boolean celularVerificado) {
        this.idPersona = idPersona;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.dni = dni;
        this.fechaDeNacimiento = fechaDeNacimiento;
        this.genero = genero;
        this.estado = estado;
        this.celular = celular;
        this.celularVerificado = celularVerificado;
    }

    /**
     * Obtiene id persona.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdPersona() {
        return idPersona;
    }

    /**
     * Asigna id persona.
     * @param idPersona parámetro de entrada (id persona).
     */
    public void setIdPersona(int idPersona) {
        this.idPersona = idPersona;
    }

    /**
     * Obtiene nombres.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getNombres() {
        return nombres;
    }

    /**
     * Asigna nombres.
     * @param nombres parámetro de entrada (nombres).
     */
    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    /**
     * Obtiene apellidos.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getApellidos() {
        return apellidos;
    }

    /**
     * Asigna apellidos.
     * @param apellidos parámetro de entrada (apellidos).
     */
    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    /**
     * Obtiene dni.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getDni() {
        return dni;
    }

    /**
     * Asigna dni.
     * @param dni parámetro de entrada (dni).
     */
    public void setDni(String dni) {
        this.dni = dni;
    }

    /**
     * Obtiene fecha de nacimiento.
     * @return resultado de tipo {@code Date} producido por la operación.
     */
    public Date getFechaDeNacimiento() {
        return fechaDeNacimiento;
    }

    /**
     * Asigna fecha de nacimiento.
     * @param fechaDeNacimiento parámetro de entrada (fecha de nacimiento).
     */
    public void setFechaDeNacimiento(Date fechaDeNacimiento) {
        this.fechaDeNacimiento = fechaDeNacimiento;
    }

    /**
     * Obtiene fecha de nacimiento string.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    @JsonProperty("fechaDeNacimiento")
    public String getFechaDeNacimientoString() {
        if (this.fechaDeNacimiento == null) return null;
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(this.fechaDeNacimiento);
    }

    /**
     * Obtiene genero.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getGenero() {
        return genero;
    }

    /**
     * Asigna genero.
     * @param genero parámetro de entrada (genero).
     */
    public void setGenero(String genero) {
        this.genero = genero;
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
     * Obtiene celular.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getCelular() {
        return celular;
    }

    /**
     * Asigna celular.
     * @param celular parámetro de entrada (celular).
     */
    public void setCelular(String celular) {
        this.celular = celular;
    }

    /**
     * Obtiene celular verificado.
     * @return resultado de tipo {@code Boolean} producido por la operación.
     */
    public Boolean getCelularVerificado() {
        return celularVerificado;
    }

    /**
     * Asigna celular verificado.
     * @param celularVerificado parámetro de entrada (celular verificado).
     */
    public void setCelularVerificado(Boolean celularVerificado) {
        this.celularVerificado = celularVerificado;
    }

    /**
     * Obtiene correo recuperacion.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getCorreoRecuperacion() {
        return correoRecuperacion;
    }

    /**
     * Asigna correo recuperacion.
     * @param correoRecuperacion parámetro de entrada (correo recuperacion).
     */
    public void setCorreoRecuperacion(String correoRecuperacion) {
        this.correoRecuperacion = correoRecuperacion;
    }
}
