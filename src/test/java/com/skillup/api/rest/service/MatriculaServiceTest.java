package com.skillup.api.rest.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;

/**
 * Suite de pruebas unitarias para validar el comportamiento de Matricula Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@ExtendWith(MockitoExtension.class)
public class MatriculaServiceTest {

    /** Dependencia o dato de prueba para entity manager. */
    @Mock
    private EntityManager entityManager;

    /** Dependencia o dato de prueba para stored procedure query. */
    @Mock
    private StoredProcedureQuery storedProcedureQuery;

    /** Dependencia o dato de prueba para matricula service. */
    @InjectMocks
    private MatriculaService matriculaService;

    /**
     * Caso de prueba: CP-MATRICULA-01: Insertar matrícula delega al SP_InsertMatricula con parámetros.
     */
    @Test
    @DisplayName("CP-MATRICULA-01: Insertar matrícula delega al SP_InsertMatricula con parámetros")
    void testInsertarMatricula_Exitoso() {
        when(entityManager.createStoredProcedureQuery("SP_InsertMatricula")).thenReturn(storedProcedureQuery);

        matriculaService.insertarMatricula(10, 5);

        verify(entityManager).createStoredProcedureQuery("SP_InsertMatricula");
        verify(storedProcedureQuery).registerStoredProcedureParameter("id_estudiante", Integer.class, ParameterMode.IN);
        verify(storedProcedureQuery).registerStoredProcedureParameter("id_curso", Integer.class, ParameterMode.IN);
        verify(storedProcedureQuery).setParameter("id_estudiante", 10);
        verify(storedProcedureQuery).setParameter("id_curso", 5);
        verify(storedProcedureQuery).execute();
    }

    /**
     * Caso de prueba: CP-MATRICULA-02 [Negativo]: Falla en ejecución de SP_InsertMatricula propaga RuntimeException.
     */
    @Test
    @DisplayName("CP-MATRICULA-02 [Negativo]: Falla en ejecución de SP_InsertMatricula propaga RuntimeException")
    void testInsertarMatricula_ErrorBD() {
        when(entityManager.createStoredProcedureQuery("SP_InsertMatricula")).thenReturn(storedProcedureQuery);
        doThrow(new RuntimeException("Error en base de datos al matricular")).when(storedProcedureQuery).execute();

        assertThrows(RuntimeException.class, () -> {
            matriculaService.insertarMatricula(10, 5);
        });
    }
}
