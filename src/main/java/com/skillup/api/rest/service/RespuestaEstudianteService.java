package com.skillup.api.rest.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skillup.api.rest.model.Estudiante;
import com.skillup.api.rest.model.OpcionPregunta;
import com.skillup.api.rest.model.RespuestaEstudiante;
import com.skillup.api.rest.repository.EstudianteRepository;
import com.skillup.api.rest.repository.OpcionPreguntaRepository;
import com.skillup.api.rest.repository.RespuestaEstudianteRepository;

/**
 * Servicio de lógica de negocio encargado de gestionar las operaciones de Respuesta Estudiante Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Service
public class RespuestaEstudianteService {

    /** Referencia configurada para respuesta repository. */
    @Autowired
    private RespuestaEstudianteRepository respuestaRepository;

    /** Referencia configurada para estudiante repository. */
    @Autowired
    private EstudianteRepository estudianteRepository;

    /** Referencia configurada para opcion pregunta repository. */
    @Autowired
    private OpcionPreguntaRepository opcionPreguntaRepository;

    /**
     * Lista respuestas.
     * @return resultado de tipo {@code List<RespuestaEstudiante>} producido por la operación.
     */
    public List<RespuestaEstudiante> listarRespuestas() {
        return respuestaRepository.findAll();
    }

    /**
     * Busca por id.
     * @param id parámetro de entrada (id).
     * @return resultado de tipo {@code RespuestaEstudiante} producido por la operación.
     */
    public RespuestaEstudiante buscarPorId(int id) {
        return respuestaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Respuesta no encontrada"));
    }

    /**
     * Guarda respuesta.
     * @param respuesta parámetro de entrada (respuesta).
     * @return resultado de tipo {@code RespuestaEstudiante} producido por la operación.
     */
    public RespuestaEstudiante guardarRespuesta(RespuestaEstudiante respuesta) {
        if (respuesta.getEstudiante() == null) {
            /**
             * Illegal argument exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new IllegalArgumentException("Debe ingresar un estudiante valido");
        }
        if (respuesta.getOpcionPregunta() == null) {
            /**
             * Illegal argument exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new IllegalArgumentException("Debe ingresar una opción de pregunta valida");
        }
        
        if(respuesta.getTextoRespuesta()==null) {
        	/**
        	 * Illegal argument exception.
        	 * @return resultado de tipo {@code throw new} producido por la operación.
        	 */
        	throw new IllegalArgumentException("El texto de la respuesta no va vacio");
        }
        if (respuesta.getPuntaje() < 0) {
            /**
             * Illegal state exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new IllegalStateException("El puntaje no puede ser negativo");
        }
        if (respuesta.getFecRespuesta()==null) {
        	/**
        	 * Illegal state exception.
        	 * @return resultado de tipo {@code throw new} producido por la operación.
        	 */
        	throw new IllegalStateException("La fecha no puede ser vacia");
        }

        int idEst = respuesta.getEstudiante().getIdEstudiante();
        Estudiante est = estudianteRepository.findById(idEst)
                .orElseThrow(() -> new IllegalArgumentException("Id de estudiante no existe"));

        int idOp = respuesta.getOpcionPregunta().getIdOpcPregunta();
        OpcionPregunta op = opcionPreguntaRepository.findById(idOp)
                .orElseThrow(() -> new IllegalArgumentException("Id de opcion no existe"));

        respuesta.setEstudiante(est);
        respuesta.setOpcionPregunta(op);
        respuesta.setEstado(1);

        return respuestaRepository.save(respuesta);
    }

    /**
     * Actualiza respuesta.
     * @param id parámetro de entrada (id).
     * @param nueva parámetro de entrada (nueva).
     * @return resultado de tipo {@code RespuestaEstudiante} producido por la operación.
     */
    public RespuestaEstudiante actualizarRespuesta(int id, RespuestaEstudiante nueva) {
        RespuestaEstudiante existente = respuestaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Respuesta no encontrada"));

        if (nueva.getTextoRespuesta() != null)
            existente.setTextoRespuesta(nueva.getTextoRespuesta());
        
        if (nueva.getEstudiante() == null) {
            /**
             * Illegal argument exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new IllegalArgumentException("Debe ingresar un estudiante valido");
        }
        if (nueva.getOpcionPregunta() == null) {
            /**
             * Illegal argument exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new IllegalArgumentException("Debe ingresar una opción de pregunta valida");
        }
        
        if(nueva.getTextoRespuesta()==null) {
        	/**
        	 * Illegal argument exception.
        	 * @return resultado de tipo {@code throw new} producido por la operación.
        	 */
        	throw new IllegalArgumentException("El texto de la respuesta no va vacio");
        }
        if (nueva.getPuntaje() < 0) {
            /**
             * Illegal state exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new IllegalStateException("El puntaje no puede ser negativo");
        }
        if (nueva.getFecRespuesta()==null) {
        	/**
        	 * Illegal state exception.
        	 * @return resultado de tipo {@code throw new} producido por la operación.
        	 */
        	throw new IllegalStateException("La fecha no puede ser vacia");
        }

        int idEst = nueva.getEstudiante().getIdEstudiante();
        Estudiante est = estudianteRepository.findById(idEst)
                .orElseThrow(() -> new IllegalArgumentException("Id de estudiante no existe"));

        int idOp = nueva.getOpcionPregunta().getIdOpcPregunta();
        OpcionPregunta op = opcionPreguntaRepository.findById(idOp)
                .orElseThrow(() -> new IllegalArgumentException("Id de opcion no existe"));
        
        existente.setEstudiante(est);
        existente.setOpcionPregunta(op);
        existente.setTextoRespuesta(nueva.getTextoRespuesta());
        existente.setPuntaje(nueva.getPuntaje());
        existente.setFecRespuesta(nueva.getFecRespuesta());
        existente.setEstado(nueva.getEstado());

        return respuestaRepository.save(existente);
    }

    /**
     * Elimina respuesta.
     * @param id parámetro de entrada (id).
     */
    public void eliminarRespuesta(int id) {
        RespuestaEstudiante respuesta = respuestaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Id no encontrado"));
        if (respuesta.getEstado() == 0) {
            /**
             * Illegal state exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new IllegalStateException("La respuesta ya fue eliminada anteriormente");
        }
        respuesta.setEstado(0);
        respuestaRepository.save(respuesta);
    }
}
