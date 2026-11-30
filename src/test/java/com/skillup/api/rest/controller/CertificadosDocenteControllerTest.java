package com.skillup.api.rest.controller;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.skillup.api.rest.dtos.CertificacionDocenteDTO;
import com.skillup.api.rest.service.CertificadosDocenteService;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Suite de pruebas unitarias para validar el comportamiento de Certificados Docente Controller.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@ExtendWith(MockitoExtension.class)
public class CertificadosDocenteControllerTest {

    /** Dependencia o dato de prueba para mock mvc. */
    private MockMvc mockMvc;

    /** Dependencia o dato de prueba para certificados docente service. */
    @Mock
    private CertificadosDocenteService certificadosDocenteService;

    /** Dependencia o dato de prueba para controller. */
    @InjectMocks
    private CertificadosDocenteController controller;

    /**
     * Prueba unitaria: Asigna up.
     */
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    /**
     * Caso de prueba: REST-CERTDOC-01: GET /api/certificados/docente/{id} retorna certificaciones por docente.
     */
    @Test
    @DisplayName("REST-CERTDOC-01: GET /api/certificados/docente/{id} retorna certificaciones por docente")
    void testListarCertificadosDocente() throws Exception {
        CertificacionDocenteDTO dto = new CertificacionDocenteDTO();
        dto.setDocente("Profesor Carlos");
        dto.setIdCurso(10);
        dto.setNombreCurso("Spring Boot Avanzado");
        dto.setEstudiante("Juan Perez");
        dto.setCodigoCertificado("CERT-7788");

        when(certificadosDocenteService.listarPorDocente(1)).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/certificados/docente/{id}", 1)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].docente").value("Profesor Carlos"))
                .andExpect(jsonPath("$[0].nombreCurso").value("Spring Boot Avanzado"))
                .andExpect(jsonPath("$[0].codigoCertificado").value("CERT-7788"));

        verify(certificadosDocenteService, times(1)).listarPorDocente(1);
    }
}
