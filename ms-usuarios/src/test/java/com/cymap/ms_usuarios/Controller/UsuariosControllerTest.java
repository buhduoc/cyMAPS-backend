package com.cymap.ms_usuarios.Controller;

import com.cymap.ms_usuarios.Config.GlobalExceptionHandler;
import com.cymap.ms_usuarios.controller.usuariosController;
import com.cymap.ms_usuarios.model.usuariosModel;
import com.cymap.ms_usuarios.service.usuarioService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasKey;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(usuariosController.class)
@Import(GlobalExceptionHandler.class)
@WithMockUser(username = "tester", roles = "USER")
class UsuariosControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private usuarioService usuarioService;

    private usuariosModel crearUsuario(Long id, String nombre, String email) {
        usuariosModel usuario = new usuariosModel();
        usuario.setId(id);
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setPassword("password-encriptada");
        return usuario;
    }

    // =========================================================
    // ENDPOINT 1: POST /api/usuarios - 5 TESTS
    // =========================================================

    @Test
    @DisplayName("POST /api/usuarios -> Retorna 201 cuando el usuario es válido")
    void registrarUsuarioValido_Retorna201() throws Exception {
        usuariosModel guardado = crearUsuario(1L, "Nicolas", "nicolas@gmail.com");
        when(usuarioService.registrar(any(usuariosModel.class))).thenReturn(guardado);

        mockMvc.perform(post("/api/usuarios")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Nicolas",
                                  "email": "nicolas@gmail.com",
                                  "password": "123456"
                                }
                                """))
                .andDo(print())
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST /api/usuarios -> Retorna los datos del usuario creado")
    void registrarUsuarioValido_RetornaJsonCorrecto() throws Exception {
        usuariosModel guardado = crearUsuario(2L, "Alex", "alex@gmail.com");
        when(usuarioService.registrar(any(usuariosModel.class))).thenReturn(guardado);

        mockMvc.perform(post("/api/usuarios")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Alex",
                                  "email": "alex@gmail.com",
                                  "password": "654321"
                                }
                                """))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nombre").value("Alex"))
                .andExpect(jsonPath("$.email").value("alex@gmail.com"));
    }

    @Test
    @DisplayName("POST /api/usuarios -> No muestra la contraseña en el JSON")
    void registrarUsuarioValido_NoRetornaPassword() throws Exception {
        usuariosModel guardado = crearUsuario(3L, "Camila", "camila@gmail.com");
        when(usuarioService.registrar(any(usuariosModel.class))).thenReturn(guardado);

        mockMvc.perform(post("/api/usuarios")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Camila",
                                  "email": "camila@gmail.com",
                                  "password": "123456"
                                }
                                """))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", not(hasKey("password"))));
    }

    @Test
    @DisplayName("POST /api/usuarios -> Retorna 400 cuando el nombre es inválido")
    void registrarConNombreInvalido_Retorna400() throws Exception {
        mockMvc.perform(post("/api/usuarios")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Ni",
                                  "email": "nicolas@gmail.com",
                                  "password": "123456"
                                }
                                """))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.mensaje").value("Error de validación"))
                .andExpect(jsonPath("$.errores.nombre").exists());
    }

    @Test
    @DisplayName("POST /api/usuarios -> Retorna 400 cuando el correo es inválido")
    void registrarConEmailInvalido_Retorna400() throws Exception {
        mockMvc.perform(post("/api/usuarios")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Nicolas",
                                  "email": "correo-invalido",
                                  "password": "123456"
                                }
                                """))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.errores.email").exists());
    }

    // =========================================================
    // ENDPOINT 2: GET /api/usuarios/{id} - 5 TESTS
    // =========================================================

    @Test
    @DisplayName("GET /api/usuarios/{id} -> Retorna 200 cuando existe")
    void obtenerUsuarioExistente_Retorna200() throws Exception {
        when(usuarioService.obtenerPorId(1L))
                .thenReturn(crearUsuario(1L, "Nicolas", "nicolas@gmail.com"));

        mockMvc.perform(get("/api/usuarios/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/usuarios/{id} -> Retorna el ID correcto")
    void obtenerUsuarioExistente_RetornaIdCorrecto() throws Exception {
        when(usuarioService.obtenerPorId(5L))
                .thenReturn(crearUsuario(5L, "Felipe", "felipe@gmail.com"));

        mockMvc.perform(get("/api/usuarios/5")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    @DisplayName("GET /api/usuarios/{id} -> Retorna nombre y correo correctos")
    void obtenerUsuarioExistente_RetornaDatosCorrectos() throws Exception {
        when(usuarioService.obtenerPorId(7L))
                .thenReturn(crearUsuario(7L, "Daniela", "daniela@gmail.com"));

        mockMvc.perform(get("/api/usuarios/7")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Daniela"))
                .andExpect(jsonPath("$.email").value("daniela@gmail.com"));
    }

    @Test
    @DisplayName("GET /api/usuarios/{id} -> No muestra la contraseña")
    void obtenerUsuarioExistente_NoRetornaPassword() throws Exception {
        when(usuarioService.obtenerPorId(8L))
                .thenReturn(crearUsuario(8L, "Martin", "martin@gmail.com"));

        mockMvc.perform(get("/api/usuarios/8")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(hasKey("password"))));
    }

    @Test
    @DisplayName("GET /api/usuarios/{id} -> Retorna 404 y JSON cuando no existe")
    void obtenerUsuarioInexistente_Retorna404ConJson() throws Exception {
        when(usuarioService.obtenerPorId(99L)).thenReturn(null);

        mockMvc.perform(get("/api/usuarios/99")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.estado").value(404))
                .andExpect(jsonPath("$.mensaje").value("Usuario no encontrado"));
    }
}