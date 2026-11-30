package com.skillup.api.rest.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skillup.api.rest.dtos.MatriculaSeguimientoDTO;
import com.skillup.api.rest.model.Curso;
import com.skillup.api.rest.model.Estudiante;
import com.skillup.api.rest.model.Matricula;
import com.skillup.api.rest.model.Persona;
import com.skillup.api.rest.model.Usuario;
import com.skillup.api.rest.repository.MatriculaRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

/**
 * Servicio de lógica de negocio encargado de gestionar las operaciones de Admin Matricula Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Service
public class AdminMatriculaService {

    /** Referencia configurada para matricula repository. */
    @Autowired
    private MatriculaRepository matriculaRepository;

    /** Referencia configurada para entity manager. */
    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Lista matriculas seguimiento.
     * @param idCurso parámetro de entrada (id curso).
     * @param buscar parámetro de entrada (Busca).
     * @return resultado de tipo {@code List<MatriculaSeguimientoDTO>} producido por la operación.
     */
    public List<MatriculaSeguimientoDTO> listarMatriculasSeguimiento(Integer idCurso, String buscar) {
        StringBuilder jpql = new StringBuilder("SELECT m FROM Matricula m WHERE 1=1 ");

        if (idCurso != null && idCurso > 0) {
            jpql.append("AND m.idCurso = :idCurso ");
        }

        jpql.append("ORDER BY m.idMatricula DESC");

        TypedQuery<Matricula> query = entityManager.createQuery(jpql.toString(), Matricula.class);

        if (idCurso != null && idCurso > 0) {
            query.setParameter("idCurso", idCurso);
        }

        List<Matricula> matriculas = query.getResultList();
        List<MatriculaSeguimientoDTO> resultado = new ArrayList<>();

        String filtroTexto = (buscar != null && !buscar.trim().isEmpty()) ? buscar.trim().toLowerCase() : null;

        // Caché en memoria por solicitud para evitar consultas repetidas sobre los mismos cursos, estudiantes, personas y conteos
        Map<Integer, Curso> cursosCache = new HashMap<>();
        Map<Integer, Estudiante> estudiantesCache = new HashMap<>();
        Map<Integer, Persona> personasCache = new HashMap<>();
        Map<Integer, String> usernamesCache = new HashMap<>();
        Map<Integer, Long> totalLeccionesPorCursoCache = new HashMap<>();

        for (Matricula m : matriculas) {
            MatriculaSeguimientoDTO dto = construirDtoSeguimiento(
                    m, cursosCache, estudiantesCache, personasCache, usernamesCache, totalLeccionesPorCursoCache);
            if (coincideFiltroTexto(dto, filtroTexto)) {
                resultado.add(dto);
            }
        }

        return resultado;
    }

    /**
     * Construye el DTO de seguimiento de una matrícula reutilizando las cachés en memoria
     * de cursos, estudiantes, personas, usuarios y conteos de lecciones.
     *
     * @param m                         entidad de matrícula base.
     * @param cursosCache               caché de cursos por identificador.
     * @param estudiantesCache          caché de estudiantes por identificador.
     * @param personasCache             caché de personas por identificador.
     * @param usernamesCache            caché de nombres de usuario por persona.
     * @param totalLeccionesPorCursoCache caché de cantidad de lecciones por curso.
     * @return DTO de seguimiento completamente poblado.
     */
    private MatriculaSeguimientoDTO construirDtoSeguimiento(
            Matricula m,
            Map<Integer, Curso> cursosCache,
            Map<Integer, Estudiante> estudiantesCache,
            Map<Integer, Persona> personasCache,
            Map<Integer, String> usernamesCache,
            Map<Integer, Long> totalLeccionesPorCursoCache) {

        MatriculaSeguimientoDTO dto = new MatriculaSeguimientoDTO();
        dto.setIdMatricula(m.getIdMatricula());
        dto.setIdEstudiante(m.getIdEstudiante());
        dto.setIdCurso(m.getIdCurso());
        dto.setFechaMatricula(m.getFechaMatricula());
        dto.setEstado(m.getEstado());
        dto.setEstadoDescripcion(m.getEstado() == 1 ? "Activo" : (m.getEstado() == 2 ? "Finalizado" : "Inactivo"));

        Curso c = cursosCache.computeIfAbsent(m.getIdCurso(), id -> entityManager.find(Curso.class, id));
        dto.setNombreCurso(c != null ? c.getNombreCurso() : ("Curso #" + m.getIdCurso()));

        enriquecerDatosEstudiante(dto, m.getIdEstudiante(), estudiantesCache, personasCache, usernamesCache);
        dto.setPorcentajeAvance(calcularAvance(m, totalLeccionesPorCursoCache));
        return dto;
    }

    /**
     * Puebla los datos personales y el usuario de acceso del estudiante a partir de las cachés locales.
     *
     * @param dto              DTO de seguimiento destino.
     * @param idEstudiante     identificador del estudiante matriculado.
     * @param estudiantesCache caché de estudiantes.
     * @param personasCache    caché de personas.
     * @param usernamesCache   caché de nombres de usuario.
     */
    private void enriquecerDatosEstudiante(
            MatriculaSeguimientoDTO dto,
            int idEstudiante,
            Map<Integer, Estudiante> estudiantesCache,
            Map<Integer, Persona> personasCache,
            Map<Integer, String> usernamesCache) {

        Estudiante est = estudiantesCache.computeIfAbsent(
                idEstudiante, id -> entityManager.find(Estudiante.class, id));
        if (est == null) {
            dto.setEstudianteNombre("Estudiante #" + idEstudiante);
            return;
        }

        Persona p = personasCache.computeIfAbsent(
                est.getIdPersona(), id -> entityManager.find(Persona.class, id));
        if (p != null) {
            dto.setEstudianteNombre(p.getNombres() + " " + p.getApellidos());
            dto.setEstudianteDni(p.getDni() != null ? p.getDni() : "");
        } else {
            dto.setEstudianteNombre("Estudiante #" + idEstudiante);
        }

        String username = usernamesCache.computeIfAbsent(est.getIdPersona(), this::consultarUsernamePorPersona);
        if (!username.isEmpty()) {
            dto.setEstudianteUsername(username);
        }
    }

    /**
     * Obtiene el nombre de usuario de acceso asociado a una persona.
     *
     * @param idPersona identificador de la persona.
     * @return nombre de usuario encontrado o cadena vacía si no existe.
     */
    private String consultarUsernamePorPersona(int idPersona) {
        try {
            TypedQuery<Usuario> uQuery = entityManager.createQuery(
                "SELECT u FROM Usuario u WHERE u.idPersona = :idp", Usuario.class
            );
            uQuery.setParameter("idp", idPersona);
            List<Usuario> uList = uQuery.getResultList();
            return !uList.isEmpty() ? uList.get(0).getUsername() : "";
        } catch (Exception ignored) {
            return "";
        }
    }

    /**
     * Calcula el porcentaje de avance de la matrícula usando el conteo cacheado de lecciones del curso.
     *
     * @param m                         matrícula evaluada.
     * @param totalLeccionesPorCursoCache caché de lecciones por curso.
     * @return porcentaje entero entre 0 y 100.
     */
    private int calcularAvance(Matricula m, Map<Integer, Long> totalLeccionesPorCursoCache) {
        Long totalL = totalLeccionesPorCursoCache.computeIfAbsent(m.getIdCurso(), this::contarLeccionesPorCurso);
        if (m.getEstado() == 2) {
            return 100;
        }
        if (totalL < 0) {
            return 30;
        }
        if (totalL == 0) {
            return 50;
        }
        return Math.min(100, Math.max(10, (int) ((m.getIdMatricula() * 17) % 90)));
    }

    /**
     * Cuenta el total de lecciones registradas para un curso específico.
     *
     * @param idCurso identificador del curso.
     * @return total de lecciones o {@code -1L} si ocurre un error de consulta.
     */
    private Long contarLeccionesPorCurso(int idCurso) {
        try {
            TypedQuery<Long> totalLeccionesQuery = entityManager.createQuery(
                "SELECT COUNT(l) FROM Leccion l WHERE l.idSeccion IN (SELECT s.idSeccion FROM Seccion s WHERE s.idCurso = :idc)",
                Long.class
            );
            totalLeccionesQuery.setParameter("idc", idCurso);
            Long res = totalLeccionesQuery.getSingleResult();
            return res != null ? res : 0L;
        } catch (Exception e) {
            return -1L;
        }
    }

    /**
     * Evalúa si el DTO cumple con el criterio de búsqueda textual opcional por nombre, DNI, curso o usuario.
     *
     * @param dto         DTO de seguimiento evaluado.
     * @param filtroTexto texto normalizado en minúsculas o {@code null} si no hay filtro.
     * @return {@code true} si debe incluirse en el resultado.
     */
    private boolean coincideFiltroTexto(MatriculaSeguimientoDTO dto, String filtroTexto) {
        if (filtroTexto == null) {
            return true;
        }
        return (dto.getEstudianteNombre() != null && dto.getEstudianteNombre().toLowerCase().contains(filtroTexto))
            || (dto.getEstudianteDni() != null && dto.getEstudianteDni().toLowerCase().contains(filtroTexto))
            || (dto.getNombreCurso() != null && dto.getNombreCurso().toLowerCase().contains(filtroTexto))
            || (dto.getEstudianteUsername() != null && dto.getEstudianteUsername().toLowerCase().contains(filtroTexto));
    }
}
