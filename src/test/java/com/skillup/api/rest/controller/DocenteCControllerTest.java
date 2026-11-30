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

import com.skillup.api.rest.model.DocenteC;
import com.skillup.api.rest.service.DocenteCService;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Suite de pruebas unitarias para validar el comportamiento de Docente CController.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@ExtendWith(MockitoExtension.class)
public class DocenteCControllerTest {

    /** Dependencia o dato de prueba para mock mvc. */
    private MockMvc mockMvc;

    /** Dependencia o dato de prueba para docente cservice. */
    @Mock
    private DocenteCService docenteCService;

    /** Dependencia o dato de prueba para controller. */
    @InjectMocks
    private DocenteCController controller;

    /**
     * Prueba unitaria: Asigna up.
     */
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    /**
     * Caso de prueba: REST-DOCC-01: GET /api/docentess retorna lista de docentes.
     */
    @Test
    @DisplayName("REST-DOCC-01: GET /api/docentess retorna lista de docentes")
    void testListarDocentes() throws Exception {
        DocenteC doc = new DocenteC();
        doc.setIdDocente(5);
        doc.setNombres("Profesor Ana");

        when(docenteCService.listarDocentes()).thenReturn(List.of(doc));

        mockMvc.perform(get("/api/docentess")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idDocente").value(5))
                .andExpect(jsonPath("$[0].nombres").value("Profesor Ana"));

        verify(docenteCService, times(1)).listarDocentes();
    }
}
