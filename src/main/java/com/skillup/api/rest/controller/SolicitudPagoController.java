package com.skillup.api.rest.controller;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.skillup.api.rest.config.ErrorSanitizer;

import com.skillup.api.rest.dtos.SolicitudPagoResponseDTO;
import com.skillup.api.rest.model.SolicitudPago;
import com.skillup.api.rest.service.SolicitudPagoService;

/**
 * Controlador REST que expone los endpoints HTTP del módulo Solicitud Pago Controller en SkillUp.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@RestController
@RequestMapping("/api/solicitudes-pago")
public class SolicitudPagoController {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(SolicitudPagoController.class);

    /** Referencia configurada para solicitud pago service. */
    @Autowired
    private SolicitudPagoService solicitudPagoService;

    @PostMapping(value = "/subir", consumes = { "multipart/form-data" })
    public ResponseEntity<?> registrarSolicitudConComprobante(
            @RequestParam("idEstudiante") int idEstudiante,
            @RequestParam("numOperacion") String numOperacion,
            @RequestParam("monto") BigDecimal monto,
            @RequestParam("metodoPago") String metodoPago,
            @RequestParam(value = "observacion", required = false) String observacion,
            @RequestParam(value = "comprobante", required = false) MultipartFile comprobante,
            jakarta.servlet.http.HttpServletRequest request) {
        if (com.skillup.api.rest.config.JwtAuthFilter.isEstudianteSinAcceso(request, idEstudiante)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado: no puedes enviar comprobantes para otro estudiante.");
        }
        try {
            SolicitudPago guardada = solicitudPagoService.registrarSolicitudConComprobante(
                    idEstudiante,
                    numOperacion,
                    monto,
                    metodoPago,
                    observacion,
                    comprobante);
            return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "No se pudo registrar la solicitud de pago."));
        }
    }

    @GetMapping("/estudiante/{idEstudiante}")
    public ResponseEntity<?> listarPorEstudiante(@PathVariable("idEstudiante") int idEstudiante) {
        try {
            List<SolicitudPagoResponseDTO> lista = solicitudPagoService.listarSolicitudesPorEstudiante(idEstudiante);
            return ResponseEntity.ok(lista);
        } catch (Exception e) {
            log.warn("Error al consultar solicitudes para idEstudiante={}: {}", idEstudiante, e.getMessage());
            return ResponseEntity.badRequest().body(ErrorSanitizer.sanitizar(e, "Error al consultar las solicitudes de pago."));
        }
    }
}
