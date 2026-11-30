package com.skillup.api.rest.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skillup.api.rest.model.Seccion;
import com.skillup.api.rest.repository.SeccionRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

/**
 * Servicio de lógica de negocio encargado de gestionar las operaciones de Seccion Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Service
public class SeccionService {
	
	
    /** Referencia configurada para seccion repository. */
	@Autowired
    private SeccionRepository seccionRepository;

    /** Referencia configurada para entity manager. */
    @PersistenceContext
    private EntityManager entityManager;
    
    /**
     * Lista secciones por curso.
     * @param idCurso parámetro de entrada (id curso).
     * @return resultado de tipo {@code List<Seccion>} producido por la operación.
     */
    public List<Seccion> listarSeccionesPorCurso(int idCurso) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_ListarSeccionesporCurso", Seccion.class);
        query.registerStoredProcedureParameter("idCurso", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.setParameter("idCurso", idCurso);
        return query.getResultList();
    }
    
    /**
     * Lista secciones activas por curso.
     * @param idCurso parámetro de entrada (id curso).
     * @return resultado de tipo {@code List<Seccion>} producido por la operación.
     */
    public List<Seccion> listarSeccionesActivasPorCurso(int idCurso) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_ListarSeccionesActivasporCurso", Seccion.class);
        query.registerStoredProcedureParameter("idCurso", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.setParameter("idCurso", idCurso);
        return query.getResultList();
    }
    
    /**
     * Obtiene seccion por id.
     * @param id parámetro de entrada (id).
     * @return resultado de tipo {@code Seccion} producido por la operación.
     */
    public Seccion obtenerSeccionPorId(int id) {
        return seccionRepository.findById(id).orElse(null);
    }
	
	/**
	 * Inserta seccion.
	 * @param seccion parámetro de entrada (seccion).
	 */
	public void insertarSeccion(Seccion seccion) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_InsertSeccion");

        query.registerStoredProcedureParameter("Id_Curso", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Nombre_Seccion", String.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Orden_Seccion", Integer.class, jakarta.persistence.ParameterMode.IN);

        query.setParameter("Id_Curso", seccion.getIdCurso());
        query.setParameter("Nombre_Seccion", seccion.getNombreSeccion());
        query.setParameter("Orden_Seccion", seccion.getOrdenSeccion());

        query.execute();
    }
	
	/**
	 * Actualiza seccion.
	 * @param seccion parámetro de entrada (seccion).
	 */
	public void actualizarSeccion(Seccion seccion) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_UpdateSeccionPorID");

        query.registerStoredProcedureParameter("Id_Seccion", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Id_Curso", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Nombre_Seccion", String.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Orden_Seccion", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Estado", Integer.class, jakarta.persistence.ParameterMode.IN);

        query.setParameter("Id_Seccion", seccion.getIdSeccion());
        query.setParameter("Id_Curso", seccion.getIdCurso());
        query.setParameter("Nombre_Seccion", seccion.getNombreSeccion());
        query.setParameter("Orden_Seccion", seccion.getOrdenSeccion());
        query.setParameter("Estado", seccion.getEstado());

        query.execute();
    }
	
	/**
	 * Elimina seccion.
	 * @param idSeccion parámetro de entrada (id seccion).
	 */
	public void eliminarSeccion(int idSeccion) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_DeleteSeccionPorID");

        query.registerStoredProcedureParameter("Id_Seccion", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.setParameter("Id_Seccion", idSeccion);

        query.execute();
    }
	

}
