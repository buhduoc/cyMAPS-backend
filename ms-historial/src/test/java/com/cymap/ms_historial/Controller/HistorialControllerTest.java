package com.cymap.ms_historial.Controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cymap.ms_historial.Assamblers.HistorialModelAssamblers;
import com.cymap.ms_historial.exception.GlobalExceptionHandler;
import com.cymap.ms_historial.controller.historialController;
import com.cymap.ms_historial.model.historialModel;
import com.cymap.ms_historial.service.historialService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class HistorialControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private historialService service;

    @Mock
    private HistorialModelAssamblers assembler;

    @BeforeEach
    void configurarMockMvc() {

        historialController controller =
                new historialController(service, assembler);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();
    }

    private historialModel crearHistorialValido() {

        historialModel historial = new historialModel();
        historial.setId(1L);
        historial.setUsuarioId(1L);
        historial.setRutaId(2L);
        historial.setFechaRealizada("2026-07-12");
        historial.setTiempoMinutos(45);

        return historial;
    }

    // =========================================================
    // ENDPOINT 1: POST /api/historial
    // 5 TESTS
    // =========================================================

    @Test
    @DisplayName("POST /api/historial -> retorna 201")
    void crear_CuandoLosDatosSonValidos_Retorna201()
            throws Exception {

        historialModel historial = crearHistorialValido();

        when(service.registrar(
                any(historialModel.class),
                eq("Bearer token")
        )).thenReturn(historial);

        when(assembler.toModel(historial))
                .thenReturn(EntityModel.of(historial));

        mockMvc.perform(
                        post("/api/historial")
                                .header("Authorization", "Bearer token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                historial
                                        )
                                )
                )
                .andDo(print())
                .andExpect(status().isCreated());

        verify(service).registrar(
                any(historialModel.class),
                eq("Bearer token")
        );
    }

    @Test
    @DisplayName("POST /api/historial -> retorna los identificadores")
    void crear_CuandoLosDatosSonValidos_RetornaIds()
            throws Exception {

        historialModel historial = crearHistorialValido();

        when(service.registrar(
                any(historialModel.class),
                eq("Bearer token")
        )).thenReturn(historial);

        when(assembler.toModel(historial))
                .thenReturn(EntityModel.of(historial));

        mockMvc.perform(
                        post("/api/historial")
                                .header("Authorization", "Bearer token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                historial
                                        )
                                )
                )
                .andDo(print())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.usuarioId").value(1))
                .andExpect(jsonPath("$.rutaId").value(2));
    }

    @Test
    @DisplayName("POST /api/historial -> retorna fecha y tiempo")
    void crear_CuandoLosDatosSonValidos_RetornaDatosDelHistorial()
            throws Exception {

        historialModel historial = crearHistorialValido();

        when(service.registrar(
                any(historialModel.class),
                eq("Bearer token")
        )).thenReturn(historial);

        when(assembler.toModel(historial))
                .thenReturn(EntityModel.of(historial));

        mockMvc.perform(
                        post("/api/historial")
                                .header("Authorization", "Bearer token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                historial
                                        )
                                )
                )
                .andDo(print())
                .andExpect(
                        jsonPath("$.fechaRealizada")
                                .value("2026-07-12")
                )
                .andExpect(
                        jsonPath("$.tiempoMinutos")
                                .value(45)
                );
    }

    @Test
    @DisplayName("POST /api/historial -> retorna 400 sin usuarioId")
    void crear_CuandoFaltaUsuarioId_Retorna400()
            throws Exception {

        historialModel historial = crearHistorialValido();
        historial.setUsuarioId(null);

        mockMvc.perform(
                        post("/api/historial")
                                .header("Authorization", "Bearer token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                historial
                                        )
                                )
                )
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.mensaje")
                        .value("Error de validación"))
                .andExpect(jsonPath("$.errores.usuarioId").exists());

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("POST /api/historial -> retorna 400 con tiempo cero")
    void crear_CuandoTiempoEsCero_Retorna400()
            throws Exception {

        historialModel historial = crearHistorialValido();
        historial.setTiempoMinutos(0);

        mockMvc.perform(
                        post("/api/historial")
                                .header("Authorization", "Bearer token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                historial
                                        )
                                )
                )
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.errores.tiempoMinutos").exists());

        verifyNoInteractions(service);
    }

    // =========================================================
    // ENDPOINT 2: GET /api/historial/{id}
    // 5 TESTS
    // =========================================================

    @Test
    @DisplayName("GET /api/historial/{id} -> retorna 200")
    void buscarPorId_CuandoExiste_Retorna200()
            throws Exception {

        historialModel historial = crearHistorialValido();

        when(service.obtenerPorId(1L))
                .thenReturn(historial);

        when(assembler.toModel(historial))
                .thenReturn(EntityModel.of(historial));

        mockMvc.perform(get("/api/historial/1"))
                .andDo(print())
                .andExpect(status().isOk());

        verify(service).obtenerPorId(1L);
    }

    @Test
    @DisplayName("GET /api/historial/{id} -> retorna el id")
    void buscarPorId_CuandoExiste_RetornaId()
            throws Exception {

        historialModel historial = crearHistorialValido();

        when(service.obtenerPorId(1L))
                .thenReturn(historial);

        when(assembler.toModel(historial))
                .thenReturn(EntityModel.of(historial));

        mockMvc.perform(get("/api/historial/1"))
                .andDo(print())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("GET /api/historial/{id} -> retorna usuario y ruta")
    void buscarPorId_CuandoExiste_RetornaUsuarioYRuta()
            throws Exception {

        historialModel historial = crearHistorialValido();

        when(service.obtenerPorId(1L))
                .thenReturn(historial);

        when(assembler.toModel(historial))
                .thenReturn(EntityModel.of(historial));

        mockMvc.perform(get("/api/historial/1"))
                .andDo(print())
                .andExpect(jsonPath("$.usuarioId").value(1))
                .andExpect(jsonPath("$.rutaId").value(2));
    }

    @Test
    @DisplayName("GET /api/historial/{id} -> retorna fecha y tiempo")
    void buscarPorId_CuandoExiste_RetornaFechaYTiempo()
            throws Exception {

        historialModel historial = crearHistorialValido();

        when(service.obtenerPorId(1L))
                .thenReturn(historial);

        when(assembler.toModel(historial))
                .thenReturn(EntityModel.of(historial));

        mockMvc.perform(get("/api/historial/1"))
                .andDo(print())
                .andExpect(
                        jsonPath("$.fechaRealizada")
                                .value("2026-07-12")
                )
                .andExpect(
                        jsonPath("$.tiempoMinutos")
                                .value(45)
                );
    }

    @Test
    @DisplayName("GET /api/historial/{id} -> retorna 404 en JSON")
    void buscarPorId_CuandoNoExiste_Retorna404()
            throws Exception {

        when(service.obtenerPorId(99L))
                .thenReturn(null);

        mockMvc.perform(get("/api/historial/99"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.estado").value(404))
                .andExpect(
                        jsonPath("$.mensaje")
                                .value("Historial no encontrado")
                );

        verify(service).obtenerPorId(99L);
    }
}