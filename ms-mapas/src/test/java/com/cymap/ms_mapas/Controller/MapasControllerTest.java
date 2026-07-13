package com.cymap.ms_mapas.Controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cymap.ms_mapas.Assamblers.MapasModelAssamblers;
import com.cymap.ms_mapas.exception.GlobalExceptionHandler;
import com.cymap.ms_mapas.controller.mapasController;
import com.cymap.ms_mapas.model.mapasModel;
import com.cymap.ms_mapas.service.mapasService;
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
class MapasControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private mapasService service;

    @Mock
    private MapasModelAssamblers assembler;

    @BeforeEach
    void configurarMockMvc() {

        mapasController controller =
                new mapasController(service, assembler);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();
    }

    private mapasModel crearMapaValido() {

        mapasModel mapa = new mapasModel();
        mapa.setId(1L);
        mapa.setNombreCapa("Mapa de calles");
        mapa.setProveedor("OpenStreetMap");
        mapa.setActivo(true);

        return mapa;
    }

    // =========================================================
    // ENDPOINT 1: POST /api/mapas
    // =========================================================

    @Test
    @DisplayName("POST /api/mapas -> retorna 201")
    void crear_CuandoDatosValidos_Retorna201()
            throws Exception {

        mapasModel mapa = crearMapaValido();

        when(service.registrar(any(mapasModel.class)))
                .thenReturn(mapa);

        when(assembler.toModel(mapa))
                .thenReturn(EntityModel.of(mapa));

        mockMvc.perform(
                        post("/api/mapas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(mapa)
                                )
                )
                .andDo(print())
                .andExpect(status().isCreated());

        verify(service).registrar(any(mapasModel.class));
    }

    @Test
    @DisplayName("POST /api/mapas -> retorna ID")
    void crear_CuandoDatosValidos_RetornaId()
            throws Exception {

        mapasModel mapa = crearMapaValido();

        when(service.registrar(any(mapasModel.class)))
                .thenReturn(mapa);

        when(assembler.toModel(mapa))
                .thenReturn(EntityModel.of(mapa));

        mockMvc.perform(
                        post("/api/mapas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(mapa)
                                )
                )
                .andDo(print())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("POST /api/mapas -> retorna nombre y proveedor")
    void crear_CuandoDatosValidos_RetornaDatosMapa()
            throws Exception {

        mapasModel mapa = crearMapaValido();

        when(service.registrar(any(mapasModel.class)))
                .thenReturn(mapa);

        when(assembler.toModel(mapa))
                .thenReturn(EntityModel.of(mapa));

        mockMvc.perform(
                        post("/api/mapas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(mapa)
                                )
                )
                .andDo(print())
                .andExpect(
                        jsonPath("$.nombreCapa")
                                .value("Mapa de calles")
                )
                .andExpect(
                        jsonPath("$.proveedor")
                                .value("OpenStreetMap")
                );
    }

    @Test
    @DisplayName("POST /api/mapas -> retorna 400 sin nombre")
    void crear_CuandoFaltaNombre_Retorna400()
            throws Exception {

        mapasModel mapa = crearMapaValido();
        mapa.setNombreCapa("");

        mockMvc.perform(
                        post("/api/mapas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(mapa)
                                )
                )
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.errores.nombreCapa").exists());

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("POST /api/mapas -> retorna 400 sin proveedor")
    void crear_CuandoFaltaProveedor_Retorna400()
            throws Exception {

        mapasModel mapa = crearMapaValido();
        mapa.setProveedor("");

        mockMvc.perform(
                        post("/api/mapas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(mapa)
                                )
                )
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.errores.proveedor").exists());

        verifyNoInteractions(service);
    }

    // =========================================================
    // ENDPOINT 2: GET /api/mapas/{id}
    // =========================================================

    @Test
    @DisplayName("GET /api/mapas/{id} -> retorna 200")
    void buscarPorId_CuandoExiste_Retorna200()
            throws Exception {

        mapasModel mapa = crearMapaValido();

        when(service.obtenerPorId(1L))
                .thenReturn(mapa);

        when(assembler.toModel(mapa))
                .thenReturn(EntityModel.of(mapa));

        mockMvc.perform(get("/api/mapas/1"))
                .andDo(print())
                .andExpect(status().isOk());

        verify(service).obtenerPorId(1L);
    }

    @Test
    @DisplayName("GET /api/mapas/{id} -> retorna ID")
    void buscarPorId_CuandoExiste_RetornaId()
            throws Exception {

        mapasModel mapa = crearMapaValido();

        when(service.obtenerPorId(1L))
                .thenReturn(mapa);

        when(assembler.toModel(mapa))
                .thenReturn(EntityModel.of(mapa));

        mockMvc.perform(get("/api/mapas/1"))
                .andDo(print())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("GET /api/mapas/{id} -> retorna nombre")
    void buscarPorId_CuandoExiste_RetornaNombre()
            throws Exception {

        mapasModel mapa = crearMapaValido();

        when(service.obtenerPorId(1L))
                .thenReturn(mapa);

        when(assembler.toModel(mapa))
                .thenReturn(EntityModel.of(mapa));

        mockMvc.perform(get("/api/mapas/1"))
                .andDo(print())
                .andExpect(
                        jsonPath("$.nombreCapa")
                                .value("Mapa de calles")
                );
    }

    @Test
    @DisplayName("GET /api/mapas/{id} -> retorna proveedor y activo")
    void buscarPorId_CuandoExiste_RetornaProveedorYActivo()
            throws Exception {

        mapasModel mapa = crearMapaValido();

        when(service.obtenerPorId(1L))
                .thenReturn(mapa);

        when(assembler.toModel(mapa))
                .thenReturn(EntityModel.of(mapa));

        mockMvc.perform(get("/api/mapas/1"))
                .andDo(print())
                .andExpect(
                        jsonPath("$.proveedor")
                                .value("OpenStreetMap")
                )
                .andExpect(
                        jsonPath("$.activo")
                                .value(true)
                );
    }

    @Test
    @DisplayName("GET /api/mapas/{id} -> retorna 404 JSON")
    void buscarPorId_CuandoNoExiste_Retorna404()
            throws Exception {

        when(service.obtenerPorId(99L))
                .thenReturn(null);

        mockMvc.perform(get("/api/mapas/99"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.estado").value(404))
                .andExpect(
                        jsonPath("$.mensaje")
                                .value("Mapa no encontrado")
                );

        verify(service).obtenerPorId(99L);
    }
}
