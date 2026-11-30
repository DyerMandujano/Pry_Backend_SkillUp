package com.skillup.api.rest.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Entidad JPA que mapea la tabla correspondiente a Opcion Pregunta en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Entity
@Table(name = "Opcion_Pregunta")
public class OpcionPregunta {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="Id_Op_Pregunta")
	private int idOpcPregunta;

    /** Campo que almacena opcion (String). */
    @Column(name = "Opcion", nullable=false,length = 100)
    private String opcion;

    /** Campo que almacena Verifica si es correcta (String). */
    @Column(name = "Es_correcta", nullable=false, length=20)
    private String esCorrecta;

    /** Campo que almacena estado (int). */
    @Column(name = "Estado", nullable = false)
    private int estado;
      
    /** Campo que almacena preg evaluacion (PreguntaEvaluacion). */
   @ManyToOne
    @JoinColumn(name = "Id_Pregunta", nullable = false)
    private PreguntaEvaluacion pregEvaluacion;

   /**
    * Obtiene id opc pregunta.
    * @return resultado de tipo {@code int} producido por la operación.
    */
   public int getIdOpcPregunta() {
	return idOpcPregunta;
   }

   /**
    * Asigna id opc pregunta.
    * @param idOpcPregunta parámetro de entrada (id opc pregunta).
    */
   public void setIdOpcPregunta(int idOpcPregunta) {
	this.idOpcPregunta = idOpcPregunta;
   }

   /**
    * Obtiene opcion.
    * @return resultado de tipo {@code String} producido por la operación.
    */
   public String getOpcion() {
	return opcion;
   }

   /**
    * Asigna opcion.
    * @param opcion parámetro de entrada (opcion).
    */
   public void setOpcion(String opcion) {
	this.opcion = opcion;
   }

   /**
    * Obtiene es correcta.
    * @return resultado de tipo {@code String} producido por la operación.
    */
   public String getEsCorrecta() {
	return esCorrecta;
   }

   /**
    * Asigna es correcta.
    * @param esCorrecta parámetro de entrada (Verifica si es correcta).
    */
   public void setEsCorrecta(String esCorrecta) {
	this.esCorrecta = esCorrecta;
   }

   /**
    * Obtiene estado.
    * @return resultado de tipo {@code int} producido por la operación.
    */
   public int getEstado() {
	return estado;
   }

   /**
    * Asigna estado.
    * @param estado parámetro de entrada (estado).
    */
   public void setEstado(int estado) {
	this.estado = estado;
   }

   /**
    * Obtiene preg evaluacion.
    * @return resultado de tipo {@code PreguntaEvaluacion} producido por la operación.
    */
   public PreguntaEvaluacion getPregEvaluacion() {
	return pregEvaluacion;
   }

   /**
    * Asigna preg evaluacion.
    * @param pregEvaluacion parámetro de entrada (preg evaluacion).
    */
   public void setPregEvaluacion(PreguntaEvaluacion pregEvaluacion) {
	this.pregEvaluacion = pregEvaluacion;
   }

	
    

   
}

