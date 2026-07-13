package com.cymap.ms_personalizacion.Controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cymap.ms_personalizacion.Assamblers.PersonalizacionModelAssamblers;
import com.cymap.ms_personalizacion.Exception.GlobalExceptionHandler;
import com.cymap.ms_personalizacion.controller.personalizacionController;
import com.cymap.ms_personalizacion.model.personalizacionModel;
import com.cymap.ms_personalizacion.service.personalizacionService;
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
class PersonalizacionControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private personalizacionService personalizacionService;

    @Mock
    private PersonalizacionModelAssamblers assembler;

    @BeforeEach
    void configurarMockMvc() {

        personalizacionController controller =
                new personalizacionController(
                        personalizacionService,
                        assembler
                );

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();
    }

    private personalizacionModel personalizacionValida() {

        personalizacionModel personalizacion =
                new personalizacionModel();

        personalizacion.setId(1L);
        personalizacion.setUsuarioId(123L);
        personalizacion.setColorRutaHex("#FF5733");
        personalizacion.setModoOscuro(true);
        personalizacion.setVistaMapaDefecto("SATELITE");

        return personalizacion;
    }

    // =========================================================
    // ENDPOINT 1: POST /api/personalizacion
    // =========================================================

    @Test
    @DisplayName("POST /api/personalizacion -> Retorna 201")
    void crear_CuandoDatosValidos_DeberiaRetornar201()
            throws Exception {

        personalizacionModel personalizacion =
                personalizacionValida();

        when(personalizacionService.registrar(
                any(personalizacionModel.class),
                eq("Bearer token")
        )).thenReturn(personalizacion);

        when(assembler.toModel(personalizacion))
                .thenReturn(EntityModel.of(personalizacion));

        mockMvc.perform(
                        post("/api/personalizacion")
                                .header(
                                        "Authorization",
                                        "Bearer token"
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                personalizacion
                                        )
                                )
                )
                .andDo(print())
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST /api/personalizacion -> Retorna ID y usuarioId")
    void crear_CuandoDatosValidos_DeberiaRetornarJsonCorrecto()
            throws Exception {

        personalizacionModel personalizacion =
                personalizacionValida();

        when(personalizacionService.registrar(
                any(personalizacionModel.class),
                eq("Bearer token")
        )).thenReturn(personalizacion);

        when(assembler.toModel(personalizacion))
                .thenReturn(EntityModel.of(personalizacion));

        mockMvc.perform(
                        post("/api/personalizacion")
                                .header(
                                        "Authorization",
                                        "Bearer token"
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                personalizacion
                                        )
                                )
                )
                .andDo(print())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.usuarioId").value(123));
    }

    @Test
    @DisplayName("POST /api/personalizacion -> Retorna color y modo oscuro")
    void crear_CuandoDatosValidos_DeberiaRetornarPreferencias()
            throws Exception {

        personalizacionModel personalizacion =
                personalizacionValida();

        when(personalizacionService.registrar(
                any(personalizacionModel.class),
                eq("Bearer token")
        )).thenReturn(personalizacion);

        when(assembler.toModel(personalizacion))
                .thenReturn(EntityModel.of(personalizacion));

        mockMvc.perform(
                        post("/api/personalizacion")
                                .header(
                                        "Authorization",
                                        "Bearer token"
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                personalizacion
                                        )
                                )
                )
                .andDo(print())
                .andExpect(
                        jsonPath("$.colorRutaHex")
                                .value("#FF5733")
                )
                .andExpect(
                        jsonPath("$.modoOscuro")
                                .value(true)
                )
                .andExpect(
                        jsonPath("$.vistaMapaDefecto")
                                .value("SATELITE")
                );
    }

    @Test
    @DisplayName("POST /api/personalizacion -> Retorna 400 sin usuarioId")
    void crear_SinUsuarioId_DeberiaRetornar400()
            throws Exception {

        personalizacionModel personalizacion =
                personalizacionValida();

        personalizacion.setUsuarioId(null);

        mockMvc.perform(
                        post("/api/personalizacion")
                                .header(
                                        "Authorization",
                                        "Bearer token"
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                personalizacion
                                        )
                                )
                )
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.estado")
                                .value(400)
                )
                .andExpect(
                        jsonPath("$.errores.usuarioId")
                                .exists()
                );

        verifyNoInteractions(personalizacionService);
    }

    @Test
    @DisplayName("POST /api/personalizacion -> Retorna 400 con color inválido")
    void crear_ConColorInvalido_DeberiaRetornar400()
            throws Exception {

        personalizacionModel personalizacion =
                personalizacionValida();

        personalizacion.setColorRutaHex("ROJO");

        mockMvc.perform(
                        post("/api/personalizacion")
                                .header(
                                        "Authorization",
                                        "Bearer token"
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                personalizacion
                                        )
                                )
                )
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.estado")
                                .value(400)
                )
                .andExpect(
                        jsonPath("$.errores.colorRutaHex")
                                .exists()
                );

        verifyNoInteractions(personalizacionService);
    }

    // =========================================================
    // ENDPOINT 2: GET /api/personalizacion/usuario/{usuarioId}
    // =========================================================

    @Test
    @DisplayName("GET /api/personalizacion/usuario/{id} -> Retorna 200")
    void buscarPorUsuarioId_CuandoExiste_DeberiaRetornar200()
            throws Exception {

        personalizacionModel personalizacion =
                personalizacionValida();

        when(personalizacionService.obtenerPorUsuarioId(123L))
                .thenReturn(personalizacion);

        when(assembler.toModel(personalizacion))
                .thenReturn(EntityModel.of(personalizacion));

        mockMvc.perform(
                        get("/api/personalizacion/usuario/123")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/personalizacion/usuario/{id} -> Retorna ID")
    void buscarPorUsuarioId_CuandoExiste_DeberiaRetornarId()
            throws Exception {

        personalizacionModel personalizacion =
                personalizacionValida();

        when(personalizacionService.obtenerPorUsuarioId(123L))
                .thenReturn(personalizacion);

        when(assembler.toModel(personalizacion))
                .thenReturn(EntityModel.of(personalizacion));

        mockMvc.perform(
                        get("/api/personalizacion/usuario/123")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andDo(print())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("GET /api/personalizacion/usuario/{id} -> Retorna usuarioId")
    void buscarPorUsuarioId_CuandoExiste_DeberiaRetornarUsuarioId()
            throws Exception {

        personalizacionModel personalizacion =
                personalizacionValida();

        when(personalizacionService.obtenerPorUsuarioId(123L))
                .thenReturn(personalizacion);

        when(assembler.toModel(personalizacion))
                .thenReturn(EntityModel.of(personalizacion));

        mockMvc.perform(
                        get("/api/personalizacion/usuario/123")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andDo(print())
                .andExpect(jsonPath("$.usuarioId").value(123));
    }

    @Test
    @DisplayName("GET /api/personalizacion/usuario/{id} -> Retorna preferencias")
    void buscarPorUsuarioId_CuandoExiste_DeberiaRetornarPreferencias()
            throws Exception {

        personalizacionModel personalizacion =
                personalizacionValida();

        when(personalizacionService.obtenerPorUsuarioId(123L))
                .thenReturn(personalizacion);

        when(assembler.toModel(personalizacion))
                .thenReturn(EntityModel.of(personalizacion));

        mockMvc.perform(
                        get("/api/personalizacion/usuario/123")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andDo(print())
                .andExpect(
                        jsonPath("$.colorRutaHex")
                                .value("#FF5733")
                )
                .andExpect(
                        jsonPath("$.modoOscuro")
                                .value(true)
                )
                .andExpect(
                        jsonPath("$.vistaMapaDefecto")
                                .value("SATELITE")
                );
    }

    @Test
    @DisplayName("GET /api/personalizacion/usuario/{id} -> Retorna 404")
    void buscarPorUsuarioId_CuandoNoExiste_DeberiaRetornar404()
            throws Exception {

        when(personalizacionService.obtenerPorUsuarioId(99L))
                .thenReturn(null);

        mockMvc.perform(
                        get("/api/personalizacion/usuario/99")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(
                        jsonPath("$.estado")
                                .value(404)
                )
                .andExpect(
                        jsonPath("$.mensaje")
                                .value(
                                        "Personalización no encontrada para el usuario indicado"
                                )
                );
    }
}