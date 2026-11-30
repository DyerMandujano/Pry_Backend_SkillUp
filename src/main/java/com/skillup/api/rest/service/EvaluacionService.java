package com.skillup.api.rest.service;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skillup.api.rest.model.Evaluacion;
import com.skillup.api.rest.repository.EvaluacionRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

/**
 * Servicio de lógica de negocio encargado de gestionar las operaciones de Evaluacion Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Service
public class EvaluacionService {

    /** Referencia configurada para evaluacion repository. */
    @Autowired
    private EvaluacionRepository evaluacionRepository;
        
    /** Referencia configurada para entity manager. */
    @PersistenceContext
    private EntityManager entityManager;
 
    
    
    /**
     * Mostrar titulo evaluacion por seccion.
     * @param idSeccion parámetro de entrada (id seccion).
     * @return resultado de tipo {@code List<Evaluacion>} producido por la operación.
     */
    public List<Evaluacion> MostrarTituloEvaluacionPorSeccion(int idSeccion) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_MostrarTituloEval", Evaluacion.class);
        query.registerStoredProcedureParameter("id_seccion", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.setParameter("id_seccion", idSeccion);
        return query.getResultList();
    }
    

    

       
    

}

