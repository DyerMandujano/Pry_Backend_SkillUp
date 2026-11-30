package com.skillup.api.rest.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Collections;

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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillup.api.rest.config.JwtAuthFilter;
import com.skillup.api.rest.model.Curso;
import com.skillup.api.rest.service.CursoService;
import com.skillup.api.rest.service.DocenteOwnershipService;
import com.skillup.api.rest.service.JwtTokenService.JwtClaims;

/**
 * Suite de pruebas unitarias para validar el comportamiento de Curso Controller.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@ExtendWith(MockitoExtension.class)
public class CursoControllerTest {

    /** Dependencia o dato de prueba para mock mvc. */
    private MockMvc mockMvc;

    /** Dependencia o dato de prueba para curso service. */
    @Mock
    private CursoService cursoService;

    /** Dependencia o dato de prueba para docente ownership service. */
    @Mock
    private DocenteOwnershipService docenteOwnershipService;

    /** Dependencia o dato de prueba para curso controller. */
    @InjectMocks
    private CursoController cursoController;

    /** Dependencia o dato de prueba para object mapper. */
    private ObjectMapper objectMapper;
    /** Dependencia o dato de prueba para curso. */
    private Curso curso;

    /**
     * Prueba unitaria: Asigna up.
     */
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(cursoController).build();
        objectMapper = new ObjectMapper();

        curso = new Curso();
        curso.setIdCurso(1);
        curso.setNombreCurso("Curso Spring Boot REST");
        curso.setEstado(1);
    }

    /**
     * Caso de prueba: REST-CURSO-01: GET /api/cursos retorna 200 OK con lista de cursos.
     */
    @Test
    @DisplayName("REST-CURSO-01: GET /api/cursos retorna 200 OK con lista de cursos")
    void testListarCursos() throws Exception {
        when(cursoService.listarCursos()).thenReturn(Collections.singletonList(curso));

        mockMvc.perform(get("/api/cursos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idCurso").value(1))
                .andExpect(jsonPath("$[0].nombreCurso").value("Curso Spring Boot REST"));
    }

    /**
     * Caso de prueba: REST-CURSO-02: GET /api/cursos/{id} retorna curso correspondiente.
     */
    @Test
    @DisplayName("REST-CURSO-02: GET /api/cursos/{id} retorna curso correspondiente")
    void testObtenerCursoPorId() throws Exception {
        when(cursoService.obtenerCursoPorId(1)).thenReturn(curso);

        mockMvc.perform(get("/api/cursos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCurso").value(1))
                .andExpect(jsonPath("$.nombreCurso").value("Curso Spring Boot REST"));
    }

    /**
     * Caso de prueba: REST-CURSO-03: POST /api/cursos registra nuevo curso.
     */
    @Test
    @DisplayName("REST-CURSO-03: POST /api/cursos registra nuevo curso")
    void testInsertarCurso() throws Exception {
        mockMvc.perform(post("/api/cursos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(curso)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Curso registrado correctamente")));

        verify(cursoService).insertarCurso(any(Curso.class));
    }

    /**
     * Caso de prueba: REST-CURSO-04: PUT /api/cursos/{id} actualiza curso.
     */
    @Test
    @DisplayName("REST-CURSO-04: PUT /api/cursos/{id} actualiza curso")
    void testActualizarCurso() throws Exception {
        mockMvc.perform(put("/api/cursos/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(curso)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Curso actualizado correctamente")));

        verify(cursoService).actualizarCurso(any(Curso.class));
    }

    /**
     * Caso de prueba: REST-CURSO-05: DELETE /api/cursos/{id} elimina curso.
     */
    @Test
    @DisplayName("REST-CURSO-05: DELETE /api/cursos/{id} elimina curso")
    void testEliminarCurso() throws Exception {
        mockMvc.perform(delete("/api/cursos/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Curso eliminado correctamente")));

        verify(cursoService).eliminarCurso(1);
    }

    /**
     * Caso de prueba: REST-CURSO-06 [Ownership]: Bloquea con 403 cuando un docente intenta editar o eliminar curso de otro docente.
     */
    @Test
    @DisplayName("REST-CURSO-06 [Ownership]: Bloquea con 403 cuando un docente intenta editar o eliminar curso de otro docente")
    void testDocenteAjenoBloqueadoCon403() throws Exception {
        JwtClaims otroDocente = new JwtClaims(2, 200, "doc20@skillup.pe", "docente", 20, 9999999999L);
        when(docenteOwnershipService.tieneAccesoACurso(any(), eq(1))).thenReturn(false);

        mockMvc.perform(put("/api/cursos/1")
                .requestAttr(JwtAuthFilter.ATTR_JWT_CLAIMS, otroDocente)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(curso)))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/cursos/1")
                .requestAttr(JwtAuthFilter.ATTR_JWT_CLAIMS, otroDocente))
                .andExpect(status().isForbidden());
    }
}
