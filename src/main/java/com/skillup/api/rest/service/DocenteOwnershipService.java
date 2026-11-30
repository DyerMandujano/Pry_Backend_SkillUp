package com.skillup.api.rest.service;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skillup.api.rest.config.JwtAuthFilter;
import com.skillup.api.rest.model.Curso;
import com.skillup.api.rest.model.Evaluacion;
import com.skillup.api.rest.model.Leccion;
import com.skillup.api.rest.model.OpcionPregunta;
import com.skillup.api.rest.model.PreguntaEvaluacion;
import com.skillup.api.rest.model.Seccion;
import com.skillup.api.rest.repository.CursoRepository;
import com.skillup.api.rest.repository.EvaluacionRepository;
import com.skillup.api.rest.repository.LeccionReporsitory;
import com.skillup.api.rest.repository.OpcionPreguntaRepository;
import com.skillup.api.rest.repository.PreguntaEvaluacionRepository;
import com.skillup.api.rest.repository.SeccionRepository;
import com.skillup.api.rest.service.JwtTokenService.JwtClaims;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Servicio centralizado de validación de propiedad (ownership) para docentes.
 * Garantiza que un docente solo pueda crear, editar o eliminar cursos, secciones,
 * lecciones, transcripciones, preguntas y opciones que pertenezcan a sus propios cursos.
 * El rol admin mantiene acceso total.
 */
@Service
public class DocenteOwnershipService {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(DocenteOwnershipService.class);

    /** Referencia configurada para curso repository. */
    @Autowired
    private CursoRepository cursoRepository;

    /** Referencia configurada para seccion repository. */
    @Autowired
    private SeccionRepository seccionRepository;

    /** Referencia configurada para leccion repository. */
    @Autowired
    private LeccionReporsitory leccionRepository;

    /** Referencia configurada para evaluacion repository. */
    @Autowired
    private EvaluacionRepository evaluacionRepository;

    /** Referencia configurada para pregunta evaluacion repository. */
    @Autowired
    private PreguntaEvaluacionRepository preguntaEvaluacionRepository;

    /** Referencia configurada para opcion pregunta repository. */
    @Autowired
    private OpcionPreguntaRepository opcionPreguntaRepository;

    /**
     * Obtiene claims.
     * @param request parámetro de entrada (request).
     * @return resultado de tipo {@code JwtClaims} producido por la operación.
     */
    public static JwtClaims obtenerClaims(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        Object attr = request.getAttribute(JwtAuthFilter.ATTR_JWT_CLAIMS);
        return (attr instanceof JwtClaims claims) ? claims : null;
    }

    /**
     * Verifica si es docente.
     * @param request parámetro de entrada (request).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    public static boolean esDocente(HttpServletRequest request) {
        JwtClaims claims = obtenerClaims(request);
        return claims != null && "docente".equals(claims.rol());
    }

    /**
     * Retorna Optional.empty() si no aplica restricción de docente (p. ej. admin o test sin filtro JWT).
     * Si el usuario autenticado es docente (u otro rol no admin), retorna su idDocente (o -1 si es nulo).
     */
    private Optional<Integer> obtenerIdDocenteRestringido(HttpServletRequest request) {
        JwtClaims claims = obtenerClaims(request);
        if (claims == null || "admin".equals(claims.rol())) {
            return Optional.empty();
        }
        if ("docente".equals(claims.rol()) && claims.idRolEspecifico() != null) {
            return Optional.of(claims.idRolEspecifico());
        }
        return Optional.of(-1);
    }

    /**
     * Comprueba si tiene acceso adocente.
     * @param request parámetro de entrada (request).
     * @param idDocenteObjetivo parámetro de entrada (id docente objetivo).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    public boolean tieneAccesoADocente(HttpServletRequest request, Integer idDocenteObjetivo) {
        Optional<Integer> docenteIdOpt = obtenerIdDocenteRestringido(request);
        if (docenteIdOpt.isEmpty()) {
            return true;
        }
        boolean permitido = idDocenteObjetivo != null && docenteIdOpt.get().equals(idDocenteObjetivo);
        if (!permitido) {
            registrarDenegacion(request, "docente", idDocenteObjetivo);
        }
        return permitido;
    }

    /**
     * Comprueba si tiene acceso acurso.
     * @param request parámetro de entrada (request).
     * @param idCurso parámetro de entrada (id curso).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    public boolean tieneAccesoACurso(HttpServletRequest request, Integer idCurso) {
        Optional<Integer> docenteIdOpt = obtenerIdDocenteRestringido(request);
        if (docenteIdOpt.isEmpty()) {
            return true;
        }
        if (idCurso == null) {
            registrarDenegacion(request, "curso", null);
            return false;
        }
        Optional<Curso> cursoOpt = cursoRepository.findById(idCurso);
        boolean permitido = cursoOpt.isPresent()
                && cursoOpt.get().getIdDocente() != null
                && docenteIdOpt.get().equals(cursoOpt.get().getIdDocente());
        if (!permitido) {
            registrarDenegacion(request, "curso", idCurso);
        }
        return permitido;
    }

    /**
     * Comprueba si tiene acceso aseccion.
     * @param request parámetro de entrada (request).
     * @param idSeccion parámetro de entrada (id seccion).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    public boolean tieneAccesoASeccion(HttpServletRequest request, Integer idSeccion) {
        Optional<Integer> docenteIdOpt = obtenerIdDocenteRestringido(request);
        if (docenteIdOpt.isEmpty()) {
            return true;
        }
        if (idSeccion == null) {
            registrarDenegacion(request, "seccion", null);
            return false;
        }
        Optional<Seccion> seccionOpt = seccionRepository.findById(idSeccion);
        if (seccionOpt.isEmpty()) {
            registrarDenegacion(request, "seccion", idSeccion);
            return false;
        }
        return tieneAccesoACurso(request, seccionOpt.get().getIdCurso());
    }

    /**
     * Comprueba si tiene acceso aleccion.
     * @param request parámetro de entrada (request).
     * @param idLeccion parámetro de entrada (id leccion).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    public boolean tieneAccesoALeccion(HttpServletRequest request, Integer idLeccion) {
        Optional<Integer> docenteIdOpt = obtenerIdDocenteRestringido(request);
        if (docenteIdOpt.isEmpty()) {
            return true;
        }
        if (idLeccion == null) {
            registrarDenegacion(request, "leccion", null);
            return false;
        }
        Optional<Leccion> leccionOpt = leccionRepository.findById(idLeccion);
        if (leccionOpt.isEmpty()) {
            registrarDenegacion(request, "leccion", idLeccion);
            return false;
        }
        return tieneAccesoASeccion(request, leccionOpt.get().getIdSeccion());
    }

    /**
     * Comprueba si tiene acceso aevaluacion.
     * @param request parámetro de entrada (request).
     * @param idEvaluacion parámetro de entrada (id evaluacion).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    public boolean tieneAccesoAEvaluacion(HttpServletRequest request, Integer idEvaluacion) {
        Optional<Integer> docenteIdOpt = obtenerIdDocenteRestringido(request);
        if (docenteIdOpt.isEmpty()) {
            return true;
        }
        if (idEvaluacion == null) {
            registrarDenegacion(request, "evaluacion", null);
            return false;
        }
        Optional<Evaluacion> evalOpt = evaluacionRepository.findById(idEvaluacion);
        if (evalOpt.isEmpty()) {
            registrarDenegacion(request, "evaluacion", idEvaluacion);
            return false;
        }
        return tieneAccesoASeccion(request, evalOpt.get().getIdSeccion());
    }

    /**
     * Comprueba si tiene acceso apregunta.
     * @param request parámetro de entrada (request).
     * @param idPregunta parámetro de entrada (id pregunta).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    public boolean tieneAccesoAPregunta(HttpServletRequest request, Integer idPregunta) {
        Optional<Integer> docenteIdOpt = obtenerIdDocenteRestringido(request);
        if (docenteIdOpt.isEmpty()) {
            return true;
        }
        if (idPregunta == null) {
            registrarDenegacion(request, "pregunta", null);
            return false;
        }
        Optional<PreguntaEvaluacion> pregOpt = preguntaEvaluacionRepository.findById(idPregunta);
        if (pregOpt.isEmpty() || pregOpt.get().getEvaluacion() == null) {
            registrarDenegacion(request, "pregunta", idPregunta);
            return false;
        }
        return tieneAccesoAEvaluacion(request, pregOpt.get().getEvaluacion().getIdEvaluacion());
    }

    /**
     * Comprueba si tiene acceso aopcion.
     * @param request parámetro de entrada (request).
     * @param idOpcPregunta parámetro de entrada (id opc pregunta).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    public boolean tieneAccesoAOpcion(HttpServletRequest request, Integer idOpcPregunta) {
        Optional<Integer> docenteIdOpt = obtenerIdDocenteRestringido(request);
        if (docenteIdOpt.isEmpty()) {
            return true;
        }
        if (idOpcPregunta == null) {
            registrarDenegacion(request, "opcion_pregunta", null);
            return false;
        }
        Optional<OpcionPregunta> opcOpt = opcionPreguntaRepository.findById(idOpcPregunta);
        if (opcOpt.isEmpty() || opcOpt.get().getPregEvaluacion() == null) {
            registrarDenegacion(request, "opcion_pregunta", idOpcPregunta);
            return false;
        }
        return tieneAccesoAPregunta(request, opcOpt.get().getPregEvaluacion().getIdPregunta());
    }

    /**
     * Registra denegacion.
     * @param request parámetro de entrada (request).
     * @param recurso parámetro de entrada (recurso).
     * @param idRecurso parámetro de entrada (id recurso).
     */
    private void registrarDenegacion(HttpServletRequest request, String recurso, Integer idRecurso) {
        JwtClaims claims = obtenerClaims(request);
        String usuario = claims != null ? claims.username() : "anon";
        Integer idDocente = claims != null ? claims.idRolEspecifico() : null;
        log.warn("[SECURITY] DOCENTE_OWNERSHIP_403 recurso={} id={} usuario={} idDocente={}",
                recurso, idRecurso, usuario, idDocente);
    }
}
