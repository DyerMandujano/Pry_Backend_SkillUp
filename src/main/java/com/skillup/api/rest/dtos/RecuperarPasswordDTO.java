package com.skillup.api.rest.dtos;

import com.fasterxml.jackson.annotation.JsonAlias;

import lombok.Data;

/**
 * Objeto de transferencia de datos (DTO) para la comunicación de Recuperar Password DTO.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
public class RecuperarPasswordDTO {

    /** Campo que almacena identificador (String). */
    private String identificador;
    /** Campo que almacena nueva contrasenia (String). */
    private String nuevaContrasenia;
    /** Campo que almacena confirmar contrasenia (String). */
    private String confirmarContrasenia;
    /** Campo que almacena codigo sms (String). */
    private String codigoSms;

    /** Campo que almacena codigo otp (String). */
    @JsonAlias({"codigoOtp", "codigo_otp", "codigo"})
    private String codigoOtp;

    /**
     * Crea una nueva instancia de {@link RecuperarPasswordDTO} inicializando sus dependencias o atributos.
     */
    public RecuperarPasswordDTO() {
    }

    /**
     * Crea una nueva instancia de {@link RecuperarPasswordDTO} inicializando sus dependencias o atributos.
     * @param identificador valor de tipo {@code String} para inicializar identificador.
     * @param nuevaContrasenia valor de tipo {@code String} para inicializar nueva contrasenia.
     * @param confirmarContrasenia valor de tipo {@code String} para inicializar confirmar contrasenia.
     */
    public RecuperarPasswordDTO(String identificador, String nuevaContrasenia, String confirmarContrasenia) {
        this.identificador = identificador;
        this.nuevaContrasenia = nuevaContrasenia;
        this.confirmarContrasenia = confirmarContrasenia;
    }

    /**
     * Crea una nueva instancia de {@link RecuperarPasswordDTO} inicializando sus dependencias o atributos.
     * @param identificador valor de tipo {@code String} para inicializar identificador.
     * @param nuevaContrasenia valor de tipo {@code String} para inicializar nueva contrasenia.
     * @param confirmarContrasenia valor de tipo {@code String} para inicializar confirmar contrasenia.
     * @param codigoSms valor de tipo {@code String} para inicializar codigo sms.
     */
    public RecuperarPasswordDTO(String identificador, String nuevaContrasenia, String confirmarContrasenia, String codigoSms) {
        this.identificador = identificador;
        this.nuevaContrasenia = nuevaContrasenia;
        this.confirmarContrasenia = confirmarContrasenia;
        this.codigoSms = codigoSms;
    }

    /**
     * Obtiene identificador.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getIdentificador() {
        return identificador;
    }

    /**
     * Asigna identificador.
     * @param identificador parámetro de entrada (identificador).
     */
    public void setIdentificador(String identificador) {
        this.identificador = identificador;
    }

    /**
     * Obtiene nueva contrasenia.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getNuevaContrasenia() {
        return nuevaContrasenia;
    }

    /**
     * Asigna nueva contrasenia.
     * @param nuevaContrasenia parámetro de entrada (nueva contrasenia).
     */
    public void setNuevaContrasenia(String nuevaContrasenia) {
        this.nuevaContrasenia = nuevaContrasenia;
    }

    /**
     * Obtiene confirmar contrasenia.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getConfirmarContrasenia() {
        return confirmarContrasenia;
    }

    /**
     * Asigna confirmar contrasenia.
     * @param confirmarContrasenia parámetro de entrada (confirmar contrasenia).
     */
    public void setConfirmarContrasenia(String confirmarContrasenia) {
        this.confirmarContrasenia = confirmarContrasenia;
    }

    /**
     * Obtiene codigo sms.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getCodigoSms() {
        return codigoSms;
    }

    /**
     * Asigna codigo sms.
     * @param codigoSms parámetro de entrada (codigo sms).
     */
    public void setCodigoSms(String codigoSms) {
        this.codigoSms = codigoSms;
    }

    /**
     * Obtiene codigo otp.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getCodigoOtp() {
        return codigoOtp;
    }

    /**
     * Asigna codigo otp.
     * @param codigoOtp parámetro de entrada (codigo otp).
     */
    public void setCodigoOtp(String codigoOtp) {
        this.codigoOtp = codigoOtp;
    }

    /**
     * Obtiene codigo verificacion.
     * @return resultado de tipo {@code String} producido por la operación.
     */
    public String getCodigoVerificacion() {
        if (codigoOtp != null && !codigoOtp.trim().isEmpty()) {
            return codigoOtp;
        }
        return codigoSms;
    }
}
