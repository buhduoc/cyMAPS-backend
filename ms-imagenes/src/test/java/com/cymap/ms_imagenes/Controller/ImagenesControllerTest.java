package com.cymap.ms_imagenes.Controller;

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

import com.cymap.ms_imagenes.Assamblers.ImagenesModelAssamblers;
import com.cymap.ms_imagenes.Exception.GlobalExceptionHandler;
import com.cymap.ms_imagenes.controller.imagenesController;
import com.cymap.ms_imagenes.model.imagenesModel;
import com.cymap.ms_imagenes.service.imagenesService;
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
class ImagenesControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private imagenesService service;

    @Mock
    private ImagenesModelAssamblers assembler;

    @BeforeEach
    void configurarMockMvc() {

        imagenesController controller =
                new imagenesController(service, assembler);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();
    }

    private imagenesModel crearImagenValida() {

        imagenesModel imagen = new imagenesModel();
        imagen.setId(1L);
        imagen.setRutaId(2L);
        imagen.setUrlStorage(
                "https://storage.cymaps.cl/rutas/imagen-01.jpg"
        );
        imagen.setPesoKb(850);

        return imagen;
    }

    // =========================================================
    // ENDPOINT 1: POST /api/imagenes
    // =========================================================

    @Test
    @DisplayName("POST /api/imagenes -> retorna 201")
    void crear_CuandoDatosValidos_Retorna201()
            throws Exception {

        imagenesModel imagen = crearImagenValida();

        when(service.registrar(
                any(imagenesModel.class),
                eq("Bearer token")
        )).thenReturn(imagen);

        when(assembler.toModel(imagen))
                .thenReturn(EntityModel.of(imagen));

        mockMvc.perform(
                        post("/api/imagenes")
                                .header("Authorization", "Bearer token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(imagen)
                                )
                )
                .andDo(print())
                .andExpect(status().isCreated());

        verify(service).registrar(
                any(imagenesModel.class),
                eq("Bearer token")
        );
    }

    @Test
    @DisplayName("POST /api/imagenes -> retorna ID y ruta")
    void crear_CuandoDatosValidos_RetornaIdentificadores()
            throws Exception {

        imagenesModel imagen = crearImagenValida();

        when(service.registrar(
                any(imagenesModel.class),
                eq("Bearer token")
        )).thenReturn(imagen);

        when(assembler.toModel(imagen))
                .thenReturn(EntityModel.of(imagen));

        mockMvc.perform(
                        post("/api/imagenes")
                                .header("Authorization", "Bearer token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(imagen)
                                )
                )
                .andDo(print())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.rutaId").value(2));
    }

    @Test
    @DisplayName("POST /api/imagenes -> retorna URL y peso")
    void crear_CuandoDatosValidos_RetornaDatosImagen()
            throws Exception {

        imagenesModel imagen = crearImagenValida();

        when(service.registrar(
                any(imagenesModel.class),
                eq("Bearer token")
        )).thenReturn(imagen);

        when(assembler.toModel(imagen))
                .thenReturn(EntityModel.of(imagen));

        mockMvc.perform(
                        post("/api/imagenes")
                                .header("Authorization", "Bearer token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(imagen)
                                )
                )
                .andDo(print())
                .andExpect(
                        jsonPath("$.urlStorage")
                                .value(
                                        "https://storage.cymaps.cl/rutas/imagen-01.jpg"
                                )
                )
                .andExpect(jsonPath("$.pesoKb").value(850));
    }

    @Test
    @DisplayName("POST /api/imagenes -> retorna 400 sin rutaId")
    void crear_CuandoFaltaRutaId_Retorna400()
            throws Exception {

        imagenesModel imagen = crearImagenValida();
        imagen.setRutaId(null);

        mockMvc.perform(
                        post("/api/imagenes")
                                .header("Authorization", "Bearer token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(imagen)
                                )
                )
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.errores.rutaId").exists());

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("POST /api/imagenes -> retorna 400 con URL inválida")
    void crear_CuandoUrlEsInvalida_Retorna400()
            throws Exception {

        imagenesModel imagen = crearImagenValida();
        imagen.setUrlStorage("archivo-local.jpg");

        mockMvc.perform(
                        post("/api/imagenes")
                                .header("Authorization", "Bearer token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(imagen)
                                )
                )
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.errores.urlStorage").exists());

        verifyNoInteractions(service);
    }

    // =========================================================
    // ENDPOINT 2: GET /api/imagenes/{id}
    // =========================================================

    @Test
    @DisplayName("GET /api/imagenes/{id} -> retorna 200")
    void buscarPorId_CuandoExiste_Retorna200()
            throws Exception {

        imagenesModel imagen = crearImagenValida();

        when(service.obtenerPorId(1L))
                .thenReturn(imagen);

        when(assembler.toModel(imagen))
                .thenReturn(EntityModel.of(imagen));

        mockMvc.perform(get("/api/imagenes/1"))
                .andDo(print())
                .andExpect(status().isOk());

        verify(service).obtenerPorId(1L);
    }

    @Test
    @DisplayName("GET /api/imagenes/{id} -> retorna ID")
    void buscarPorId_CuandoExiste_RetornaId()
            throws Exception {

        imagenesModel imagen = crearImagenValida();

        when(service.obtenerPorId(1L))
                .thenReturn(imagen);

        when(assembler.toModel(imagen))
                .thenReturn(EntityModel.of(imagen));

        mockMvc.perform(get("/api/imagenes/1"))
                .andDo(print())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("GET /api/imagenes/{id} -> retorna rutaId")
    void buscarPorId_CuandoExiste_RetornaRutaId()
            throws Exception {

        imagenesModel imagen = crearImagenValida();

        when(service.obtenerPorId(1L))
                .thenReturn(imagen);

        when(assembler.toModel(imagen))
                .thenReturn(EntityModel.of(imagen));

        mockMvc.perform(get("/api/imagenes/1"))
                .andDo(print())
                .andExpect(jsonPath("$.rutaId").value(2));
    }

    @Test
    @DisplayName("GET /api/imagenes/{id} -> retorna URL y peso")
    void buscarPorId_CuandoExiste_RetornaDatosImagen()
            throws Exception {

        imagenesModel imagen = crearImagenValida();

        when(service.obtenerPorId(1L))
                .thenReturn(imagen);

        when(assembler.toModel(imagen))
                .thenReturn(EntityModel.of(imagen));

        mockMvc.perform(get("/api/imagenes/1"))
                .andDo(print())
                .andExpect(
                        jsonPath("$.urlStorage")
                                .value(
                                        "https://storage.cymaps.cl/rutas/imagen-01.jpg"
                                )
                )
                .andExpect(jsonPath("$.pesoKb").value(850));
    }

    @Test
    @DisplayName("GET /api/imagenes/{id} -> retorna 404 JSON")
    void buscarPorId_CuandoNoExiste_Retorna404()
            throws Exception {

        when(service.obtenerPorId(99L))
                .thenReturn(null);

        mockMvc.perform(get("/api/imagenes/99"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.estado").value(404))
                .andExpect(
                        jsonPath("$.mensaje")
                                .value("Imagen no encontrada")
                );

        verify(service).obtenerPorId(99L);
    }
}
