package com.skillup.api.rest.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skillup.api.rest.model.OpcionPregunta;
import com.skillup.api.rest.model.PreguntaEvaluacion;
import com.skillup.api.rest.repository.OpcionPreguntaRepository;
import com.skillup.api.rest.repository.PreguntaEvaluacionRepository;

/**
 * Servicio de lógica de negocio encargado de gestionar las operaciones de Opcion Pregunta Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Service
public class OpcionPreguntaService {

	@Autowired
	private OpcionPreguntaRepository opcionPreguntaRepository;
	
	@Autowired 
	private PreguntaEvaluacionRepository preguntaEvaluacionRepository;
	
	/**
	 * Lista opcion preguntas.
	 * @return resultado de tipo {@code List<OpcionPregunta>} producido por la operación.
	 */
	public List<OpcionPregunta> listarOpcionPreguntas(){
		return opcionPreguntaRepository.findAll();
	}
	
	/**
	 * Busca por id.
	 * @param id parámetro de entrada (id).
	 * @return resultado de tipo {@code OpcionPregunta} producido por la operación.
	 */
	public OpcionPregunta buscarPorId(int id) {
		return opcionPreguntaRepository.findById(id).orElseThrow(()->new IllegalArgumentException("Opcion no encontrada"));

	}
	
	/**
	 * Guarda opcion pregunta.
	 * @param opcionPregunta parámetro de entrada (opcion pregunta).
	 * @return resultado de tipo {@code OpcionPregunta} producido por la operación.
	 */
	public OpcionPregunta guardarOpcionPregunta(OpcionPregunta opcionPregunta) {
			if(opcionPregunta.getOpcion()==null) {
				/**
				 * Illegal argument exception.
				 * @return resultado de tipo {@code throw new} producido por la operación.
				 */
				throw new IllegalArgumentException("Campo opcion debe estar lleno");
			}
			if(opcionPregunta.getOpcion().length()>100) {
				/**
				 * Illegal state exception.
				 * @return resultado de tipo {@code throw new} producido por la operación.
				 */
				throw new IllegalStateException("El campo opcion no puede tener mas de 100 carecteres");
			}
			if(opcionPregunta.getEsCorrecta()==null) {
				/**
				 * Illegal state exception.
				 * @return resultado de tipo {@code throw new} producido por la operación.
				 */
				throw new IllegalStateException("Escorrecto debe estar lleno ");
			}

			if(opcionPregunta.getEsCorrecta().length()>20) {
				/**
				 * Illegal state exception.
				 * @return resultado de tipo {@code throw new} producido por la operación.
				 */
				throw new IllegalStateException("El campo esCorrecto no puede tener mas de 20 carecteres");
			}

			int idPregunta = opcionPregunta.getPregEvaluacion().getIdPregunta();
	        PreguntaEvaluacion pregunta = preguntaEvaluacionRepository.findById(idPregunta)
	        		.orElseThrow(() -> new IllegalArgumentException("El idPregunta no existe"));
	        opcionPregunta.setPregEvaluacion(pregunta);
			opcionPregunta.setEstado(1);
			
			return opcionPreguntaRepository.save(opcionPregunta);
		
	}
	
	/**
	 * Actualiza opcion pregunta.
	 * @param id parámetro de entrada (id).
	 * @param opcionPregunta parámetro de entrada (opcion pregunta).
	 * @return resultado de tipo {@code OpcionPregunta} producido por la operación.
	 */
	public OpcionPregunta actualizarOpcionPregunta (int id,OpcionPregunta opcionPregunta) {
		OpcionPregunta opcionExistente=opcionPreguntaRepository.findById(id).orElseThrow(()-> new IllegalArgumentException("idOpcion no encontrado") );
		
		if(opcionPregunta.getOpcion()==null) {
			/**
			 * Illegal argument exception.
			 * @return resultado de tipo {@code throw new} producido por la operación.
			 */
			throw new IllegalArgumentException("Campo opcion debe estar lleno");
		}
		if(opcionPregunta.getOpcion().length()>100) {
			/**
			 * Illegal state exception.
			 * @return resultado de tipo {@code throw new} producido por la operación.
			 */
			throw new IllegalStateException("El campo opcion no puede tener mas de 100 carecteres");
		}
		if(opcionPregunta.getEsCorrecta()==null) {
			/**
			 * Illegal state exception.
			 * @return resultado de tipo {@code throw new} producido por la operación.
			 */
			throw new IllegalStateException("Escorrecto debe estar lleno ");
		}

		if(opcionPregunta.getEsCorrecta().length()>20) {
			/**
			 * Illegal state exception.
			 * @return resultado de tipo {@code throw new} producido por la operación.
			 */
			throw new IllegalStateException("El campo esCorrecto no puede tener mas de 20 carecteres");
		}

		int idPregunta = opcionPregunta.getPregEvaluacion().getIdPregunta();
        PreguntaEvaluacion pregunta = preguntaEvaluacionRepository.findById(idPregunta)
        		.orElseThrow(() -> new IllegalArgumentException("El idPregunta no existe"));

        opcionExistente.setOpcion(opcionPregunta.getOpcion());
        opcionExistente.setEsCorrecta(opcionPregunta.getEsCorrecta());
        opcionExistente.setPregEvaluacion(pregunta);
		opcionExistente.setEstado(opcionPregunta.getEstado());
		
		return opcionPreguntaRepository.save(opcionExistente);
	}
	
	
	public void eliminarOpcPregunta(int id) 
	{
		OpcionPregunta opcionExistente=opcionPreguntaRepository.findById(id).orElseThrow(()-> new IllegalArgumentException("idOpcion no encontrado") );
		
		if(opcionExistente.getEstado()==0) 
		{
			/**
			 * Illegal state exception.
			 * @return resultado de tipo {@code throw new} producido por la operación.
			 */
			throw new IllegalStateException("Esta opcion ya fue eliminada antes");
		}
		
		opcionExistente.setEstado(0);
		opcionPreguntaRepository.save(opcionExistente);
	}
		
	
	
}
