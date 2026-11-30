package com.skillup.api.rest.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.skillup.api.rest.model.Persona;
import com.skillup.api.rest.repository.PersonaRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;

@ExtendWith(MockitoExtension.class)
public class UsuarioServiceTest {

    @Mock
    private PersonaRepository personaRepository;

    @Mock
    private EntityManager entityManager;

    @Mock
    private StoredProcedureQuery storedProcedureQuery;

    @InjectMocks
    private UsuarioService usuarioService;

    private Persona persona;

    @BeforeEach
    void setUp() {
        persona = new Persona();
        persona.setIdPersona(10);
        persona.setNombres("Carlos");
        persona.setApellidos("García");
        persona.setDni("87654321");
        // Fecha válida con más de 12 años de edad (año 2000)
        persona.setFechaDeNacimiento(java.sql.Date.valueOf("2000-01-01"));
        persona.setGenero("M");
        persona.setEstado(1);
    }

    @Test
    @DisplayName("CP-USUARIO-01: Obtener perfil ejecuta SP_BuscarPersonaPorID y retorna persona")
    @SuppressWarnings("unchecked")
    void testObtenerPerfil_Exitoso() {
        when(entityManager.createStoredProcedureQuery("dbo.SP_BuscarPersonaPorID", Persona.class))
                .thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.getResultList()).thenReturn(Collections.singletonList(persona));

        Persona resultado = usuarioService.obtenerPerfil(10);

        assertNotNull(resultado);
        assertEquals(10, resultado.getIdPersona());
        assertEquals("Carlos", resultado.getNombres());

        verify(storedProcedureQuery).registerStoredProcedureParameter("id", Integer.class, ParameterMode.IN);
        verify(storedProcedureQuery).setParameter("id", 10);
    }

    @Test
    @DisplayName("CP-USUARIO-02 [Negativo]: Obtener perfil con ID inexistente lanza RuntimeException")
    @SuppressWarnings("unchecked")
    void testObtenerPerfil_NoEncontrado() {
        when(entityManager.createStoredProcedureQuery("dbo.SP_BuscarPersonaPorID", Persona.class))
                .thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.getResultList()).thenReturn(Collections.emptyList());

        assertThrows(RuntimeException.class, () -> {
            usuarioService.obtenerPerfil(999);
        });
    }

    @Test
    @DisplayName("CP-USUARIO-03: Actualizar perfil ejecuta SP_UpdatePersonaPorID")
    void testActualizarPerfil_Exitoso() {
        when(entityManager.createStoredProcedureQuery("dbo.SP_UpdatePersonaPorID"))
                .thenReturn(storedProcedureQuery);

        usuarioService.actualizarPerfil(10, persona);

        verify(storedProcedureQuery).setParameter("id", 10);
        verify(storedProcedureQuery).setParameter("nombres", "Carlos");
        verify(storedProcedureQuery).setParameter("apellidos", "García");
        verify(storedProcedureQuery).setParameter("dni", "87654321");
        verify(storedProcedureQuery).execute();
    }

    @Test
    @DisplayName("CP-USUARIO-04 [Negativo]: Actualizar perfil con nombre vacío lanza RuntimeException")
    void testActualizarPerfil_NombreVacio() {
        persona.setNombres("");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            usuarioService.actualizarPerfil(10, persona);
        });
        assertEquals("El nombre no puede estar vacío", ex.getMessage());
    }

    @Test
    @DisplayName("CP-USUARIO-04B [Negativo]: Actualizar perfil con fecha menor a 12 años lanza RuntimeException")
    void testActualizarPerfil_FechaMenorDeEdad() {
        persona.setFechaDeNacimiento(new Date()); // Fecha de hoy (0 años)

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            usuarioService.actualizarPerfil(10, persona);
        });
        assertEquals("La fecha de nacimiento no puede ser la fecha actual ni una fecha futura, y debe tener al menos 12 años de edad.", ex.getMessage());
    }

    @Test
    @DisplayName("CP-USUARIO-05: Listar todas las personas ejecuta SP_ListarPersonas")
    @SuppressWarnings("unchecked")
    void testListarTodasLasPersonas() {
        when(entityManager.createStoredProcedureQuery("dbo.SP_ListarPersonas", Persona.class))
                .thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.getResultList()).thenReturn(Collections.singletonList(persona));

        List<Persona> resultado = usuarioService.listarTodasLasPersonas();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Carlos", resultado.get(0).getNombres());
    }

    @Test
    @DisplayName("CP-USUARIO-06 [H10]: Editar perfil preserva estado inactivo (0) aunque cliente envíe estado=1")
    void testActualizarPerfil_PreservaEstadoInactivo() {
        Persona personaDeshabilitada = new Persona();
        personaDeshabilitada.setIdPersona(10);
        personaDeshabilitada.setDni("87654321");
        personaDeshabilitada.setEstado(0);

        persona.setEstado(1); // Intento del cliente de reactivarse

        when(personaRepository.findById(10)).thenReturn(Optional.of(personaDeshabilitada));
        when(entityManager.createStoredProcedureQuery("dbo.SP_UpdatePersonaPorID"))
                .thenReturn(storedProcedureQuery);

        usuarioService.actualizarPerfil(10, persona);

        verify(storedProcedureQuery).setParameter("estado", 0);
        verify(storedProcedureQuery).execute();
    }
}
