package com.skillup.api.rest.model;

import lombok.Data;

/**
 * Entidad JPA que mapea la tabla correspondiente a Docente C en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
public class DocenteC {

    /** Campo que almacena id docente (int). */
    private int idDocente;
    /** Campo que almacena nombres (String). */
    private String nombres;

    /**
     * Crea una nueva instancia de {@link DocenteC} inicializando sus dependencias o atributos.
     */
    public DocenteC() {
    }

    /**
     * Obtiene id docente.
     * @return resultado de tipo {@code int} producido por la operación.
     */
    public int getIdDocente() {
        return idDocente;
    }

    /**
     * Asigna id docente.
     * @param idDocente parámetro de entrada (id docente).
     */
    public void setIdDocente(int idDocente) {
        this.idDocente = idDocente;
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
}
