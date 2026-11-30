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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.skillup.api.rest.config.JwtAuthFilter;
import com.skillup.api.rest.model.Leccion;
import com.skillup.api.rest.service.DocenteOwnershipService;
import com.skillup.api.rest.service.JwtTokenService.JwtClaims;
import com.skillup.api.rest.service.LeccionService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Suite de pruebas unitarias para validar el comportamiento de Leccion Controller.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@ExtendWith(MockitoExtension.class)
public class LeccionControllerTest {

    /** Dependencia o dato de prueba para mock mvc. */
    private MockMvc mockMvc;

    /** Dependencia o dato de prueba para leccion service. */
    @Mock
    private LeccionService leccionService;

    /** Dependencia o dato de prueba para docente ownership service. */
    @Mock
    private DocenteOwnershipService docenteOwnershipService;

    /** Dependencia o dato de prueba para controller. */
    @InjectMocks
    private LeccionController controller;

    /**
     * Prueba unitaria: Asigna up.
     */
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    /**
     * Caso de prueba: REST-LEC-01: GET /api/lecciones/seccion/{idSeccion} retorna lecciones.
     */
    @Test
    @DisplayName("REST-LEC-01: GET /api/lecciones/seccion/{idSeccion} retorna lecciones")
    void testListarPorSeccion() throws Exception {
        Leccion lec = new Leccion();
        lec.setIdLeccion(1);
        lec.setNombreLeccion("Introducción");

        when(leccionService.listarLeccionesPorSeccion(5)).thenReturn(List.of(lec));

        mockMvc.perform(get("/api/lecciones/seccion/{idSeccion}", 5)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idLeccion").value(1))
                .andExpect(jsonPath("$[0].nombreLeccion").value("Introducción"));

        verify(leccionService, times(1)).listarLeccionesPorSeccion(5);
    }

    /**
     * Caso de prueba: REST-LEC-02: GET /api/lecciones/{id} retorna lección si existe o 404 si no.
     */
    @Test
    @DisplayName("REST-LEC-02: GET /api/lecciones/{id} retorna lección si existe o 404 si no")
    void testObtenerPorId() throws Exception {
        Leccion lec = new Leccion();
        lec.setIdLeccion(10);
        lec.setNombreLeccion("Variables y Tipos");

        when(leccionService.obtenerLeccionPorId(10)).thenReturn(lec);
        when(leccionService.obtenerLeccionPorId(99)).thenReturn(null);

        mockMvc.perform(get("/api/lecciones/{id}", 10))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idLeccion").value(10));

        mockMvc.perform(get("/api/lecciones/{id}", 99))
                .andExpect(status().isNotFound());
    }

    /**
     * Caso de prueba: REST-LEC-03: POST /api/lecciones crea lección con datos multipart.
     */
    @Test
    @DisplayName("REST-LEC-03: POST /api/lecciones crea lección con datos multipart")
    void testInsertar() throws Exception {
        MockMultipartFile leccionPart = new MockMultipartFile(
                "leccion",
                "",
                "application/json",
                "{\"nombreLeccion\":\"POO en Java\",\"idSeccion\":2}".getBytes()
        );

        doNothing().when(leccionService).insertarLeccion(any(Leccion.class));

        mockMvc.perform(multipart("/api/lecciones")
                .file(leccionPart))
                .andExpect(status().isCreated())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Lección creada correctamente")));

        verify(leccionService, times(1)).insertarLeccion(any(Leccion.class));
    }

    /**
     * Caso de prueba: REST-LEC-04: DELETE /api/lecciones/{id} elimina lección.
     */
    @Test
    @DisplayName("REST-LEC-04: DELETE /api/lecciones/{id} elimina lección")
    void testEliminar() throws Exception {
        doNothing().when(leccionService).eliminarLeccion(1);

        mockMvc.perform(delete("/api/lecciones/{id}", 1))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Lección eliminada correctamente")));

        verify(leccionService, times(1)).eliminarLeccion(1);
    }

    /**
     * Caso de prueba: REST-LEC-05 [H21]: Valida allowlist HTTPS de YouTube y extrae videoId estricto.
     */
    @Test
    @DisplayName("REST-LEC-05 [H21]: Valida allowlist HTTPS de YouTube y extrae videoId estricto")
    void testYoutubeAllowlistYVideoIdEstricto() {
        assertTrue(controller.esUrlYouTubePermitida("https://www.youtube.com/api/timedtext?v=dQw4w9WgXcQ"));
        assertTrue(controller.esUrlYouTubePermitida("https://rr1---sn.googlevideo.com/videoplayback"));

        assertFalse(controller.esUrlYouTubePermitida("http://www.youtube.com/api/timedtext"));
        assertFalse(controller.esUrlYouTubePermitida("http://169.254.169.254/latest/meta-data"));
        assertFalse(controller.esUrlYouTubePermitida("https://evil.com/youtube.com"));
        assertFalse(controller.esUrlYouTubePermitida("https://youtube.com.evil.com/timedtext"));
        assertFalse(controller.esUrlYouTubePermitida("https://youtube.com@evil.com/timedtext"));

        assertEquals("dQw4w9WgXcQ", controller.extraerVideoId("https://www.youtube.com/watch?v=dQw4w9WgXcQ"));
        assertNull(controller.extraerVideoId("https://www.youtube.com/watch?v=abc\"injected"));
    }

    /**
     * Caso de prueba: REST-LEC-06 [Ownership]: Bloquea con 403 modificar transcripción o eliminar lección de otro docente.
     */
    @Test
    @DisplayName("REST-LEC-06 [Ownership]: Bloquea con 403 modificar transcripción o eliminar lección de otro docente")
    void testDocenteAjenoNoPuedeEditarTranscripcionNiEliminarLeccion() throws Exception {
        JwtClaims otroDocente = new JwtClaims(2, 200, "doc20@skillup.pe", "docente", 20, 9999999999L);
        when(docenteOwnershipService.tieneAccesoALeccion(any(), eq(1))).thenReturn(false);

        mockMvc.perform(put("/api/lecciones/{id}/transcripcion", 1)
                .requestAttr(JwtAuthFilter.ATTR_JWT_CLAIMS, otroDocente)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"transcripcionTexto\":\"hack\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/lecciones/{id}", 1)
                .requestAttr(JwtAuthFilter.ATTR_JWT_CLAIMS, otroDocente))
                .andExpect(status().isForbidden());
    }
}
