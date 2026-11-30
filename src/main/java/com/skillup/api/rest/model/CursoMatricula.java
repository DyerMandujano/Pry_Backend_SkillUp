package com.skillup.api.rest.model;

/**
 * Entidad JPA que mapea la tabla correspondiente a Curso Matricula en Azure SQL.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
public class CursoMatricula {

    /** Campo que almacena id estudiante (int). */
    private int idEstudiante;
    /** Campo que almacena id curso (int). */
    private int idCurso;
    /** Campo que almacena nombre curso (String). */
    private String nombreCurso;
    /** Campo que almacena nivel (String). */
    private String nivel;
    /** Campo que almacena duracion min (int). */
    private int duracionMin;
    /** Campo que almacena imagen curso1 (String). */
    private String imagenCurso1;
    /** Campo que almacena imagen curso2 (String). */
    private String imagenCurso2;

    /**
     * Crea una nueva instancia de {@link CursoMatricula} inicializando sus dependencias o atributos.
     */
    public CursoMatricula() {
    }

    /**
     * Crea una nueva instancia de {@link CursoMatricula} inicializando sus dependencias o atributos.
     * @param idEstudiante valor de tipo {@code int} para inicializar id estudiante.
     * @param idCurso valor de tipo {@code int} para inicializar id curso.
     * @param nombreCurso valor de tipo {@code String} para inicializar nombre curso.
     * @param nivel valor de tipo {@code String} para inicializar nivel.
     * @param duracionMin valor de tipo {@code int} para inicializar duracion min.
     * @param imagenCurso1 valor de tipo {@code String} para inicializar imagen curso1.
     * @param imagenCurso2 valor de tipo {@code String} para inicializar imagen curso2.
     */
    public CursoMatricula(int idEstudiante, int idCurso, String nombreCurso, String nivel, int duracionMin, String imagenCurso1, String imagenCurso2) {
        this.idEstudiante = idEstudiante;
        this.idCurso = idCurso;
        this.nombreCurso = nombreCurso;
        this.nivel = nivel;
        this.duracionMin = duracionMin;
        this.imagenCurso1 = imagenCurso1;
        this.imagenCurso2 = imagenCurso2;
    }

    public int getIdEstudiante() { return idEstudiante; }
    public void setIdEstudiante(int idEstudiante) { this.idEstudiante = idEstudiante; }

    public int getIdCurso() { return idCurso; }
    public void setIdCurso(int idCurso) { this.idCurso = idCurso; }

    public String getNombreCurso() { return nombreCurso; }
    public void setNombreCurso(String nombreCurso) { this.nombreCurso = nombreCurso; }

    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }

    public int getDuracionMin() { return duracionMin; }
    public void setDuracionMin(int duracionMin) { this.duracionMin = duracionMin; }

    public String getImagenCurso1() { return imagenCurso1; }
    public void setImagenCurso1(String imagenCurso1) { this.imagenCurso1 = imagenCurso1; }

    public String getImagenCurso2() { return imagenCurso2; }
    public void setImagenCurso2(String imagenCurso2) { this.imagenCurso2 = imagenCurso2; }
}
