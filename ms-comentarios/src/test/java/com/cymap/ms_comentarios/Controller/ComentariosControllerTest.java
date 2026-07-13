package com.cymap.ms_comentarios.Controller;

import com.cymap.ms_comentarios.controller.comentariosController;
import com.cymap.ms_comentarios.model.comentariosModel;
import com.cymap.ms_comentarios.service.comentariosService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ComentariosControllerTest {

    private MockMvc mockMvc;

    @Mock
    private comentariosService service;

    @BeforeEach
    void setUp() {

        MockitoAnnotations.openMocks(this);

        comentariosController controller =
                new comentariosController();

        /*
         * El controller usa @Autowired en el atributo service,
         * por eso se inyecta manualmente para el test.
         */
        org.springframework.test.util.ReflectionTestUtils
                .setField(controller, "service", service);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    // =========================================================
    // GET /api/comentarios/{id}
    // 5 TEST
    // =========================================================

    @Test
    @DisplayName("GET /api/comentarios/1 - Retorna 200 si existe")
    void buscarPorId_CuandoExiste_Retorna200()
            throws Exception {

        comentariosModel comentario = crearComentario(
                1L,
                10L,
                5L,
                "Excelente ruta"
        );

        when(service.obtenerPorId(1L))
                .thenReturn(comentario);

        mockMvc.perform(
                        get("/api/comentarios/1")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andDo(print())
                .andExpect(status().isOk());

        verify(service).obtenerPorId(1L);
    }

    @Test
    @DisplayName("GET /api/comentarios/1 - Retorna JSON completo")
    void buscarPorId_CuandoExiste_RetornaJsonCompleto()
            throws Exception {

        comentariosModel comentario = crearComentario(
                1L,
                10L,
                5L,
                "Excelente ruta"
        );

        when(service.obtenerPorId(1L))
                .thenReturn(comentario);

        mockMvc.perform(
                        get("/api/comentarios/1")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.rutaId").value(10))
                .andExpect(jsonPath("$.usuarioId").value(5))
                .andExpect(jsonPath("$.contenido")
                        .value("Excelente ruta"));
    }

    @Test
    @DisplayName("GET /api/comentarios/99 - Retorna 404 si no existe")
    void buscarPorId_CuandoNoExiste_Retorna404()
            throws Exception {

        when(service.obtenerPorId(99L))
                .thenReturn(null);

        mockMvc.perform(
                        get("/api/comentarios/99")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andDo(print())
                .andExpect(status().isNotFound());

        verify(service).obtenerPorId(99L);
    }

    @Test
    @DisplayName("GET /api/comentarios/99 - Retorna JSON de error")
    void buscarPorId_CuandoNoExiste_RetornaJsonError()
            throws Exception {

        when(service.obtenerPorId(99L))
                .thenReturn(null);

        mockMvc.perform(
                        get("/api/comentarios/99")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.estado").value(404))
                .andExpect(jsonPath("$.mensaje")
                        .value("Comentario no encontrado"));
    }

    @Test
    @DisplayName("GET /api/comentarios/25 - Envía correctamente el ID")
    void buscarPorId_EnviaIdCorrectoAlServicio()
            throws Exception {

        comentariosModel comentario = crearComentario(
                25L,
                8L,
                3L,
                "Ruta recomendada"
        );

        when(service.obtenerPorId(25L))
                .thenReturn(comentario);

        mockMvc.perform(
                        get("/api/comentarios/25")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(25));

        verify(service, times(1))
                .obtenerPorId(25L);

        verifyNoMoreInteractions(service);
    }

    // =========================================================
    // POST /api/comentarios
    // 5 TEST
    // =========================================================

    @Test
    @DisplayName("POST /api/comentarios - Retorna 201 con datos válidos")
    void crear_ConDatosValidos_Retorna201()
            throws Exception {

        comentariosModel guardado = crearComentario(
                2L,
                10L,
                5L,
                "Ruta muy agradable"
        );

        when(service.registrar(
                any(comentariosModel.class),
                eq("Bearer token-prueba")
        )).thenReturn(guardado);

        String json = """
                {
                    "rutaId": 10,
                    "usuarioId": 5,
                    "contenido": "Ruta muy agradable"
                }
                """;

        mockMvc.perform(
                        post("/api/comentarios")
                                .header(
                                        "Authorization",
                                        "Bearer token-prueba"
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andDo(print())
                .andExpect(status().isCreated());

        verify(service).registrar(
                any(comentariosModel.class),
                eq("Bearer token-prueba")
        );
    }

    @Test
    @DisplayName("POST /api/comentarios - Retorna el comentario creado")
    void crear_ConDatosValidos_RetornaJsonCompleto()
            throws Exception {

        comentariosModel guardado = crearComentario(
                2L,
                10L,
                5L,
                "Ruta muy agradable"
        );

        when(service.registrar(
                any(comentariosModel.class),
                eq("Bearer token-prueba")
        )).thenReturn(guardado);

        String json = """
                {
                    "rutaId": 10,
                    "usuarioId": 5,
                    "contenido": "Ruta muy agradable"
                }
                """;

        mockMvc.perform(
                        post("/api/comentarios")
                                .header(
                                        "Authorization",
                                        "Bearer token-prueba"
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.rutaId").value(10))
                .andExpect(jsonPath("$.usuarioId").value(5))
                .andExpect(jsonPath("$.contenido")
                        .value("Ruta muy agradable"));
    }

    @Test
    @DisplayName("POST /api/comentarios - Retorna 400 si contenido está vacío")
    void crear_ConContenidoVacio_Retorna400()
            throws Exception {

        String json = """
                {
                    "rutaId": 10,
                    "usuarioId": 5,
                    "contenido": ""
                }
                """;

        mockMvc.perform(
                        post("/api/comentarios")
                                .header(
                                        "Authorization",
                                        "Bearer token-prueba"
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(service, never()).registrar(
                any(comentariosModel.class),
                any()
        );
    }

    @Test
    @DisplayName("POST /api/comentarios - Retorna 400 si rutaId es cero")
    void crear_ConRutaIdInvalido_Retorna400()
            throws Exception {

        String json = """
                {
                    "rutaId": 0,
                    "usuarioId": 5,
                    "contenido": "Comentario válido"
                }
                """;

        mockMvc.perform(
                        post("/api/comentarios")
                                .header(
                                        "Authorization",
                                        "Bearer token-prueba"
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(service, never()).registrar(
                any(comentariosModel.class),
                any()
        );
    }

    @Test
    @DisplayName("POST /api/comentarios - Retorna 400 si usuarioId es cero")
    void crear_ConUsuarioIdInvalido_Retorna400()
            throws Exception {

        String json = """
                {
                    "rutaId": 10,
                    "usuarioId": 0,
                    "contenido": "Comentario válido"
                }
                """;

        mockMvc.perform(
                        post("/api/comentarios")
                                .header(
                                        "Authorization",
                                        "Bearer token-prueba"
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(service, never()).registrar(
                any(comentariosModel.class),
                any()
        );
    }

    private comentariosModel crearComentario(
            Long id,
            Long rutaId,
            Long usuarioId,
            String contenido
    ) {

        comentariosModel comentario =
                new comentariosModel();

        comentario.setId(id);
        comentario.setRutaId(rutaId);
        comentario.setUsuarioId(usuarioId);
        comentario.setContenido(contenido);

        return comentario;
    }
}