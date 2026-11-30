package com.skillup.api.rest.service;

import java.util.List;
// -----------------------------

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skillup.api.rest.model.Docente;
import com.skillup.api.rest.repository.DocenteRepository;
import com.skillup.api.rest.repository.PersonaRepository; // <-- Importar repo Persona
import com.skillup.api.rest.repository.UsuarioRepository; // <-- Importar repo Usuario

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

/**
 * Servicio de lógica de negocio encargado de gestionar las operaciones de Docente Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Service
public class DocenteService {

    /** Referencia configurada para docente repository. */
    @Autowired
    private DocenteRepository docenteRepository;
    
    // --- ¡AÑADE ESTAS INYECCIONES! ---
    @Autowired
    private PersonaRepository personaRepository;

    /** Referencia configurada para usuario repository. */
    @Autowired
    private UsuarioRepository usuarioRepository;
    // ------------------------------------

    @PersistenceContext
    private EntityManager entityManager;


    /**
     * Obtiene docente.
     * @param idDocente parámetro de entrada (id docente).
     * @return resultado de tipo {@code Docente} producido por la operación.
     */
    public Docente obtenerDocente(int idDocente) {
        Docente docente = entityManager.find(Docente.class, idDocente);
        
        if (docente == null) {
            /**
             * Runtime exception.
             * @param idDocente parámetro de entrada (id docente).
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Docente no encontrado con ID: " + idDocente);
        }
        return docente;
    }
    

    /**
     * Lista todos docentes.
     * @return resultado de tipo {@code List<Docente>} producido por la operación.
     */
    public List<Docente> listarTodosDocentes() {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery(
            "dbo.SP_ListarDocente", 
            Docente.class 
        );
        return query.getResultList();
    }

}