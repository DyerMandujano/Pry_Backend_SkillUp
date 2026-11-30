package com.skillup.api.rest.service;

import org.springframework.stereotype.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

/**
 * Servicio de lógica de negocio encargado de gestionar las operaciones de Matricula Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Service
public class MatriculaService {
    /** Referencia configurada para entity manager. */
	@PersistenceContext
    private EntityManager entityManager;

    // 🔹 Insertar matrícula mediante SP_InsertMatricula
    public void insertarMatricula(int idEstudiante, int idCurso) {
        StoredProcedureQuery query =
                entityManager.createStoredProcedureQuery("SP_InsertMatricula");

        query.registerStoredProcedureParameter("id_estudiante", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("id_curso", Integer.class, jakarta.persistence.ParameterMode.IN);

        query.setParameter("id_estudiante", idEstudiante);
        query.setParameter("id_curso", idCurso);

        query.execute();
    }
}
