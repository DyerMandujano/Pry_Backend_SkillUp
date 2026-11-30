package com.skillup.api.rest.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;

import com.skillup.api.rest.config.JwtAuthFilter;
import com.skillup.api.rest.model.Curso;
import com.skillup.api.rest.model.Evaluacion;
import com.skillup.api.rest.model.Leccion;
import com.skillup.api.rest.model.OpcionPregunta;
import com.skillup.api.rest.model.PreguntaEvaluacion;
import com.skillup.api.rest.model.Seccion;
import com.skillup.api.rest.repository.CursoRepository;
import com.skillup.api.rest.repository.EvaluacionRepository;
import com.skillup.api.rest.repository.LeccionReporsitory;
import com.skillup.api.rest.repository.OpcionPreguntaRepository;
import com.skillup.api.rest.repository.PreguntaEvaluacionRepository;
import com.skillup.api.rest.repository.SeccionRepository;
import com.skillup.api.rest.service.JwtTokenService.JwtClaims;

@ExtendWith(MockitoExtension.class)
public class DocenteOwnershipServiceTest {

    @Mock
    private CursoRepository cursoRepository;

    @Mock
    private SeccionRepository seccionRepository;

    @Mock
    private LeccionReporsitory leccionRepository;

    @Mock
    private EvaluacionRepository evaluacionRepository;

    @Mock
    private PreguntaEvaluacionRepository preguntaEvaluacionRepository;

    @Mock
    private OpcionPreguntaRepository opcionPreguntaRepository;

    @InjectMocks
    private DocenteOwnershipService ownershipService;

    private MockHttpServletRequest reqDocente10;
    private MockHttpServletRequest reqDocente20;
    private MockHttpServletRequest reqAdmin;

    @BeforeEach
    void setUp() {
        reqDocente10 = new MockHttpServletRequest();
        reqDocente10.setAttribute(JwtAuthFilter.ATTR_JWT_CLAIMS,
                new JwtClaims(1, 100, "doc10@skillup.pe", "docente", 10, 9999999999L));

        reqDocente20 = new MockHttpServletRequest();
        reqDocente20.setAttribute(JwtAuthFilter.ATTR_JWT_CLAIMS,
                new JwtClaims(2, 200, "doc20@skillup.pe", "docente", 20, 9999999999L));

        reqAdmin = new MockHttpServletRequest();
        reqAdmin.setAttribute(JwtAuthFilter.ATTR_JWT_CLAIMS,
                new JwtClaims(3, 300, "admin@skillup.edu.pe", "admin", null, 9999999999L));
    }

    @Test
    @DisplayName("OWN-01: Docente solo tiene acceso a sus propios cursos; otro docente es denegado y admin pasa")
    void testAccesoACurso() {
        Curso curso = new Curso();
        curso.setIdCurso(50);
        curso.setIdDocente(10);

        when(cursoRepository.findById(50)).thenReturn(Optional.of(curso));

        assertTrue(ownershipService.tieneAccesoACurso(reqDocente10, 50));
        assertFalse(ownershipService.tieneAccesoACurso(reqDocente20, 50));
        assertTrue(ownershipService.tieneAccesoACurso(reqAdmin, 50));
    }

    @Test
    @DisplayName("OWN-02: Valida cadena completa Opcion -> Pregunta -> Evaluacion -> Seccion -> Curso")
    void testCadenaCompletaDePropiedad() {
        Curso curso = new Curso();
        curso.setIdCurso(50);
        curso.setIdDocente(10);

        Seccion seccion = new Seccion();
        seccion.setIdSeccion(5);
        seccion.setIdCurso(50);

        Leccion leccion = new Leccion();
        leccion.setIdLeccion(500);
        leccion.setIdSeccion(5);

        Evaluacion eval = new Evaluacion();
        eval.setIdEvaluacion(70);
        eval.setIdSeccion(5);

        PreguntaEvaluacion preg = new PreguntaEvaluacion();
        preg.setIdPregunta(700);
        preg.setEvaluacion(eval);

        OpcionPregunta opc = new OpcionPregunta();
        opc.setIdOpcPregunta(7000);
        opc.setPregEvaluacion(preg);

        when(cursoRepository.findById(50)).thenReturn(Optional.of(curso));
        when(seccionRepository.findById(5)).thenReturn(Optional.of(seccion));
        when(leccionRepository.findById(500)).thenReturn(Optional.of(leccion));
        when(evaluacionRepository.findById(70)).thenReturn(Optional.of(eval));
        when(preguntaEvaluacionRepository.findById(700)).thenReturn(Optional.of(preg));
        when(opcionPreguntaRepository.findById(7000)).thenReturn(Optional.of(opc));

        assertTrue(ownershipService.tieneAccesoALeccion(reqDocente10, 500));
        assertFalse(ownershipService.tieneAccesoALeccion(reqDocente20, 500));

        assertTrue(ownershipService.tieneAccesoAOpcion(reqDocente10, 7000));
        assertFalse(ownershipService.tieneAccesoAOpcion(reqDocente20, 7000));
    }
}
