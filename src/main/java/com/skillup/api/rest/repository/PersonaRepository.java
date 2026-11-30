package com.skillup.api.rest.repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.skillup.api.rest.model.Persona;

/**
 * Repositorio Spring Data JPA para el acceso a datos de la entidad Persona Repository.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Repository
public interface PersonaRepository extends JpaRepository<Persona, Integer> {
    
    /**
     * Consulta JPA: Consulta en base de datos by dni.
     * @param dni parámetro de entrada (dni).
     * @return resultado de tipo {@code Optional<Persona>} producido por la operación.
     */
    Optional<Persona> findByDni(String dni);
    /**
     * Consulta JPA: Comprueba la existencia de by dni.
     * @param dni parámetro de entrada (dni).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    boolean existsByDni(String dni);
    
   
    // 1. Reemplazo de SP_ListarPersonas
    @Procedure(name = "dbo.SP_ListarPersonas")
    List<Persona> spListarPersonas();

    // 2. Reemplazo de SP_BuscarPersonaPorID
    //    findById() ya hace esto, pero si tu SP es más complejo, lo puedes usar.
    @Procedure(name = "dbo.SP_BuscarPersonaPorID")
    //Persona spBuscarPersonaPorID(Integer idPersona);
    
    // 3. Reemplazo de SP_UpdatePersonaPorID
//@Procedure(name = "dbo.SP_UpdatePersonaPorID")
void spUpdatePersonaPorID(
    @Param("id") Integer idPersona, 
    @Param("nombres") String nombres, 
    @Param("apellidos") String apellidos, 
    @Param("fecha_nac") Date fechaNac, 
    @Param("genero") String genero,
    @Param("estado") Integer estado
);
}