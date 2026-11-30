package com.skillup.api.rest.dtos;

/**
 * Objeto de transferencia de datos (DTO) para la comunicación de Login Request.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
public class LoginRequest {
    
    /** Campo que almacena username (String). */
    private String username;
    /** Campo que almacena contrasenia (String). */
    private String contrasenia;

    /**
     * Crea una nueva instancia de {@link LoginRequest} inicializando sus dependencias o atributos.
     */
    public LoginRequest() {
    }

    /**
     * Crea una nueva instancia de {@link LoginRequest} inicializando sus dependencias o atributos.
     * @param username valor de tipo {@code String} para inicializar username.
     * @param contrasenia valor de tipo {@code String} para inicializar contrasenia.
     */
    public LoginRequest(String username, String contrasenia) {
        this.username = username;
        this.contrasenia = contrasenia;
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
     * Obtiene contrasenia.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getContrasenia() {
        return contrasenia;
    }

    /**
     * Asigna contrasenia.
     * @param contrasenia parámetro de entrada (contrasenia).
     */
    public void setContrasenia(String contrasenia) {
        this.contrasenia = contrasenia;
    }
}