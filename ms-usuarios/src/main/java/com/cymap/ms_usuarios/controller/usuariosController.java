package com.cymap.ms_usuarios.controller;

import com.cymap.ms_usuarios.model.usuariosModel;
import com.cymap.ms_usuarios.service.usuarioService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class usuariosController {

    private static final Logger log = LoggerFactory.getLogger(usuariosController.class);
    private final usuarioService service;

    public usuariosController(usuarioService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<usuariosModel> registrar(@Valid @RequestBody usuariosModel usuario) {
        log.info("Solicitud POST para registrar usuario {}", usuario.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(usuario));
    }

    @GetMapping
    public ResponseEntity<List<usuariosModel>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        usuariosModel usuario = service.obtenerPorId(id);
        if (usuario != null) {
            return ResponseEntity.ok(usuario);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("estado", 404, "mensaje", "Usuario no encontrado"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id,
                                        @Valid @RequestBody usuariosModel usuario) {
        usuariosModel actualizado = service.actualizar(id, usuario);
        if (actualizado != null) {
            return ResponseEntity.ok(actualizado);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("estado", 404, "mensaje", "Usuario no encontrado"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        if (service.eliminar(id)) {
            return ResponseEntity.ok(Map.of("estado", 200, "mensaje", "Usuario eliminado correctamente"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("estado", 404, "mensaje", "Usuario no encontrado"));
    }
}
