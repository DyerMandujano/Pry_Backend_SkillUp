package com.skillup.api.rest.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.skillup.api.rest.model.Estudiante;
import com.skillup.api.rest.repository.EstudianteRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.StoredProcedureQuery;

/**
 * Suite de pruebas unitarias para validar el comportamiento de Estudiante Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@ExtendWith(MockitoExtension.class)
public class EstudianteServiceTest {

    /** Dependencia o dato de prueba para estudiante repository. */
    @Mock
    private EstudianteRepository estudianteRepository;

    /** Dependencia o dato de prueba para entity manager. */
    @Mock
    private EntityManager entityManager;

    /** Dependencia o dato de prueba para stored procedure query. */
    @Mock
    private StoredProcedureQuery storedProcedureQuery;

    /** Dependencia o dato de prueba para estudiante service. */
    @InjectMocks
    private EstudianteService estudianteService;

    /** Dependencia o dato de prueba para estudiante prueba. */
    private Estudiante estudiantePrueba;

    /**
     * Prueba unitaria: Asigna up.
     */
    @BeforeEach
    void setUp() {
        estudiantePrueba = new Estudiante();
        estudiantePrueba.setIdEstudiante(1);
        estudiantePrueba.setIdPersona(10);
        estudiantePrueba.setNivelEducativo("Universitario");
        estudiantePrueba.setEstado(1);
    }

    /**
     * Caso de prueba: CP-ESTUDIANTE-01: Obtener estudiante por ID existente retorna la entidad correspondiente.
     */
    @Test
    @DisplayName("CP-ESTUDIANTE-01: Obtener estudiante por ID existente retorna la entidad correspondiente")
    void testObtenerEstudiante_Existente() {
        when(entityManager.find(Estudiante.class, 1)).thenReturn(estudiantePrueba);

        Estudiante resultado = estudianteService.obtenerEstudiante(1);

        assertNotNull(resultado);
        assertEquals(1, resultado.getIdEstudiante());
        assertEquals("Universitario", resultado.getNivelEducativo());
        verify(entityManager).find(Estudiante.class, 1);
    }

    /**
     * Caso de prueba: CP-ESTUDIANTE-02 [Negativo]: Obtener estudiante inexistente arroja RuntimeException controlada.
     */
    @Test
    @DisplayName("CP-ESTUDIANTE-02 [Negativo]: Obtener estudiante inexistente arroja RuntimeException controlada")
    void testObtenerEstudiante_NoEncontrado() {
        when(entityManager.find(Estudiante.class, 99)).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            estudianteService.obtenerEstudiante(99);
        });

        assertEquals("Estudiante no encontrado con ID: 99", ex.getMessage());
        verify(entityManager).find(Estudiante.class, 99);
    }

    /**
     * Caso de prueba: CP-ESTUDIANTE-03: Listar estudiantes ejecuta SP dbo.SP_ListarEstudiante y retorna lista.
     */
    @Test
    @DisplayName("CP-ESTUDIANTE-03: Listar estudiantes ejecuta SP dbo.SP_ListarEstudiante y retorna lista")
    @SuppressWarnings("unchecked")
    void testListarEstudiantes_Exitoso() {
        List<Estudiante> mockLista = Arrays.asList(estudiantePrueba);
        when(entityManager.createStoredProcedureQuery("dbo.SP_ListarEstudiante", Estudiante.class))
                .thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.getResultList()).thenReturn(mockLista);

        List<Estudiante> resultado = estudianteService.listarEstudiantes();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Universitario", resultado.get(0).getNivelEducativo());
        verify(entityManager).createStoredProcedureQuery("dbo.SP_ListarEstudiante", Estudiante.class);
        verify(storedProcedureQuery).getResultList();
    }
}
