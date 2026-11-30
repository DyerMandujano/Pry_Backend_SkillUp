package com.skillup.api.rest.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skillup.api.rest.model.Evaluacion;
import com.skillup.api.rest.model.PreguntaEvaluacion;
import com.skillup.api.rest.repository.EvaluacionRepository;
import com.skillup.api.rest.repository.PreguntaEvaluacionRepository;

/**
 * Servicio de lógica de negocio encargado de gestionar las operaciones de Pregunta Evaluacion Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Service
public class PreguntaEvaluacionService {

	@Autowired
	private PreguntaEvaluacionRepository preguntaEvaluacionRepository;
	
	@Autowired
	private EvaluacionRepository evaluacionRepository;

	
	/**
	 * Lista preguntas.
	 * @return resultado de tipo {@code List<PreguntaEvaluacion>} producido por la operación.
	 */
	public List<PreguntaEvaluacion> listarPreguntas(){
		return preguntaEvaluacionRepository.findAll();
	}
	
	/**
	 * Busca por id.
	 * @param id parámetro de entrada (id).
	 * @return resultado de tipo {@code PreguntaEvaluacion} producido por la operación.
	 */
	public PreguntaEvaluacion buscarPorId(int id){
		return preguntaEvaluacionRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("No se encontro"));
	}
	
	/**
	 * Guarda pregunta evaluacion.
	 * @param pregEvaluacion parámetro de entrada (preg evaluacion).
	 * @return resultado de tipo {@code PreguntaEvaluacion} producido por la operación.
	 */
	public PreguntaEvaluacion guardarPreguntaEvaluacion(PreguntaEvaluacion pregEvaluacion) {
		if(pregEvaluacion.getTipoPregunta()==null) {
			/**
			 * Illegal argument exception.
			 * @return resultado de tipo {@code throw new} producido por la operación.
			 */
			throw new IllegalArgumentException("Tipo pregunta debe estar lleno");
		}
		if(pregEvaluacion.getTipoPregunta().length()>20) {
			/**
			 * Illegal state exception.
			 * @return resultado de tipo {@code throw new} producido por la operación.
			 */
			throw new IllegalStateException("El Tipo Pregunta no puede tener mas de 20 carecteres");
		}
		if(pregEvaluacion.getEnunciado()==null) {
			/**
			 * Illegal state exception.
			 * @return resultado de tipo {@code throw new} producido por la operación.
			 */
			throw new IllegalStateException("Enunciado debe estar lleno ");
		}
		if(pregEvaluacion.getPuntuacion()<=0) {
			/**
			 * Illegal state exception.
			 * @return resultado de tipo {@code throw new} producido por la operación.
			 */
			throw new IllegalStateException("Puntuacion debe estar lleno ");
		}
		
		int idEvaluacion = pregEvaluacion.getEvaluacion().getIdEvaluacion();
        Evaluacion evaluacion = evaluacionRepository.findById(idEvaluacion)
        		.orElseThrow(() -> new IllegalArgumentException("El idEvaluacion no existe"));
        pregEvaluacion.setEvaluacion(evaluacion);
		pregEvaluacion.setEstado(1);
		
		return preguntaEvaluacionRepository.save(pregEvaluacion);
		
	}
	
	
	/**
	 * Actualiza pregunta evaluacion.
	 * @param id parámetro de entrada (id).
	 * @param pregEvaluacion parámetro de entrada (preg evaluacion).
	 * @return resultado de tipo {@code PreguntaEvaluacion} producido por la operación.
	 */
	public PreguntaEvaluacion actualizarPreguntaEvaluacion(int id, PreguntaEvaluacion pregEvaluacion) {
	   
	    PreguntaEvaluacion preguntaExistente = preguntaEvaluacionRepository.findById(id)
	        .orElseThrow(() -> new IllegalArgumentException("El id de la pregunta no existe"));

	    
	    if (pregEvaluacion.getTipoPregunta() == null) {
	        /**
	         * Illegal argument exception.
	         * @return resultado de tipo {@code throw new} producido por la operación.
	         */
	        throw new IllegalArgumentException("Tipo pregunta debe estar lleno");
	    }
	    if (pregEvaluacion.getTipoPregunta().length() > 20) {
	        /**
	         * Illegal state exception.
	         * @return resultado de tipo {@code throw new} producido por la operación.
	         */
	        throw new IllegalStateException("El Tipo Pregunta no puede tener mas de 20 caracteres");
	    }
	    if (pregEvaluacion.getEnunciado() == null) {
	        /**
	         * Illegal state exception.
	         * @return resultado de tipo {@code throw new} producido por la operación.
	         */
	        throw new IllegalStateException("Enunciado debe estar lleno");
	    }
	    if (pregEvaluacion.getPuntuacion() <= 0) {
	        /**
	         * Illegal state exception.
	         * @return resultado de tipo {@code throw new} producido por la operación.
	         */
	        throw new IllegalStateException("Puntuación debe ser mayor a 0");
	    }

	    int idEvaluacion = pregEvaluacion.getEvaluacion().getIdEvaluacion();
	    Evaluacion evaluacion = evaluacionRepository.findById(idEvaluacion)
	        .orElseThrow(() -> new IllegalArgumentException("El idEvaluacion no existe"));
	    
	    preguntaExistente.setEvaluacion(evaluacion);
	    preguntaExistente.setTipoPregunta(pregEvaluacion.getTipoPregunta());
	    preguntaExistente.setEnunciado(pregEvaluacion.getEnunciado());
	    preguntaExistente.setPuntuacion(pregEvaluacion.getPuntuacion());
	    preguntaExistente.setEstado(preguntaExistente.getEstado());

	    return preguntaEvaluacionRepository.save(preguntaExistente);
	}

	
    /**
     * Elimina preg evaluacion.
     * @param id parámetro de entrada (id).
     */
    public void eliminarPregEvaluacion(int id) {
        PreguntaEvaluacion pregEvaluacion = preguntaEvaluacionRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Id no encontrado"));
        
        if(pregEvaluacion.getEstado()==0) 
        {
        	/**
        	 * Illegal state exception.
        	 * @return resultado de tipo {@code throw new} producido por la operación.
        	 */
        	throw new IllegalStateException("La evaluacion ya fue eliminada anteriormente.");
        }

        pregEvaluacion.setEstado(0);
        preguntaEvaluacionRepository.save(pregEvaluacion);
    }	
	

}
