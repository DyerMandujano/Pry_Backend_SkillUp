package com.skillup.api.rest.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Servicio de lógica de negocio encargado de gestionar las operaciones de Docente Dashboard Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Service
public class DocenteDashboardService {

    /** Referencia configurada para entity manager. */
    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Obtiene certificados por curso.
     * @param idDocente parámetro de entrada (id docente).
     * @return resultado de tipo {@code List<Map<String, Object>>} producido por la operación.
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getCertificadosPorCurso(int idDocente) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_Dashboard_CertificadosPorCurso");
        // Registrar el parámetro de forma explícita
        query.registerStoredProcedureParameter("idDocente", Integer.class, ParameterMode.IN);
        query.setParameter("idDocente", idDocente);
        return query.getResultList();
    }

    /**
     * Obtiene ranking cursos.
     * @param idDocente parámetro de entrada (id docente).
     * @return resultado de tipo {@code List<Map<String, Object>>} producido por la operación.
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getRankingCursos(int idDocente) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_Dashboard_RankingCursos");
        query.registerStoredProcedureParameter("idDocente", Integer.class, ParameterMode.IN);
        query.setParameter("idDocente", idDocente);
        return query.getResultList();
    }

    /**
     * Obtiene tendencia certificados.
     * @param idDocente parámetro de entrada (id docente).
     * @return resultado de tipo {@code List<Map<String, Object>>} producido por la operación.
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getTendenciaCertificados(int idDocente) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_Dashboard_TendenciaCertificados");
        query.registerStoredProcedureParameter("idDocente", Integer.class, ParameterMode.IN);
        query.setParameter("idDocente", idDocente);
        return query.getResultList();
    }

    /**
     * Obtiene tendencia matriculas.
     * @param idDocente parámetro de entrada (id docente).
     * @return resultado de tipo {@code List<Map<String, Object>>} producido por la operación.
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getTendenciaMatriculas(int idDocente) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_Dashboard_TendenciaMatriculas");
        query.registerStoredProcedureParameter("idDocente", Integer.class, ParameterMode.IN);
        query.setParameter("idDocente", idDocente);
        return query.getResultList();
    }

    /**
     * Obtiene estudiantes por curso.
     * @param idDocente parámetro de entrada (id docente).
     * @return resultado de tipo {@code List<Map<String, Object>>} producido por la operación.
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getEstudiantesPorCurso(int idDocente) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_Dashboard_EstudiantesPorCurso");
        query.registerStoredProcedureParameter("idDocente", Integer.class, ParameterMode.IN);
        query.setParameter("idDocente", idDocente);
        return query.getResultList();
    }
}