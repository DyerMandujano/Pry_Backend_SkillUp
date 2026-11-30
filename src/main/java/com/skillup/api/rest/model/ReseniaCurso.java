package com.skillup.api.rest.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad JPA que mapea la tabla correspondiente a Resenia Curso en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Resenia_Curso")
public class ReseniaCurso {

    /** Campo que almacena id resenia curso (Integer). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id_Resenia_Curso")
    private Integer idReseniaCurso;

    /** Campo que almacena id curso (Integer). */
    @Column(name = "Id_Curso", nullable = false)
    private Integer idCurso;

    /** Campo que almacena id estudiante (Integer). */
    @Column(name = "Id_Estudiante", nullable = false)
    private Integer idEstudiante;

    /** Campo que almacena comentario (String). */
    @Column(name = "Comentario", nullable = false, length = 500)
    private String comentario;

    /** Campo que almacena calificacion (Integer). */
    @Column(name = "Calificacion", nullable = false)
    private Integer calificacion;

    /** Campo que almacena fecha resenia (Date). */
    @Temporal(TemporalType.DATE)
    @Column(name = "Fecha_Resenia", nullable = false)
    private Date fechaResenia;

    @Column(name = "Estado", nullable = false)
    private Integer estado; // 1 = Activo / Visible
}
