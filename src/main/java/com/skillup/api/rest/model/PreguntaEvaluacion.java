package com.skillup.api.rest.model;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Entidad JPA que mapea la tabla correspondiente a Pregunta Evaluacion en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Entity
@Table(name = "Pregunta_Evaluacion")
public class PreguntaEvaluacion {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="Id_Pregunta")
	private int idPregunta;

    /** Campo que almacena tipo pregunta (String). */
    @Column(name = "Tipo_Pregunta", nullable=false  ,length = 20)
    private String tipoPregunta;

    /** Campo que almacena enunciado (String). */
    @Column(name = "Enunciado", nullable=false)
    private String enunciado;

    /** Campo que almacena puntuacion (int). */
    @Column(name = "Puntuacion", nullable = false)
    private int puntuacion;
    
    /** Campo que almacena estado (int). */
    @Column(name="Estado", nullable=false)
    private int estado;
    
    /** Campo que almacena opc pregunta (List<OpcionPregunta>). */
    @OneToMany(mappedBy = "pregEvaluacion")
    private List<OpcionPregunta> opcPregunta;

    /** Campo que almacena evaluacion (Evaluacion). */
    @ManyToOne
    @JoinColumn(name = "Id_Evaluacion", nullable = false)
    private Evaluacion evaluacion;

	/**
	 * Obtiene id pregunta.
	 * @return resultado de tipo {@code int} producido por la operación.
	 */
	public int getIdPregunta() {
		return idPregunta;
	}

	/**
	 * Asigna id pregunta.
	 * @param idPregunta parámetro de entrada (id pregunta).
	 */
	public void setIdPregunta(int idPregunta) {
		this.idPregunta = idPregunta;
	}

	/**
	 * Obtiene tipo pregunta.
	 * @return resultado de tipo {@code String} producido por la operación.
	 */
	public String getTipoPregunta() {
		return tipoPregunta;
	}

	/**
	 * Asigna tipo pregunta.
	 * @param tipoPregunta parámetro de entrada (tipo pregunta).
	 */
	public void setTipoPregunta(String tipoPregunta) {
		this.tipoPregunta = tipoPregunta;
	}

	/**
	 * Obtiene enunciado.
	 * @return resultado de tipo {@code String} producido por la operación.
	 */
	public String getEnunciado() {
		return enunciado;
	}

	/**
	 * Asigna enunciado.
	 * @param enunciado parámetro de entrada (enunciado).
	 */
	public void setEnunciado(String enunciado) {
		this.enunciado = enunciado;
	}

	/**
	 * Obtiene puntuacion.
	 * @return resultado de tipo {@code int} producido por la operación.
	 */
	public int getPuntuacion() {
		return puntuacion;
	}

	/**
	 * Asigna puntuacion.
	 * @param puntuacion parámetro de entrada (puntuacion).
	 */
	public void setPuntuacion(int puntuacion) {
		this.puntuacion = puntuacion;
	}

	/**
	 * Obtiene opc pregunta.
	 * @return resultado de tipo {@code List<OpcionPregunta>} producido por la operación.
	 */
	public List<OpcionPregunta> getOpcPregunta() {
		return opcPregunta;
	}

	/**
	 * Asigna opc pregunta.
	 * @param opcPregunta parámetro de entrada (opc pregunta).
	 */
	public void setOpcPregunta(List<OpcionPregunta> opcPregunta) {
		this.opcPregunta = opcPregunta;
	}

	/**
	 * Obtiene evaluacion.
	 * @return resultado de tipo {@code Evaluacion} producido por la operación.
	 */
	public Evaluacion getEvaluacion() {
		return evaluacion;
	}

	/**
	 * Asigna evaluacion.
	 * @param evaluacion parámetro de entrada (evaluacion).
	 */
	public void setEvaluacion(Evaluacion evaluacion) {
		this.evaluacion = evaluacion;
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
	
	

    

   
}

