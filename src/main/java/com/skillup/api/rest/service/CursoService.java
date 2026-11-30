package com.skillup.api.rest.service;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skillup.api.rest.model.Curso;
import com.skillup.api.rest.model.CursoMatricula;
import com.skillup.api.rest.model.CursoNoMatricula;
import com.skillup.api.rest.repository.CursoRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

/**
 * Servicio de lógica de negocio encargado de gestionar las operaciones de Curso Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Service
public class CursoService {

    /** Referencia configurada para curso repository. */
	@Autowired
    private CursoRepository cursoRepository;

    /** Referencia configurada para entity manager. */
    @PersistenceContext
    private EntityManager entityManager;

    // 🔹 Listar todos los cursos
    public List<Curso> listarCursos() {
        return cursoRepository.findAll();
    }
    
    /**
     * Lista cursos por docente.
     * @param idDocente parámetro de entrada (id docente).
     * @return resultado de tipo {@code List<Curso>} producido por la operación.
     */
    public List<Curso> listarCursosPorDocente(int idDocente) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_ListarCursosPorDoc", Curso.class);
        query.registerStoredProcedureParameter("idDocente", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.setParameter("idDocente", idDocente);
        return query.getResultList();
    }
    
    /**
     * Obtiene curso por id.
     * @param id parámetro de entrada (id).
     * @return resultado de tipo {@code Curso} producido por la operación.
     */
    public Curso obtenerCursoPorId(int id) {
        return cursoRepository.findById(id).orElse(null);
    }
    
    // 🔹 Insertar curso mediante SP
    public void insertarCurso(Curso curso) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_InsertCurso");

        query.registerStoredProcedureParameter("Id_Docente", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Id_Categoria", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Nombre_Curso", String.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Descripcion", String.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Resumen", String.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Nivel", String.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Duracion_Min", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Imagen_Curso2", String.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Imagen_Curso1", String.class, jakarta.persistence.ParameterMode.IN);

        query.setParameter("Id_Docente", curso.getIdDocente());
        query.setParameter("Id_Categoria", curso.getIdCategoria());
        query.setParameter("Nombre_Curso", curso.getNombreCurso());
        query.setParameter("Descripcion", curso.getDescripcion());
        query.setParameter("Resumen", curso.getResumen());
        query.setParameter("Nivel", curso.getNivel());
        query.setParameter("Duracion_Min", curso.getDuracionMin());
        query.setParameter("Imagen_Curso2", curso.getImagenCurso2());
        query.setParameter("Imagen_Curso1", curso.getImagenCurso1());

        query.execute();
    }
    
    
    /**
     * Actualiza curso.
     * @param curso parámetro de entrada (curso).
     */
    public void actualizarCurso(Curso curso) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_UpdateCursoPorID");

        query.registerStoredProcedureParameter("Id_Curso", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Id_Categoria", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Nombre_Curso", String.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Descripcion", String.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Resumen", String.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Nivel", String.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Duracion_Min", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Imagen_Curso2", String.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Imagen_Curso1", String.class, jakarta.persistence.ParameterMode.IN);
        query.registerStoredProcedureParameter("Estado", Integer.class, jakarta.persistence.ParameterMode.IN);

        query.setParameter("Id_Curso", curso.getIdCurso());
        query.setParameter("Id_Categoria", curso.getIdCategoria());
        query.setParameter("Nombre_Curso", curso.getNombreCurso());
        query.setParameter("Descripcion", curso.getDescripcion());
        query.setParameter("Resumen", curso.getResumen());
        query.setParameter("Nivel", curso.getNivel());
        query.setParameter("Duracion_Min", curso.getDuracionMin());
        query.setParameter("Imagen_Curso2", curso.getImagenCurso2());
        query.setParameter("Imagen_Curso1", curso.getImagenCurso1());
        query.setParameter("Estado", curso.getEstado());

        query.execute();
    }
    
    
    /**
     * Elimina curso.
     * @param idCurso parámetro de entrada (id curso).
     */
    public void eliminarCurso(int idCurso) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_DeleteCursoPorID");

        query.registerStoredProcedureParameter("id", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.setParameter("id", idCurso);

        query.execute();
    }
    
    //
    public List<CursoMatricula> listarCursosPorMatriculaEst(int idEstudiante) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_ListarCursosPorMatricula_Est");

        query.registerStoredProcedureParameter("id_estudiante", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.setParameter("id_estudiante", idEstudiante);

        List<Object[]> results = query.getResultList();
        List<CursoMatricula> cursos = new java.util.ArrayList<>();

        for (Object[] row : results) {
        CursoMatricula curso = new CursoMatricula();
            curso.setIdEstudiante((Integer) row[0]);
            curso.setIdCurso((Integer) row[1]);
            curso.setNombreCurso((String) row[2]);
            curso.setNivel((String) row[3]);
            curso.setDuracionMin((Integer) row[4]);
            curso.setImagenCurso1((String) row[5]);
            curso.setImagenCurso2((String) row[6]);
            cursos.add(curso);
        }

        return cursos;
    }
    
    /**
     * Lista cursos sin matricularse.
     * @param idEstudiante parámetro de entrada (id estudiante).
     * @return resultado de tipo {@code List<CursoNoMatricula>} producido por la operación.
     */
    public List<CursoNoMatricula> listarCursosSinMatricularse(int idEstudiante) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_ListarCursosSinMatricularse");

        query.registerStoredProcedureParameter("id_estudiante", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.setParameter("id_estudiante", idEstudiante);

        List<Object[]> results = query.getResultList();
        List<CursoNoMatricula> cursos = new java.util.ArrayList<>();

        for (Object[] row : results) {
        	CursoNoMatricula curso = new CursoNoMatricula();
            curso.setIdCurso((Integer) row[0]);
            curso.setNombreCurso((String) row[1]);
            curso.setNivel((String) row[2]);
            curso.setDuracionMin((Integer) row[3]);
            curso.setImagenCurso1((String) row[4]);
            curso.setImagenCurso2((String) row[5]);
            cursos.add(curso);
        }

        return cursos;
    }

}
