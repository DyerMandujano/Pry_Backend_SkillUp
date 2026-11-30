package com.skillup.api.rest.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.skillup.api.rest.dtos.CertificadoPorEstudiante;
import com.skillup.api.rest.model.Certificado;
import com.skillup.api.rest.repository.CertificadoRepository;
import com.skillup.api.rest.service.CertificadoService;

/**
 * Controlador REST que expone los endpoints HTTP del módulo Certificado Controller en SkillUp.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@RestController
@RequestMapping("/api/certificados")
public class CertificadoController {

    /** Referencia configurada para log. */
    private static final Logger log = LoggerFactory.getLogger(CertificadoController.class);

    
    /** Referencia configurada para certificado service. */
    @Autowired
    private CertificadoService certificadoService;

    /** Referencia configurada para certificado repository. */
    @Autowired
    private CertificadoRepository certificadoRepository;

    /** Referencia configurada para evaluacion curso service. */
    @Autowired
    private com.skillup.api.rest.service.EvaluacionCursoService evaluacionCursoService;


    @GetMapping("/estudiante/{id}")
    public List<CertificadoPorEstudiante> listarCertificadosPorEstudiante(@PathVariable("id") int idEstudiante) {
        return certificadoService.listarCertificados(idEstudiante);
    }

   
    @PostMapping("/generar")
    public ResponseEntity<?> generarOObtenerCertificado(
            @RequestParam int idEstudiante,
            @RequestParam int idCurso,
            jakarta.servlet.http.HttpServletRequest request) {
        if (com.skillup.api.rest.config.JwtAuthFilter.isEstudianteSinAcceso(request, idEstudiante)) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN)
                    .body("Acceso denegado: no puedes generar certificados para otro estudiante.");
        }
        
        // Validar que el estudiante haya contestado todas las preguntas correctamente
        if (!evaluacionCursoService.haAprobadoEvaluacion(idEstudiante, idCurso)) {
            return ResponseEntity.badRequest().body("No puedes obtener el certificado. Debes contestar todas las preguntas de la evaluación correctamente.");
        }

        Optional<Certificado> certificadoExistente = certificadoRepository.findByEstudianteAndCurso(idEstudiante, idCurso);

        if (certificadoExistente.isPresent()) {
            return ResponseEntity.ok(certificadoExistente.get());
        }

        
        Integer idMatricula = certificadoRepository.findIdMatricula(idEstudiante, idCurso);

        if (idMatricula == null) {
            return ResponseEntity.badRequest().body("El estudiante no está matriculado en este curso.");
        }

        Certificado nuevoCertificado = new Certificado();
        nuevoCertificado.setIdMatricula(idMatricula);
        nuevoCertificado.setFechaEmision(LocalDate.now());
        nuevoCertificado.setCodigoCertificado("CERT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        nuevoCertificado.setMensaje("Por completar exitosamente el curso de Especialización Técnica.");

        Certificado certificadoGuardado = certificadoRepository.save(nuevoCertificado);
        log.info("[SECURITY] CERTIFICADO_EMITIDO idEstudiante={} idCurso={} codigo={}",
                idEstudiante, idCurso, certificadoGuardado.getCodigoCertificado());

        return ResponseEntity.ok(certificadoGuardado);
    }
}
