package com.skillup.api.rest.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skillup.api.rest.model.SolicitudPago;

/**
 * Repositorio Spring Data JPA para el acceso a datos de la entidad Solicitud Pago Repository.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Repository
public interface SolicitudPagoRepository extends JpaRepository<SolicitudPago, Integer> {
    /**
     * Consulta JPA: Consulta en base de datos by estado order by fecha subida desc.
     * @param estado parámetro de entrada (estado).
     * @return resultado de tipo {@code List<SolicitudPago>} producido por la operación.
     */
    List<SolicitudPago> findByEstadoOrderByFechaSubidaDesc(String estado);
    /**
     * Consulta JPA: Consulta en base de datos by id estudiante.
     * @param idEstudiante parámetro de entrada (id estudiante).
     * @return resultado de tipo {@code List<SolicitudPago>} producido por la operación.
     */
    List<SolicitudPago> findByIdEstudiante(int idEstudiante);
    /**
     * Consulta JPA: Consulta en base de datos by id estudiante order by fecha subida desc.
     * @param idEstudiante parámetro de entrada (id estudiante).
     * @return resultado de tipo {@code List<SolicitudPago>} producido por la operación.
     */
    List<SolicitudPago> findByIdEstudianteOrderByFechaSubidaDesc(int idEstudiante);

    boolean existsByMetodoPagoIgnoreCaseAndNumOperacionIgnoreCaseAndEstadoNot(
            String metodoPago, String numOperacion, String estado);

    /**
     * Consulta JPA: Comprueba la existencia de by num operacion ignore case and estado not.
     * @param numOperacion parámetro de entrada (num operacion).
     * @param estado parámetro de entrada (estado).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    boolean existsByNumOperacionIgnoreCaseAndEstadoNot(String numOperacion, String estado);

    /**
     * Consulta JPA: Comprueba la existencia de by id estudiante and imagen comprobante containing ignore case.
     * @param idEstudiante parámetro de entrada (id estudiante).
     * @param nombreArchivo parámetro de entrada (nombre archivo).
     * @return resultado de tipo {@code boolean} producido por la operación.
     */
    boolean existsByIdEstudianteAndImagenComprobanteContainingIgnoreCase(int idEstudiante, String nombreArchivo);
}
