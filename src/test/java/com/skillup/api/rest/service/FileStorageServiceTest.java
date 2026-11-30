package com.skillup.api.rest.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import com.skillup.api.rest.model.ArchivoAlmacenado;
import com.skillup.api.rest.repository.ArchivoAlmacenadoRepository;

/**
 * Suite de pruebas unitarias para validar el comportamiento de File Storage Service.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@ExtendWith(MockitoExtension.class)
public class FileStorageServiceTest {

    /** Dependencia o dato de prueba para archivo repository. */
    @Mock
    private ArchivoAlmacenadoRepository archivoRepository;

    /** Dependencia o dato de prueba para file storage service. */
    @InjectMocks
    private FileStorageService fileStorageService;

    /**
     * Caso de prueba: STORAGE-01: Guarda archivo PDF en BD con nombre sanitizado y Content-Type correcto.
     */
    @Test
    @DisplayName("STORAGE-01: Guarda archivo PDF en BD con nombre sanitizado y Content-Type correcto")
    void testGuardarPdfExitoso() throws Exception {
        byte[] contenido = "%PDF-1.4 demo".getBytes();
        MockMultipartFile file = new MockMultipartFile(
                "archivo", "Guia Clase 1.pdf", "application/octet-stream", contenido);

        when(archivoRepository.findByNombreArchivo("Guia_Clase_1.pdf")).thenReturn(Optional.empty());
        when(archivoRepository.save(any(ArchivoAlmacenado.class))).thenAnswer(inv -> inv.getArgument(0));

        String guardado = fileStorageService.guardarArchivo(file, "Guia Clase 1.pdf");

        assertEquals("Guia_Clase_1.pdf", guardado);
        ArgumentCaptor<ArchivoAlmacenado> captor = ArgumentCaptor.forClass(ArchivoAlmacenado.class);
        verify(archivoRepository).save(captor.capture());
        assertEquals("application/pdf", captor.getValue().getContentType());
        assertArrayEquals(contenido, captor.getValue().getDatos());
    }

    /**
     * Caso de prueba: STORAGE-02: Detecta correctamente Content-Type para Word (.docx), Excel (.xlsx), PNG y VTT.
     */
    @Test
    @DisplayName("STORAGE-02: Detecta correctamente Content-Type para Word (.docx), Excel (.xlsx), PNG y VTT")
    void testResolverContentTypes() {
        assertEquals(
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                fileStorageService.resolverContentType("tarea.docx", null));
        assertEquals(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                fileStorageService.resolverContentType("notas.xlsx", null));
        assertEquals("image/png", fileStorageService.resolverContentType("comprobante.png", null));
        assertEquals("text/vtt; charset=UTF-8", fileStorageService.resolverContentType("sub.vtt", null));
    }

    /**
     * Caso de prueba: STORAGE-03: Previene Path Traversal al sanitizar nombres de archivo.
     */
    @Test
    @DisplayName("STORAGE-03: Previene Path Traversal al sanitizar nombres de archivo")
    void testSanitizarPathTraversal() {
        String safe = fileStorageService.sanitizarNombreArchivo("../../etc/mi archivo.png");
        assertEquals("mi_archivo.png", safe);
    }

    /**
     * Caso de prueba: STORAGE-04: Rechaza archivo vacío.
     */
    @Test
    @DisplayName("STORAGE-04: Rechaza archivo vacío")
    void testRechazarArchivoVacio() {
        MockMultipartFile empty = new MockMultipartFile("archivo", "vacio.pdf", "application/pdf", new byte[0]);
        assertThrows(IllegalArgumentException.class, () -> fileStorageService.guardarArchivo(empty, "vacio.pdf"));
    }

    /**
     * Caso de prueba: STORAGE-05: Recupera archivo almacenado desde repositorio por nombre.
     */
    @Test
    @DisplayName("STORAGE-05: Recupera archivo almacenado desde repositorio por nombre")
    void testObtenerArchivo() {
        ArchivoAlmacenado entidad = new ArchivoAlmacenado();
        entidad.setNombreArchivo("curso.jpg");
        entidad.setContentType("image/jpeg");
        entidad.setDatos(new byte[] { 1, 2, 3 });

        when(archivoRepository.findByNombreArchivo("curso.jpg")).thenReturn(Optional.of(entidad));

        Optional<ArchivoAlmacenado> result = fileStorageService.obtenerArchivo("curso.jpg");
        assertTrue(result.isPresent());
        assertEquals("image/jpeg", result.get().getContentType());
    }

    /**
     * Caso de prueba: STORAGE-06: Subir archivo con nombre existente NO sobrescribe el original sino que genera nombre único.
     */
    @Test
    @DisplayName("STORAGE-06: Subir archivo con nombre existente NO sobrescribe el original sino que genera nombre único")
    void testNoSobrescribirArchivoExistente() throws Exception {
        ArchivoAlmacenado existente = new ArchivoAlmacenado();
        existente.setIdArchivo(99L);
        existente.setNombreArchivo("portada.png");

        when(archivoRepository.findByNombreArchivo("portada.png")).thenReturn(Optional.of(existente));
        when(archivoRepository.findByNombreArchivo(org.mockito.ArgumentMatchers.argThat(name -> name != null && !name.equals("portada.png"))))
                .thenReturn(Optional.empty());
        when(archivoRepository.save(any(ArchivoAlmacenado.class))).thenAnswer(inv -> inv.getArgument(0));

        MockMultipartFile nuevo = new MockMultipartFile("archivo", "portada.png", "image/png", new byte[] { 9, 8, 7 });
        String nombreGuardado = fileStorageService.guardarArchivo(nuevo, "portada.png");

        assertNotEquals("portada.png", nombreGuardado);
        assertTrue(nombreGuardado.endsWith("_portada.png"));

        ArgumentCaptor<ArchivoAlmacenado> captor = ArgumentCaptor.forClass(ArchivoAlmacenado.class);
        verify(archivoRepository).save(captor.capture());
        assertNull(captor.getValue().getIdArchivo());
        assertEquals(nombreGuardado, captor.getValue().getNombreArchivo());
    }

    /**
     * Caso de prueba: STORAGE-07: Rechaza extensiones peligrosas o no permitidas (.html, .svg, .exe).
     */
    @Test
    @DisplayName("STORAGE-07: Rechaza extensiones peligrosas o no permitidas (.html, .svg, .exe)")
    void testRechazarExtensionesPeligrosas() {
        MockMultipartFile htmlFile = new MockMultipartFile("archivo", "xss.html", "text/html", "<script>alert(1)</script>".getBytes());
        MockMultipartFile svgFile = new MockMultipartFile("archivo", "vector.svg", "image/svg+xml", "<svg></svg>".getBytes());
        MockMultipartFile exeFile = new MockMultipartFile("archivo", "payload.exe", "application/octet-stream", new byte[] { 1, 2 });

        assertThrows(IllegalArgumentException.class, () -> fileStorageService.guardarArchivo(htmlFile, "xss.html"));
        assertThrows(IllegalArgumentException.class, () -> fileStorageService.guardarArchivo(svgFile, "vector.svg"));
        assertThrows(IllegalArgumentException.class, () -> fileStorageService.guardarArchivo(exeFile, "payload.exe"));
    }

    /**
     * Caso de prueba: STORAGE-08 [H08]: Colisión de nombre en comprobante conserva el prefijo pago_.
     */
    @Test
    @DisplayName("STORAGE-08 [H08]: Colisión de nombre en comprobante conserva el prefijo pago_")
    void testColisionComprobanteConservaPrefijoPago() throws Exception {
        ArchivoAlmacenado existente = new ArchivoAlmacenado();
        existente.setNombreArchivo("pago_123_voucher.png");

        when(archivoRepository.findByNombreArchivo("pago_123_voucher.png")).thenReturn(Optional.of(existente));
        when(archivoRepository.findByNombreArchivo(org.mockito.ArgumentMatchers.argThat(
                name -> name != null && !name.equals("pago_123_voucher.png"))))
                .thenReturn(Optional.empty());
        when(archivoRepository.save(any(ArchivoAlmacenado.class))).thenAnswer(inv -> inv.getArgument(0));

        MockMultipartFile nuevo = new MockMultipartFile("archivo", "voucher.png", "image/png", new byte[] { 1, 2 });
        String nombreGuardado = fileStorageService.guardarArchivo(nuevo, "pago_123_voucher.png");

        assertTrue(nombreGuardado.startsWith("pago_"));
        assertNotEquals("pago_123_voucher.png", nombreGuardado);
    }
}
