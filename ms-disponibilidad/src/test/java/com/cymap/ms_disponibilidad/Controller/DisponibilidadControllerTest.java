package com.cymap.ms_disponibilidad.Controller;

import com.cymap.ms_disponibilidad.Exception.GlobalExceptionHandler;
import com.cymap.ms_disponibilidad.controller.disponibilidadController;
import com.cymap.ms_disponibilidad.model.disponibilidadModel;
import com.cymap.ms_disponibilidad.service.disponibilidadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class DisponibilidadControllerTest {

    private MockMvc mockMvc;

    @Mock
    private disponibilidadService disponibilidadService;

    @InjectMocks
    private disponibilidadController disponibilidadController;

    private disponibilidadModel disponibilidad;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(disponibilidadController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        disponibilidad = new disponibilidadModel();
        disponibilidad.setId(1L);
        disponibilidad.setRutaId(5L);
        disponibilidad.setEstado("Disponible");
        disponibilidad.setMotivo("Ruta habilitada");
        disponibilidad.setUltimaActualizacion("2026-07-12T10:00:00");
    }

    // =========================================================
    // ENDPOINT 1: POST /api/disponibilidad — 5 TESTS
    // =========================================================

    @Test
    @DisplayName("POST /api/disponibilidad - retorna 201 Created")
    void crearRetorna201() throws Exception {
        when(disponibilidadService.registrarReactivo(
                any(disponibilidadModel.class), eq("Bearer token-valido")))
                .thenReturn(Mono.just(disponibilidad));

        MvcResult resultado = realizarPostValido();

        mockMvc.perform(asyncDispatch(resultado))
                .andDo(print())
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST /api/disponibilidad - retorna el ID y rutaId en JSON")
    void crearRetornaIdYRutaId() throws Exception {
        when(disponibilidadService.registrarReactivo(
                any(disponibilidadModel.class), eq("Bearer token-valido")))
                .thenReturn(Mono.just(disponibilidad));

        MvcResult resultado = realizarPostValido();

        mockMvc.perform(asyncDispatch(resultado))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.rutaId").value(5));
    }

    @Test
    @DisplayName("POST /api/disponibilidad - retorna estado y motivo en JSON")
    void crearRetornaEstadoYMotivo() throws Exception {
        when(disponibilidadService.registrarReactivo(
                any(disponibilidadModel.class), eq("Bearer token-valido")))
                .thenReturn(Mono.just(disponibilidad));

        MvcResult resultado = realizarPostValido();

        mockMvc.perform(asyncDispatch(resultado))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("Disponible"))
                .andExpect(jsonPath("$.motivo").value("Ruta habilitada"));
    }

    @Test
    @DisplayName("POST /api/disponibilidad - envía el token al servicio")
    void crearEnviaTokenAlServicio() throws Exception {
        when(disponibilidadService.registrarReactivo(
                any(disponibilidadModel.class), eq("Bearer token-valido")))
                .thenReturn(Mono.just(disponibilidad));

        MvcResult resultado = realizarPostValido();

        mockMvc.perform(asyncDispatch(resultado))
                .andExpect(status().isCreated());

        verify(disponibilidadService).registrarReactivo(
                any(disponibilidadModel.class), eq("Bearer token-valido"));
    }

    @Test
    @DisplayName("POST /api/disponibilidad - retorna 401 cuando no se envía token")
    void crearSinTokenRetorna401() throws Exception {
        String json = """
                {
                    "rutaId": 5,
                    "estado": "Disponible",
                    "motivo": "Ruta habilitada"
                }
                """;

        MvcResult resultado = mockMvc.perform(post("/api/disponibilidad")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(resultado))
                .andDo(print())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.estado").value(401))
                .andExpect(jsonPath("$.mensaje")
                        .value("Debe enviar el token de autorización"));
    }

    // =========================================================
    // ENDPOINT 2: GET /api/disponibilidad/{id} — 5 TESTS
    // =========================================================

    @Test
    @DisplayName("GET /api/disponibilidad/{id} - retorna 200 OK")
    void buscarPorIdRetorna200() throws Exception {
        when(disponibilidadService.obtenerPorId(1L))
                .thenReturn(disponibilidad);

        mockMvc.perform(get("/api/disponibilidad/1"))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/disponibilidad/{id} - retorna el ID correcto")
    void buscarPorIdRetornaId() throws Exception {
        when(disponibilidadService.obtenerPorId(1L))
                .thenReturn(disponibilidad);

        mockMvc.perform(get("/api/disponibilidad/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("GET /api/disponibilidad/{id} - retorna el rutaId correcto")
    void buscarPorIdRetornaRutaId() throws Exception {
        when(disponibilidadService.obtenerPorId(1L))
                .thenReturn(disponibilidad);

        mockMvc.perform(get("/api/disponibilidad/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rutaId").value(5));
    }

    @Test
    @DisplayName("GET /api/disponibilidad/{id} - retorna todos los datos en JSON")
    void buscarPorIdRetornaJsonCompleto() throws Exception {
        when(disponibilidadService.obtenerPorId(1L))
                .thenReturn(disponibilidad);

        mockMvc.perform(get("/api/disponibilidad/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.estado").value("Disponible"))
                .andExpect(jsonPath("$.motivo").value("Ruta habilitada"))
                .andExpect(jsonPath("$.ultimaActualizacion")
                        .value("2026-07-12T10:00:00"));
    }

    @Test
    @DisplayName("GET /api/disponibilidad/{id} - retorna 404 con JSON")
    void buscarPorIdNoExisteRetorna404() throws Exception {
        when(disponibilidadService.obtenerPorId(99L))
                .thenReturn(null);

        mockMvc.perform(get("/api/disponibilidad/99"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.estado").value(404))
                .andExpect(jsonPath("$.mensaje")
                        .value("Disponibilidad no encontrada"));
    }

    private MvcResult realizarPostValido() throws Exception {
        String json = """
                {
                    "rutaId": 5,
                    "estado": "Disponible",
                    "motivo": "Ruta habilitada"
                }
                """;

        return mockMvc.perform(post("/api/disponibilidad")
                        .header("Authorization", "Bearer token-valido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(request().asyncStarted())
                .andReturn();
    }
}