package com.skillup.api.rest.service;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skillup.api.rest.config.ErrorSanitizer;
import com.skillup.api.rest.model.Persona;
import com.skillup.api.rest.repository.PersonaRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

/**
 * Servicio de lógica de negocio encargado de gestionar las operaciones de Usuario Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Service
public class UsuarioService {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(UsuarioService.class);

    //TODO RELACIONADO CON PERSONA USUARIO
    @Autowired
    private PersonaRepository personaRepository;

    /** Referencia configurada para password recovery service. */
    @Autowired(required = false)
    private PasswordRecoveryService passwordRecoveryService;

    /** Referencia configurada para entity manager. */
    @PersistenceContext
    private EntityManager entityManager;
    
   
    /**
     * CORRECCIÓN: Implementación manual con EntityManager para evitar fallos del SP.
     */
    public Persona obtenerPerfil(int idPersona) {
        // 1. Crear la llamada al SP (Asumiendo que el SP se llama dbo.SP_BuscarPersonaPorID)
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("dbo.SP_BuscarPersonaPorID", Persona.class);
        
        // 2. Registrar y pasar el parámetro
        query.registerStoredProcedureParameter("id", Integer.class, jakarta.persistence.ParameterMode.IN); 
        query.setParameter("id", idPersona);

        try {
            // 3. Ejecutar y obtener el resultado (que viene como una lista)
            @SuppressWarnings("unchecked")
            List<Persona> results = query.getResultList();
            
            if (results.isEmpty()) {
                /**
                 * Runtime exception.
                 * @param idPersona parámetro de entrada (id persona).
                 * @return resultado de tipo {@code throw new} producido por la operación.
                 */
                throw new RuntimeException("No se encontró el perfil para el ID " + idPersona);
            }
            // 4. Devolver el primer resultado de la lista
            Persona persona = results.get(0);
            if (passwordRecoveryService != null) {
                try {
                    passwordRecoveryService.obtenerCorreoRecuperacion(idPersona)
                            .ifPresent(persona::setCorreoRecuperacion);
                } catch (Exception e) {
                    log.warn("No se pudo leer el correo de recuperación para idPersona={}: {}", idPersona, e.getMessage());
                }
            }
            return persona;
        } catch (Exception e) {
            log.warn("Error al consultar perfil para idPersona={}: {}", idPersona, e.getMessage());
            throw new RuntimeException(ErrorSanitizer.sanitizar(e, "Error al buscar el perfil del usuario."));
        }
    }

    /**
     * Actualiza perfil.
     * @param idPersona parámetro de entrada (id persona).
     * @param datosNuevos parámetro de entrada (datos nuevos).
     */
    public void actualizarPerfil(int idPersona, Persona datosNuevos) {
        
        if (datosNuevos.getNombres() == null || datosNuevos.getNombres().trim().isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("El nombre no puede estar vacío");
        }

        if (datosNuevos.getApellidos() == null || datosNuevos.getApellidos().trim().isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Los apellidos son obligatorios y no pueden estar vacíos");
        }

        if (datosNuevos.getFechaDeNacimiento() != null) {
            LocalDate fechaNac = new java.sql.Date(datosNuevos.getFechaDeNacimiento().getTime()).toLocalDate();
            LocalDate hoy = LocalDate.now();
            if (fechaNac.isAfter(hoy) || Period.between(fechaNac, hoy).getYears() < 12) {
                /**
                 * Runtime exception.
                 * @param futura parámetro de entrada (futura).
                 * @return resultado de tipo {@code throw new} producido por la operación.
                 */
                throw new RuntimeException("La fecha de nacimiento no puede ser la fecha actual ni una fecha futura, y debe tener al menos 12 años de edad.");
            }
        }

        Persona actual = personaRepository.findById(idPersona).orElse(null);

        String dni = (datosNuevos.getDni() != null && !datosNuevos.getDni().trim().isEmpty())
                ? datosNuevos.getDni().trim()
                : null;

        if (dni == null && actual != null && actual.getDni() != null) {
            dni = actual.getDni().trim();
        }

        if (dni == null || dni.isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("El DNI es obligatorio y no puede estar vacío");
        }
        
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("dbo.SP_UpdatePersonaPorID");

        query.registerStoredProcedureParameter("id", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("nombres", String.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("apellidos", String.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("fecha_nac", Date.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("genero", String.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("estado", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("dni", String.class, jakarta.persistence.ParameterMode.IN);

        // H10: Preservar siempre el estado persistido en BD e ignorar el enviado por el cliente
        int estadoFinal = (actual != null) ? actual.getEstado() : 1;

        // 4. Asigna los valores
        query.setParameter("id", idPersona); 
        query.setParameter("nombres", datosNuevos.getNombres().trim()); 
        query.setParameter("apellidos", datosNuevos.getApellidos().trim()); 
        query.setParameter("fecha_nac", datosNuevos.getFechaDeNacimiento()); 
        query.setParameter("genero", datosNuevos.getGenero()); 
        query.setParameter("estado", estadoFinal); 
        query.setParameter("dni", dni); 

        if (passwordRecoveryService != null && datosNuevos.getCorreoRecuperacion() != null) {
            passwordRecoveryService.validarFormatoCorreo(datosNuevos.getCorreoRecuperacion());
        }

        try {
            query.execute();
        } catch (Exception e) {
            String err = e.getMessage() != null ? e.getMessage() : "";
            Throwable t = e.getCause();
            while (t != null) {
                err += " " + t.getMessage();
                t = t.getCause();
            }
            if (err.contains("CK_Persona_FechaNacimiento")) {
                /**
                 * Runtime exception.
                 * @param futura parámetro de entrada (futura).
                 * @return resultado de tipo {@code throw new} producido por la operación.
                 */
                throw new RuntimeException("La fecha de nacimiento no puede ser la fecha actual ni una fecha futura, y debe tener al menos 12 años de edad.");
            }
            if (err.contains("CK_Persona_NoVacio")) {
                /**
                 * Runtime exception.
                 * @return resultado de tipo {@code throw new} producido por la operación.
                 */
                throw new RuntimeException("Los nombres y apellidos son obligatorios y no pueden estar vacíos.");
            }
            log.error("Error al actualizar perfil para idPersona={}: {}", idPersona, err);
            throw new RuntimeException(ErrorSanitizer.sanitizar(e, "No se pudo actualizar el perfil. Verifique los datos ingresados."));
        }

        if (passwordRecoveryService != null && datosNuevos.getCorreoRecuperacion() != null) {
            passwordRecoveryService.guardarCorreoRecuperacion(idPersona, datosNuevos.getCorreoRecuperacion());
        }
    }
    
    /**
     * Lista todas las personas.
     * @return resultado de tipo {@code List<Persona>} producido por la operación.
     */
    public List<Persona> listarTodasLasPersonas() {
        
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery(
            "dbo.SP_ListarPersonas", 
            Persona.class  
        );
        return query.getResultList();
    }
}
