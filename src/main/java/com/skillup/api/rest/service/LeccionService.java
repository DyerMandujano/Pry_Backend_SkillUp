package com.skillup.api.rest.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillup.api.rest.model.Leccion;
import com.skillup.api.rest.model.Material;
import com.skillup.api.rest.repository.LeccionReporsitory; // Respetando tu nombre de variable

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

/**
 * Servicio de lógica de negocio encargado de gestionar las operaciones de Leccion Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Service
public class LeccionService {

    /** Referencia configurada para leccion repository. */
    @Autowired
    private LeccionReporsitory leccionRepository;

    /** Referencia configurada para entity manager. */
    @PersistenceContext
    private EntityManager entityManager;
    
    /**
     * Lista lecciones por seccion.
     * @param idSeccion parámetro de entrada (id seccion).
     * @return resultado de tipo {@code List<Leccion>} producido por la operación.
     */
    public List<Leccion> listarLeccionesPorSeccion(int idSeccion) {
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("SP_ListarLeccionesporSeccion", Leccion.class);
        query.registerStoredProcedureParameter("id_seccion", Integer.class, jakarta.persistence.ParameterMode.IN);
        query.setParameter("id_seccion", idSeccion);
        return query.getResultList();
    }
    
    /**
     * Obtiene leccion por id.
     * @param id parámetro de entrada (id).
     * @return resultado de tipo {@code Leccion} producido por la operación.
     */
    public Leccion obtenerLeccionPorId(int id) {
        return leccionRepository.findById(id).orElse(null);
    }
    
    /**
     * Inserta leccion.
     * @param leccion parámetro de entrada (leccion).
     */
    @Transactional
    public void insertarLeccion(Leccion leccion) {
        // 1. Enlazamos cada material con esta nueva lección antes de guardar
        if (leccion.getMateriales() != null && !leccion.getMateriales().isEmpty()) {
            for (Material material : leccion.getMateriales()) {
                material.setLeccion(leccion); 
            }
        }

        // 2. Guardamos usando el Repositorio JPA en lugar del SP
        leccionRepository.save(leccion);
    }
    
    /**
     * Actualiza los datos principales y la colección de materiales adjuntos de una lección existente.
     * Utiliza retorno temprano y métodos auxiliares privados para mantener baja profundidad de anidamiento.
     *
     * @param leccionActualizada entidad con los nuevos valores enviados desde el panel docente.
     */
    @Transactional
    public void actualizarLeccion(Leccion leccionActualizada) {
        // 1. Buscamos la lección original en la base de datos
        Leccion leccionDB = leccionRepository.findById(leccionActualizada.getIdLeccion()).orElse(null);
        if (leccionDB == null) {
            return;
        }

        // 2. Actualizamos los datos principales
        leccionDB.setNombreLeccion(leccionActualizada.getNombreLeccion());
        leccionDB.setDuracion(leccionActualizada.getDuracion());
        leccionDB.setOrdenLeccion(leccionActualizada.getOrdenLeccion());
        leccionDB.setEstado(leccionActualizada.getEstado());
        leccionDB.setUrlVideo(leccionActualizada.getUrlVideo());
        if (leccionActualizada.getUrlSubtitulos() != null) {
            leccionDB.setUrlSubtitulos(leccionActualizada.getUrlSubtitulos());
        }
        if (leccionActualizada.getTranscripcionTexto() != null) {
            leccionDB.setTranscripcionTexto(leccionActualizada.getTranscripcionTexto());
        }

        // 3. Sincronización segura de materiales
        sincronizarMateriales(leccionDB, leccionActualizada.getMateriales());

        // 4. Guardamos los cambios
        leccionRepository.save(leccionDB);
    }

    /**
     * Sincroniza la colección de materiales de la lección persistida eliminando los removidos
     * y aplicando las actualizaciones o altas recibidas.
     *
     * @param leccionDB        entidad gestionada por JPA en base de datos.
     * @param nuevosMateriales lista actualizada de materiales enviados por el cliente.
     */
    private void sincronizarMateriales(Leccion leccionDB, List<Material> nuevosMateriales) {
        if (nuevosMateriales == null) {
            leccionDB.getMateriales().clear();
            return;
        }

        leccionDB.getMateriales().removeIf(mExistente ->
            nuevosMateriales.stream()
                .noneMatch(mNuevo -> mNuevo.getIdMaterial() > 0 && mNuevo.getIdMaterial() == mExistente.getIdMaterial())
        );

        for (Material mat : nuevosMateriales) {
            aplicarMaterial(leccionDB, mat);
        }
    }

    /**
     * Actualiza un material existente o registra uno nuevo en la lección si posee URL válida.
     *
     * @param leccionDB entidad gestionada por JPA.
     * @param mat       material individual a sincronizar.
     */
    private void aplicarMaterial(Leccion leccionDB, Material mat) {
        if (mat.getUrlMaterial() == null || mat.getUrlMaterial().trim().isEmpty()) {
            return;
        }

        if (mat.getIdMaterial() <= 0) {
            mat.setLeccion(leccionDB);
            leccionDB.getMateriales().add(mat);
            return;
        }

        leccionDB.getMateriales().stream()
            .filter(m -> m.getIdMaterial() == mat.getIdMaterial())
            .findFirst()
            .ifPresent(m -> {
                m.setNombreArchivo(mat.getNombreArchivo());
                m.setUrlMaterial(mat.getUrlMaterial());
            });
    }
    
    /**
     * Elimina leccion.
     * @param idLeccion parámetro de entrada (id leccion).
     */
    @Transactional
    public void eliminarLeccion(int idLeccion) {
        // Usar el repositorio borra automáticamente los materiales hijos primero, 
        // evitando que SQL Server bloquee la acción.
        leccionRepository.deleteById(idLeccion);
    }
}