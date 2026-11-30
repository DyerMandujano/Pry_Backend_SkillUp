package com.skillup.api.rest.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.skillup.api.rest.dtos.SolicitudPagoResponseDTO;
import com.skillup.api.rest.model.Estudiante;
import com.skillup.api.rest.model.Matricula;
import com.skillup.api.rest.model.Persona;
import com.skillup.api.rest.model.SolicitudPago;
import com.skillup.api.rest.model.Usuario;
import com.skillup.api.rest.repository.EstudianteRepository;
import com.skillup.api.rest.repository.MatriculaRepository;
import com.skillup.api.rest.repository.PersonaRepository;
import com.skillup.api.rest.repository.SolicitudPagoRepository;
import com.skillup.api.rest.repository.UsuarioRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

/**
 * Servicio de lógica de negocio encargado de gestionar las operaciones de Solicitud Pago Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@Service
public class SolicitudPagoService {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(SolicitudPagoService.class);

    /** Referencia configurada para solicitud pago repository. */
    @Autowired
    private SolicitudPagoRepository solicitudPagoRepository;

    /** Referencia configurada para file storage service. */
    @Autowired
    private FileStorageService fileStorageService;

    /** Referencia configurada para estudiante repository. */
    @Autowired
    private EstudianteRepository estudianteRepository;

    /** Referencia configurada para persona repository. */
    @Autowired
    private PersonaRepository personaRepository;

    /** Referencia configurada para usuario repository. */
    @Autowired
    private UsuarioRepository usuarioRepository;

    /** Referencia configurada para matricula repository. */
    @Autowired
    private MatriculaRepository matriculaRepository;

    /** Referencia configurada para entity manager. */
    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Lista solicitudes.
     * @param estadoFiltro parámetro de entrada (estado filtro).
     * @return resultado de tipo {@code List<SolicitudPagoResponseDTO>} producido por la operación.
     */
    public List<SolicitudPagoResponseDTO> listarSolicitudes(String estadoFiltro) {
        List<SolicitudPago> lista;
        if (estadoFiltro != null && !estadoFiltro.trim().isEmpty() && !estadoFiltro.equalsIgnoreCase("todos")) {
            lista = solicitudPagoRepository.findByEstadoOrderByFechaSubidaDesc(estadoFiltro.trim());
        } else {
            lista = solicitudPagoRepository.findAll();
            lista.sort((a, b) -> {
                if (a.getFechaSubida() == null) return 1;
                if (b.getFechaSubida() == null) return -1;
                return b.getFechaSubida().compareTo(a.getFechaSubida());
            });
        }

        List<SolicitudPagoResponseDTO> resultado = new ArrayList<>();
        for (SolicitudPago sp : lista) {
            resultado.add(convertirADTO(sp));
        }

        return resultado;
    }

    /**
     * Lista solicitudes por estudiante.
     * @param idEstudiante parámetro de entrada (id estudiante).
     * @return resultado de tipo {@code List<SolicitudPagoResponseDTO>} producido por la operación.
     */
    public List<SolicitudPagoResponseDTO> listarSolicitudesPorEstudiante(int idEstudiante) {
        List<SolicitudPago> lista = solicitudPagoRepository.findByIdEstudianteOrderByFechaSubidaDesc(idEstudiante);
        List<SolicitudPagoResponseDTO> resultado = new ArrayList<>();
        for (SolicitudPago sp : lista) {
            resultado.add(convertirADTO(sp));
        }
        return resultado;
    }

    /**
     * Convierte una entidad {@link SolicitudPago} en su DTO de respuesta enriquecido
     * con los datos personales y de acceso del estudiante asociado.
     *
     * @param sp entidad de solicitud de pago persistida.
     * @return DTO listo para serialización REST.
     */
    private SolicitudPagoResponseDTO convertirADTO(SolicitudPago sp) {
        SolicitudPagoResponseDTO dto = new SolicitudPagoResponseDTO();
        dto.setIdSolicitud(sp.getIdSolicitud());
        dto.setIdEstudiante(sp.getIdEstudiante());
        dto.setIdUsuario(sp.getIdUsuario());
        dto.setNumOperacion(sp.getNumOperacion());
        dto.setMonto(sp.getMonto());
        dto.setMetodoPago(sp.getMetodoPago());
        dto.setFechaSubida(sp.getFechaSubida());
        dto.setFechaRevision(sp.getFechaRevision());
        dto.setObservacion(sp.getObservacion());
        dto.setImagenComprobante(sp.getImagenComprobante());
        dto.setEstado(sp.getEstado());

        enriquecerDatosEstudiante(dto, sp);
        return dto;
    }

    /**
     * Completa en el DTO el nombre, DNI y credenciales del estudiante sin interrumpir el listado
     * si faltara alguna relación auxiliar.
     *
     * @param dto DTO destino a enriquecer.
     * @param sp  solicitud de pago origen.
     */
    private void enriquecerDatosEstudiante(SolicitudPagoResponseDTO dto, SolicitudPago sp) {
        try {
            Estudiante est = entityManager.find(Estudiante.class, sp.getIdEstudiante());
            if (est == null) {
                return;
            }
            Persona p = entityManager.find(Persona.class, est.getIdPersona());
            if (p != null) {
                dto.setEstudianteNombre(p.getNombres() + " " + p.getApellidos());
                dto.setEstudianteDni(p.getDni());
            }
            asignarUsuarioAsociado(dto, est.getIdPersona());
        } catch (Exception e) {
            log.debug("No se pudo completar el enriquecimiento de solicitud id={}: {}", sp.getIdSolicitud(), e.getMessage());
        }
    }

    /**
     * Consulta el usuario asociado a la persona para completar el nombre de usuario y su identificador.
     *
     * @param dto       DTO destino a actualizar.
     * @param idPersona identificador de la persona propietaria de la solicitud.
     */
    private void asignarUsuarioAsociado(SolicitudPagoResponseDTO dto, int idPersona) {
        TypedQuery<Usuario> uQuery = entityManager.createQuery(
            "SELECT u FROM Usuario u WHERE u.idPersona = :idp", Usuario.class
        );
        uQuery.setParameter("idp", idPersona);
        List<Usuario> uList = uQuery.getResultList();
        if (uList.isEmpty()) {
            return;
        }
        dto.setUsername(uList.get(0).getUsername());
        if (dto.getIdUsuario() == null) {
            dto.setIdUsuario(uList.get(0).getIdUsuario());
        }
    }

    /**
     * Aprueba solicitud.
     * @param idSolicitud parámetro de entrada (id solicitud).
     * @return resultado de tipo {@code SolicitudPago} producido por la operación.
     */
    @Transactional
    public SolicitudPago aprobarSolicitud(int idSolicitud) {
        SolicitudPago solicitud = solicitudPagoRepository.findById(idSolicitud)
            .orElseThrow(() -> new RuntimeException("No se encontró la solicitud de pago con ID: " + idSolicitud));

        if (!"Pendiente".equalsIgnoreCase(solicitud.getEstado())) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Solo se pueden aprobar solicitudes en estado Pendiente.");
        }

        solicitud.setEstado("Aprobado");
        solicitud.setFechaRevision(new Date());
        solicitudPagoRepository.save(solicitud);

        // 1. Reactivar la cuenta del estudiante (estado = 1) y persona (estado = 1) sin silenciar errores (rollback atómico)
        Estudiante est = entityManager.find(Estudiante.class, solicitud.getIdEstudiante());
        if (est != null) {
            est.setEstado(1);
            entityManager.merge(est);

            Persona persona = entityManager.find(Persona.class, est.getIdPersona());
            if (persona != null) {
                persona.setEstado(1);
                entityManager.merge(persona);
            }

            // 2. Desbloquear usuario si estaba bloqueado
            usuarioRepository.findByIdPersona(est.getIdPersona()).ifPresent(u -> {
                u.setIntentosFallidos(0);
                u.setFecBloqueoHasta(null);
                usuarioRepository.save(u);
            });

            // 3. Restablecer los intentos de evaluación en Matricula (Intentos_Examen = 2)
            List<Matricula> matriculas = matriculaRepository.findByIdEstudiante(solicitud.getIdEstudiante());
            for (Matricula m : matriculas) {
                m.setIntentosExamen(2);
                matriculaRepository.save(m);
            }
        }

        log.info("[SECURITY] PAGO_APROBADO idSolicitud={} idEstudiante={} numOperacion={}",
                solicitud.getIdSolicitud(), solicitud.getIdEstudiante(), solicitud.getNumOperacion());
        return solicitud;
    }

    /**
     * Rechaza solicitud.
     * @param idSolicitud parámetro de entrada (id solicitud).
     * @param observacion parámetro de entrada (observacion).
     * @return resultado de tipo {@code SolicitudPago} producido por la operación.
     */
    @Transactional
    public SolicitudPago rechazarSolicitud(int idSolicitud, String observacion) {
        if (observacion == null || observacion.trim().isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("El motivo u observación de rechazo es obligatorio");
        }

        SolicitudPago solicitud = solicitudPagoRepository.findById(idSolicitud)
            .orElseThrow(() -> new RuntimeException("No se encontró la solicitud de pago con ID: " + idSolicitud));

        if (!"Pendiente".equalsIgnoreCase(solicitud.getEstado())) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Solo se pueden rechazar solicitudes en estado Pendiente.");
        }

        solicitud.setEstado("Rechazado");
        solicitud.setObservacion(observacion.trim());
        solicitud.setFechaRevision(new Date());

        SolicitudPago rechazada = solicitudPagoRepository.save(solicitud);
        log.info("[SECURITY] PAGO_RECHAZADO idSolicitud={} idEstudiante={}",
                rechazada.getIdSolicitud(), rechazada.getIdEstudiante());
        return rechazada;
    }

    /**
     * Registra solicitud.
     * @param solicitud parámetro de entrada (solicitud).
     * @return resultado de tipo {@code SolicitudPago} producido por la operación.
     */
    @Transactional
    public SolicitudPago registrarSolicitud(SolicitudPago solicitud) {
        if (solicitud == null) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Los datos de la solicitud son obligatorios");
        }
        if (solicitud.getNumOperacion() == null || solicitud.getNumOperacion().trim().isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("El número de operación es obligatorio");
        }
        if (solicitud.getMonto() == null || solicitud.getMonto().compareTo(BigDecimal.ZERO) <= 0) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("El monto debe ser mayor a 0");
        }

        validarOperacionNoDuplicada(solicitud.getMetodoPago(), solicitud.getNumOperacion());

        solicitud.setIdSolicitud(0);
        solicitud.setNumOperacion(solicitud.getNumOperacion().trim());
        solicitud.setFechaRevision(null);
        solicitud.setFechaSubida(new Date());
        solicitud.setEstado("Pendiente");
        return solicitudPagoRepository.save(solicitud);
    }

    @Transactional
    public SolicitudPago registrarSolicitudConComprobante(
            int idEstudiante,
            String numOperacion,
            BigDecimal monto,
            String metodoPago,
            String observacion,
            MultipartFile comprobante) {

        if (numOperacion == null || numOperacion.trim().isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("El número de operación es obligatorio");
        }
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("El monto debe ser mayor a 0");
        }
        if (metodoPago == null || metodoPago.trim().isEmpty()) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("El método de pago es obligatorio");
        }

        validarOperacionNoDuplicada(metodoPago, numOperacion);

        SolicitudPago sp = new SolicitudPago();
        sp.setIdEstudiante(idEstudiante);
        sp.setNumOperacion(numOperacion.trim());
        sp.setMonto(monto);
        sp.setMetodoPago(metodoPago.trim());
        sp.setObservacion(observacion != null ? observacion.trim() : null);
        sp.setFechaSubida(new Date());
        sp.setEstado("Pendiente");

        if (comprobante != null && !comprobante.isEmpty()) {
            String original = comprobante.getOriginalFilename() != null
                    ? comprobante.getOriginalFilename()
                    : "comprobante.png";
            String uniqueSuffix = UUID.randomUUID().toString().substring(0, 8);
            String nombreDeseado = "pago_" + System.currentTimeMillis() + "_" + uniqueSuffix + "_" + original;
            try {
                String safeName = fileStorageService.guardarArchivo(comprobante, nombreDeseado);
                sp.setImagenComprobante("uploads/" + safeName);
            } catch (IOException e) {
                log.error("Error al almacenar comprobante para idEstudiante={}: {}", idEstudiante, e.getMessage());
                /**
                 * Runtime exception.
                 * @return resultado de tipo {@code throw new} producido por la operación.
                 */
                throw new RuntimeException("Error al guardar el comprobante de pago.");
            }
        }

        return solicitudPagoRepository.save(sp);
    }

    /**
     * Valida operacion no duplicada.
     * @param metodoPago parámetro de entrada (metodo pago).
     * @param numOperacion parámetro de entrada (num operacion).
     */
    private void validarOperacionNoDuplicada(String metodoPago, String numOperacion) {
        String op = numOperacion.trim();
        boolean existe;
        if (metodoPago != null && !metodoPago.trim().isEmpty()) {
            existe = solicitudPagoRepository.existsByMetodoPagoIgnoreCaseAndNumOperacionIgnoreCaseAndEstadoNot(
                    metodoPago.trim(), op, "Rechazado");
        } else {
            existe = solicitudPagoRepository.existsByNumOperacionIgnoreCaseAndEstadoNot(op, "Rechazado");
        }
        if (existe) {
            /**
             * Runtime exception.
             * @return resultado de tipo {@code throw new} producido por la operación.
             */
            throw new RuntimeException("Este número de operación ya fue registrado en otra solicitud.");
        }
    }
}
