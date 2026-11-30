package com.skillup.api.rest.repository.imp;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.skillup.api.rest.dtos.CertificacionDocenteDTO;
import com.skillup.api.rest.repository.CertificadosDocenteRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

/**
 * Repositorio Spring Data JPA para el acceso a datos de la entidad Certificados Docente Repository Impl.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Repository
public class CertificadosDocenteRepositoryImpl implements CertificadosDocenteRepository {
	
    /** Referencia configurada para entity manager. */
	@PersistenceContext
    private EntityManager entityManager;

    /**
     * Consulta JPA: Lista certificados por docente.
     * @param idDocente parámetro de entrada (id docente).
     * @return resultado de tipo {@code List<CertificacionDocenteDTO>} producido por la operación.
     */
    @Override
    public List<CertificacionDocenteDTO> listarCertificadosPorDocente(int idDocente) {

        StoredProcedureQuery query =
                entityManager.createStoredProcedureQuery("SP_CertificadosPorDoc");

        query.registerStoredProcedureParameter("id_docente", Integer.class,
                jakarta.persistence.ParameterMode.IN);

        query.setParameter("id_docente", idDocente);

        List<Object[]> resultados = query.getResultList();
        List<CertificacionDocenteDTO> lista = new ArrayList<>();

        for (Object[] row : resultados) {

        	CertificacionDocenteDTO dto = new CertificacionDocenteDTO();

            dto.setDocente((String) row[0]);
            dto.setIdCurso((Integer) row[1]);
            dto.setNombreCurso((String) row[2]);
            dto.setNivel((String) row[3]);
            dto.setEstudiante((String) row[4]);
            dto.setCodigoCertificado((String) row[5]);
            dto.setFechaEmision(row[6] != null ? row[6].toString() : null);

            lista.add(dto);
        }

        return lista;
    }
}
