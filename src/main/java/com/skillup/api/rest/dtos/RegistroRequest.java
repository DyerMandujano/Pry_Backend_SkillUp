package com.skillup.api.rest.dtos;

import com.skillup.api.rest.model.Docente;
import com.skillup.api.rest.model.Estudiante;
import com.skillup.api.rest.model.Persona;
import com.skillup.api.rest.model.Usuario;

import lombok.Data;

/**
 * Objeto de transferencia de datos (DTO) para la comunicación de Registro Request.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
public class RegistroRequest {

    /** Campo que almacena persona (Persona). */
    private Persona persona;
    /** Campo que almacena usuario (Usuario). */
    private Usuario usuario;
    
    // Uno de estos dos será 'null', dependiendo del rol
    private Estudiante estudiante; 
    /** Campo que almacena docente (Docente). */
    private Docente docente;

    /**
     * Crea una nueva instancia de {@link RegistroRequest} inicializando sus dependencias o atributos.
     */
    public RegistroRequest() {
    }

    /**
     * Crea una nueva instancia de {@link RegistroRequest} inicializando sus dependencias o atributos.
     * @param persona valor de tipo {@code Persona} para inicializar persona.
     * @param usuario valor de tipo {@code Usuario} para inicializar usuario.
     * @param estudiante valor de tipo {@code Estudiante} para inicializar estudiante.
     * @param docente valor de tipo {@code Docente} para inicializar docente.
     */
    public RegistroRequest(Persona persona, Usuario usuario, Estudiante estudiante, Docente docente) {
        this.persona = persona;
        this.usuario = usuario;
        this.estudiante = estudiante;
        this.docente = docente;
    }

    /**
     * Obtiene persona.
     * @return resultado de tipo {@code Persona} producido por la operación.
     */
    public Persona getPersona() {
        return persona;
    }

    /**
     * Asigna persona.
     * @param persona parámetro de entrada (persona).
     */
    public void setPersona(Persona persona) {
        this.persona = persona;
    }

    /**
     * Obtiene usuario.
     * @return resultado de tipo {@code Usuario} producido por la operación.
     */
    public Usuario getUsuario() {
        return usuario;
    }

    /**
     * Asigna usuario.
     * @param usuario parámetro de entrada (usuario).
     */
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    /**
     * Obtiene estudiante.
     * @return resultado de tipo {@code Estudiante} producido por la operación.
     */
    public Estudiante getEstudiante() {
        return estudiante;
    }

    /**
     * Asigna estudiante.
     * @param estudiante parámetro de entrada (estudiante).
     */
    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
    }

    /**
     * Obtiene docente.
     * @return resultado de tipo {@code Docente} producido por la operación.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * Asigna docente.
     * @param docente parámetro de entrada (docente).
     */
    public void setDocente(Docente docente) {
        this.docente = docente;
    }
}
