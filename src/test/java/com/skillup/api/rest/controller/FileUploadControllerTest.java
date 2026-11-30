package com.skillup.api.rest.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.skillup.api.rest.config.JwtAuthFilter;
import com.skillup.api.rest.model.ArchivoAlmacenado;
import com.skillup.api.rest.repository.SolicitudPagoRepository;
import com.skillup.api.rest.service.FileStorageService;
import com.skillup.api.rest.service.JwtTokenService.JwtClaims;

/**
 * Suite de pruebas unitarias para validar el comportamiento de File Upload Controller.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@ExtendWith(MockitoExtension.class)
public class FileUploadControllerTest {

    /** Dependencia o dato de prueba para mock mvc. */
    private MockMvc mockMvc;

    /** Dependencia o dato de prueba para file storage service. */
    @Mock
    private FileStorageService fileStorageService;

    /** Dependencia o dato de prueba para solicitud pago repository. */
    @Mock
    private SolicitudPagoRepository solicitudPagoRepository;

    /** Dependencia o dato de prueba para controller. */
    @InjectMocks
    private FileUploadController controller;

    /**
     * Prueba unitaria: Asigna up.
     */
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        lenient().when(fileStorageService.sanitizarNombreArchivo(anyString()))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    /**
     * Caso de prueba: UPLOAD-01 [H08]: Comprobante pago_* exige autenticación (401) y ownership de estudiante/admin (403/200).
     */
    @Test
    @DisplayName("UPLOAD-01 [H08]: Comprobante pago_* exige autenticación (401) y ownership de estudiante/admin (403/200)")
    void testComprobantePrivadoControlAccesoYCache() throws Exception {
        ArchivoAlmacenado voucher = new ArchivoAlmacenado();
        voucher.setNombreArchivo("pago_123_voucher.png");
        voucher.setContentType("image/png");
        voucher.setDatos(new byte[] { 1, 2, 3 });

        lenient().when(fileStorageService.obtenerArchivo("pago_123_voucher.png"))
                .thenReturn(Optional.of(voucher));

        // 1. Sin claims -> 401
        mockMvc.perform(get("/uploads/pago_123_voucher.png"))
                .andExpect(status().isUnauthorized());

        // 2. Estudiante ajeno -> 403
        JwtClaims otroEst = new JwtClaims(1, 10, "otro@skillup.pe", "estudiante", 99, 9999999999L);
        when(solicitudPagoRepository.existsByIdEstudianteAndImagenComprobanteContainingIgnoreCase(99, "pago_123_voucher.png"))
                .thenReturn(false);

        mockMvc.perform(get("/uploads/pago_123_voucher.png")
                        .requestAttr(JwtAuthFilter.ATTR_JWT_CLAIMS, otroEst))
                .andExpect(status().isForbidden());

        // 3. Estudiante dueño -> 200 + Cache-Control private, no-store
        JwtClaims duenio = new JwtClaims(2, 20, "duenio@skillup.pe", "estudiante", 50, 9999999999L);
        when(solicitudPagoRepository.existsByIdEstudianteAndImagenComprobanteContainingIgnoreCase(50, "pago_123_voucher.png"))
                .thenReturn(true);

        mockMvc.perform(get("/uploads/pago_123_voucher.png")
                        .requestAttr(JwtAuthFilter.ATTR_JWT_CLAIMS, duenio))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("private")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("inline")))
                .andExpect(content().bytes(new byte[] { 1, 2, 3 }));

        // 4. Admin -> 200
        JwtClaims admin = new JwtClaims(3, 30, "admin@skillup.edu.pe", "admin", null, 9999999999L);
        mockMvc.perform(get("/uploads/pago_123_voucher.png")
                        .requestAttr(JwtAuthFilter.ATTR_JWT_CLAIMS, admin))
                .andExpect(status().isOk());
    }

    /**
     * Caso de prueba: UPLOAD-02 [H13]: Fuerza Content-Disposition attachment para archivos .docx y permite inline en .png público.
     */
    @Test
    @DisplayName("UPLOAD-02 [H13]: Fuerza Content-Disposition attachment para archivos .docx y permite inline en .png público")
    void testContentDispositionPorTipoArchivo() throws Exception {
        ArchivoAlmacenado docx = new ArchivoAlmacenado();
        docx.setNombreArchivo("123_guia.docx");
        docx.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        docx.setDatos(new byte[] { 4, 5 });
        when(fileStorageService.obtenerArchivo("123_guia.docx")).thenReturn(Optional.of(docx));

        mockMvc.perform(get("/uploads/123_guia.docx"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("attachment")));

        ArchivoAlmacenado png = new ArchivoAlmacenado();
        png.setNombreArchivo("portada.png");
        png.setContentType("image/png");
        png.setDatos(new byte[] { 6, 7 });
        when(fileStorageService.obtenerArchivo("portada.png")).thenReturn(Optional.of(png));

        mockMvc.perform(get("/uploads/portada.png"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("inline")))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("public")));
    }
}
