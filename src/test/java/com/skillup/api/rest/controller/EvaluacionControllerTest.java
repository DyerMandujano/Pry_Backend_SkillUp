package com.skillup.api.rest.controller;

import java.time.LocalDate;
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

import com.skillup.api.rest.model.Evaluacion;
import com.skillup.api.rest.service.EvaluacionService;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Suite de pruebas unitarias para validar el comportamiento de Evaluacion Controller.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@ExtendWith(MockitoExtension.class)
public class EvaluacionControllerTest {

    /** Dependencia o dato de prueba para mock mvc. */
    private MockMvc mockMvc;

    /** Dependencia o dato de prueba para evaluacion service. */
    @Mock
    private EvaluacionService evaluacionService;

    /** Dependencia o dato de prueba para controller. */
    @InjectMocks
    private EvaluacionController controller;

    /**
     * Prueba unitaria: Asigna up.
     */
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    /**
     * Caso de prueba: REST-EVAL-01: GET /api/evaluaciones/seccion/{idSeccion} retorna evaluaciones.
     */
    @Test
    @DisplayName("REST-EVAL-01: GET /api/evaluaciones/seccion/{idSeccion} retorna evaluaciones")
    void testListarPorSeccion() throws Exception {
        Evaluacion eval = new Evaluacion();
        eval.setIdEvaluacion(1);
        eval.setIdSeccion(10);
        eval.setTitulo("Evaluación Parcial");
        eval.setFechaCreacion(LocalDate.now());

        when(evaluacionService.MostrarTituloEvaluacionPorSeccion(10)).thenReturn(List.of(eval));

        mockMvc.perform(get("/api/evaluaciones/seccion/{idSeccion}", 10)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idEvaluacion").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Evaluación Parcial"));

        verify(evaluacionService, times(1)).MostrarTituloEvaluacionPorSeccion(10);
    }
}
