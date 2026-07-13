package com.cymap.ms_geolocalizacion.Controller;

import com.cymap.ms_geolocalizacion.Exception.GlobalExceptionHandler;
import com.cymap.ms_geolocalizacion.controller.geolocalizacionController;
import com.cymap.ms_geolocalizacion.model.geolocalizacionModel;
import com.cymap.ms_geolocalizacion.service.geolocalizacionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GeolocalizacionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private geolocalizacionService geolocalizacionService;

    @InjectMocks
    private geolocalizacionController geolocalizacionController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(geolocalizacionController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    // =============================================================
    // ENDPOINT 1: POST /api/geolocalizacion - 5 TEST
    // =============================================================

    @Test
    @DisplayName("POST /api/geolocalizacion - crea una geolocalización y retorna 201")
    void crear_CuandoDatosSonValidos_Retorna201() throws Exception {
        geolocalizacionModel guardado = crearGeolocalizacion(1L, 10L, -41.4693, -72.9424);

        when(geolocalizacionService.registrarReactivo(
                any(geolocalizacionModel.class), isNull()))
                .thenReturn(Mono.just(guardado));

        String json = """
                {
                    "usuarioId": 10,
                    "latitud": -41.4693,
                    "longitud": -72.9424
                }
                """;

        MvcResult resultado = mockMvc.perform(post("/api/geolocalizacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(resultado))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.usuarioId").value(10))
                .andExpect(jsonPath("$.latitud").value(-41.4693))
                .andExpect(jsonPath("$.longitud").value(-72.9424));
    }

    @Test
    @DisplayName("POST /api/geolocalizacion - envía el token Authorization al servicio")
    void crear_CuandoIncluyeToken_EnviaTokenAlServicio() throws Exception {
        geolocalizacionModel guardado = crearGeolocalizacion(2L, 20L, -33.4489, -70.6693);
        String token = "Bearer token-prueba";

        when(geolocalizacionService.registrarReactivo(
                any(geolocalizacionModel.class), eq(token)))
                .thenReturn(Mono.just(guardado));

        String json = """
                {
                    "usuarioId": 20,
                    "latitud": -33.4489,
                    "longitud": -70.6693
                }
                """;

        MvcResult resultado = mockMvc.perform(post("/api/geolocalizacion")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(resultado))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuarioId").value(20));

        verify(geolocalizacionService)
                .registrarReactivo(any(geolocalizacionModel.class), eq(token));
    }

    @Test
    @DisplayName("POST /api/geolocalizacion - retorna 400 cuando usuarioId es inválido")
    void crear_CuandoUsuarioIdEsCero_Retorna400() throws Exception {
        String json = """
                {
                    "usuarioId": 0,
                    "latitud": -41.4693,
                    "longitud": -72.9424
                }
                """;

        mockMvc.perform(post("/api/geolocalizacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.mensaje").value("Error de validación"))
                .andExpect(jsonPath("$.errores.usuarioId")
                        .value("El ID de usuario debe ser mayor que cero"));
    }

    @Test
    @DisplayName("POST /api/geolocalizacion - retorna 400 cuando latitud está fuera de rango")
    void crear_CuandoLatitudEsInvalida_Retorna400() throws Exception {
        String json = """
                {
                    "usuarioId": 10,
                    "latitud": 95.0,
                    "longitud": -72.9424
                }
                """;

        mockMvc.perform(post("/api/geolocalizacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.errores.latitud")
                        .value("La latitud máxima es 90"));
    }

    @Test
    @DisplayName("POST /api/geolocalizacion - retorna 400 cuando el servicio rechaza el registro")
    void crear_CuandoUsuarioNoExiste_Retorna400() throws Exception {
        when(geolocalizacionService.registrarReactivo(
                any(geolocalizacionModel.class), isNull()))
                .thenReturn(Mono.error(new RuntimeException("El usuario con ID 99 no existe")));

        String json = """
                {
                    "usuarioId": 99,
                    "latitud": -41.4693,
                    "longitud": -72.9424
                }
                """;

        MvcResult resultado = mockMvc.perform(post("/api/geolocalizacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(resultado))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.mensaje")
                        .value("El usuario con ID 99 no existe"));
    }

    // =============================================================
    // ENDPOINT 2: GET /api/geolocalizacion/{id} - 5 TEST
    // =============================================================

    @Test
    @DisplayName("GET /api/geolocalizacion/{id} - retorna 200 cuando existe")
    void buscarPorId_CuandoExiste_Retorna200() throws Exception {
        when(geolocalizacionService.obtenerPorId(1L))
                .thenReturn(crearGeolocalizacion(1L, 10L, -41.4693, -72.9424));

        mockMvc.perform(get("/api/geolocalizacion/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/geolocalizacion/{id} - retorna el ID correcto")
    void buscarPorId_CuandoExiste_RetornaIdCorrecto() throws Exception {
        when(geolocalizacionService.obtenerPorId(2L))
                .thenReturn(crearGeolocalizacion(2L, 20L, -33.4489, -70.6693));

        mockMvc.perform(get("/api/geolocalizacion/2")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2));
    }

    @Test
    @DisplayName("GET /api/geolocalizacion/{id} - retorna el usuario correcto")
    void buscarPorId_CuandoExiste_RetornaUsuarioCorrecto() throws Exception {
        when(geolocalizacionService.obtenerPorId(3L))
                .thenReturn(crearGeolocalizacion(3L, 30L, -36.8201, -73.0444));

        mockMvc.perform(get("/api/geolocalizacion/3")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioId").value(30));
    }

    @Test
    @DisplayName("GET /api/geolocalizacion/{id} - retorna latitud y longitud correctas")
    void buscarPorId_CuandoExiste_RetornaCoordenadasCorrectas() throws Exception {
        when(geolocalizacionService.obtenerPorId(4L))
                .thenReturn(crearGeolocalizacion(4L, 40L, -53.1638, -70.9171));

        mockMvc.perform(get("/api/geolocalizacion/4")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.latitud").value(-53.1638))
                .andExpect(jsonPath("$.longitud").value(-70.9171));
    }

    @Test
    @DisplayName("GET /api/geolocalizacion/{id} - retorna 404 y JSON cuando no existe")
    void buscarPorId_CuandoNoExiste_Retorna404() throws Exception {
        when(geolocalizacionService.obtenerPorId(99L)).thenReturn(null);

        mockMvc.perform(get("/api/geolocalizacion/99")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.estado").value(404))
                .andExpect(jsonPath("$.mensaje")
                        .value("Geolocalización no encontrada"));
    }

    private geolocalizacionModel crearGeolocalizacion(
            Long id,
            Long usuarioId,
            Double latitud,
            Double longitud) {

        geolocalizacionModel geolocalizacion = new geolocalizacionModel();
        geolocalizacion.setId(id);
        geolocalizacion.setUsuarioId(usuarioId);
        geolocalizacion.setLatitud(latitud);
        geolocalizacion.setLongitud(longitud);
        return geolocalizacion;
    }
}