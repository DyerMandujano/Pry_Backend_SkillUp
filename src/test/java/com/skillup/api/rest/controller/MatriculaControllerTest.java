package com.skillup.api.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.skillup.api.rest.repository.MatriculaRepository;
import com.skillup.api.rest.service.MatriculaService;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Suite de pruebas unitarias para validar el comportamiento de Matricula Controller.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@ExtendWith(MockitoExtension.class)
public class MatriculaControllerTest {

    /** Dependencia o dato de prueba para mock mvc. */
    private MockMvc mockMvc;

    /** Dependencia o dato de prueba para matricula service. */
    @Mock
    private MatriculaService matriculaService;

    /** Dependencia o dato de prueba para matricula repository. */
    @Mock
    private MatriculaRepository matriculaRepository;

    /** Dependencia o dato de prueba para matricula controller. */
    @InjectMocks
    private MatriculaController matriculaController;

    /**
     * Prueba unitaria: Asigna up.
     */
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(matriculaController).build();
    }

    /**
     * Caso de prueba: REST-MAT-01: POST /api/matriculas/insertar registra matrícula exitosamente.
     */
    @Test
    @DisplayName("REST-MAT-01: POST /api/matriculas/insertar registra matrícula exitosamente")
    void testInsertarMatricula() throws Exception {
        doNothing().when(matriculaService).insertarMatricula(1, 100);

        mockMvc.perform(post("/api/matriculas/insertar")
                .param("idEstudiante", "1")
                .param("idCurso", "100"))
                .andExpect(status().isOk())
                .andExpect(content().string("Matrícula registrada correctamente"));

        verify(matriculaService, times(1)).insertarMatricula(1, 100);
    }

    /**
     * Caso de prueba: REST-MAT-02: GET /api/matriculas/verificar verifica si estudiante está matriculado.
     */
    @Test
    @DisplayName("REST-MAT-02: GET /api/matriculas/verificar verifica si estudiante está matriculado")
    void testVerificarMatricula() throws Exception {
        when(matriculaRepository.existsByIdEstudianteAndIdCurso(1, 100)).thenReturn(true);

        mockMvc.perform(get("/api/matriculas/verificar")
                .param("idEstudiante", "1")
                .param("idCurso", "100"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(matriculaRepository, times(1)).existsByIdEstudianteAndIdCurso(1, 100);
    }
}
