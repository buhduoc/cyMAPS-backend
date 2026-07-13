package com.cymap.ms_rutas.Controller;

import com.cymap.ms_rutas.controller.rutasController;
import com.cymap.ms_rutas.model.rutasModel;
import com.cymap.ms_rutas.service.rutasService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RutasControllerTest {

    private MockMvc mockMvc;

    @Mock
    private rutasService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        rutasController controller =
                new rutasController(service);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    // =========================================================
    // GET /rutas/{id}
    // 5 TEST
    // =========================================================

    @Test
    @DisplayName("GET /rutas/1 - Retorna 200 cuando la ruta existe")
    void obtenerPorId_CuandoExiste_Retorna200() throws Exception {

        rutasModel ruta = crearRuta(
                1L,
                "Ruta Centro",
                "Urbana",
                10L
        );

        when(service.obtenerPorId(1L))
                .thenReturn(ruta);

        mockMvc.perform(
                        get("/rutas/1")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andDo(print())
                .andExpect(status().isOk());

        verify(service).obtenerPorId(1L);
    }

    @Test
    @DisplayName("GET /rutas/1 - Retorna todos los datos en formato JSON")
    void obtenerPorId_CuandoExiste_RetornaJsonCompleto()
            throws Exception {

        rutasModel ruta = crearRuta(
                1L,
                "Ruta Costanera",
                "Ciclovía",
                5L
        );

        when(service.obtenerPorId(1L))
                .thenReturn(ruta);

        mockMvc.perform(
                        get("/rutas/1")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre")
                        .value("Ruta Costanera"))
                .andExpect(jsonPath("$.tipo")
                        .value("Ciclovía"))
                .andExpect(jsonPath("$.usuarioId")
                        .value(5));
    }

    @Test
    @DisplayName("GET /rutas/99 - Retorna 404 cuando la ruta no existe")
    void obtenerPorId_CuandoNoExiste_Retorna404()
            throws Exception {

        when(service.obtenerPorId(99L))
                .thenReturn(null);

        mockMvc.perform(
                        get("/rutas/99")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andDo(print())
                .andExpect(status().isNotFound());

        verify(service).obtenerPorId(99L);
    }

    @Test
    @DisplayName("GET /rutas/99 - Retorna mensaje JSON cuando no existe")
    void obtenerPorId_CuandoNoExiste_RetornaJsonDeError()
            throws Exception {

        when(service.obtenerPorId(99L))
                .thenReturn(null);

        mockMvc.perform(
                        get("/rutas/99")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.estado").value(404))
                .andExpect(jsonPath("$.mensaje")
                        .value("Ruta no encontrada"))
                .andExpect(jsonPath("$.id").value(99));
    }

    @Test
    @DisplayName("GET /rutas/25 - Envía correctamente el ID al servicio")
    void obtenerPorId_EnviaIdCorrectoAlServicio()
            throws Exception {

        rutasModel ruta = crearRuta(
                25L,
                "Ruta Montaña",
                "Trekking",
                7L
        );

        when(service.obtenerPorId(25L))
                .thenReturn(ruta);

        mockMvc.perform(
                        get("/rutas/25")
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
    // POST /rutas
    // 5 TEST
    // =========================================================

    @Test
    @DisplayName("POST /rutas - Retorna 201 cuando los datos son válidos")
    void crearRuta_ConDatosValidos_Retorna201()
            throws Exception {

        rutasModel guardada = crearRuta(
                2L,
                "Ruta Playa",
                "Ciclovía",
                5L
        );

        when(service.guardarRuta(any(rutasModel.class)))
                .thenReturn(guardada);

        String json = """
                {
                    "nombre": "Ruta Playa",
                    "tipo": "Ciclovía",
                    "usuarioId": 5
                }
                """;

        mockMvc.perform(
                        post("/rutas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andDo(print())
                .andExpect(status().isCreated());

        verify(service).guardarRuta(any(rutasModel.class));
    }

    @Test
    @DisplayName("POST /rutas - Retorna el objeto creado en JSON")
    void crearRuta_ConDatosValidos_RetornaJsonCompleto()
            throws Exception {

        rutasModel guardada = crearRuta(
                2L,
                "Ruta Playa",
                "Ciclovía",
                5L
        );

        when(service.guardarRuta(any(rutasModel.class)))
                .thenReturn(guardada);

        String json = """
                {
                    "nombre": "Ruta Playa",
                    "tipo": "Ciclovía",
                    "usuarioId": 5
                }
                """;

        mockMvc.perform(
                        post("/rutas")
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
                .andExpect(jsonPath("$.nombre")
                        .value("Ruta Playa"))
                .andExpect(jsonPath("$.tipo")
                        .value("Ciclovía"))
                .andExpect(jsonPath("$.usuarioId")
                        .value(5));
    }

    @Test
    @DisplayName("POST /rutas - Retorna 400 cuando el nombre está vacío")
    void crearRuta_ConNombreVacio_Retorna400()
            throws Exception {

        String json = """
                {
                    "nombre": "",
                    "tipo": "Urbana",
                    "usuarioId": 5
                }
                """;

        mockMvc.perform(
                        post("/rutas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(service, never())
                .guardarRuta(any(rutasModel.class));
    }

    @Test
    @DisplayName("POST /rutas - Retorna 400 cuando el tipo es demasiado corto")
    void crearRuta_ConTipoMuyCorto_Retorna400()
            throws Exception {

        String json = """
                {
                    "nombre": "Ruta Centro",
                    "tipo": "AB",
                    "usuarioId": 5
                }
                """;

        mockMvc.perform(
                        post("/rutas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(service, never())
                .guardarRuta(any(rutasModel.class));
    }

    @Test
    @DisplayName("POST /rutas - Retorna 400 cuando usuarioId no es positivo")
    void crearRuta_ConUsuarioIdInvalido_Retorna400()
            throws Exception {

        String json = """
                {
                    "nombre": "Ruta Centro",
                    "tipo": "Urbana",
                    "usuarioId": 0
                }
                """;

        mockMvc.perform(
                        post("/rutas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(service, never())
                .guardarRuta(any(rutasModel.class));
    }

    private rutasModel crearRuta(
            Long id,
            String nombre,
            String tipo,
            Long usuarioId
    ) {

        rutasModel ruta = new rutasModel();
        ruta.setId(id);
        ruta.setNombre(nombre);
        ruta.setTipo(tipo);
        ruta.setUsuarioId(usuarioId);

        return ruta;
    }
}