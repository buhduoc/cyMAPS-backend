package com.cymap.ms_comentarios.controller;

import com.cymap.ms_comentarios.model.comentariosModel;
import com.cymap.ms_comentarios.service.comentariosService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comentarios")
public class comentariosController {

    private static final Logger log = LoggerFactory.getLogger(comentariosController.class);

    @Autowired
    private comentariosService service;

    @PostMapping
    public ResponseEntity<?> crear(
            @Valid @RequestBody comentariosModel comentario,
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        log.info("Solicitud POST para crear comentario en ruta {}", comentario.getRutaId());
        comentariosModel guardado = service.registrar(comentario, authorization);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @GetMapping
    public ResponseEntity<List<comentariosModel>> listar() {
        log.info("Solicitud GET para listar comentarios");
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        comentariosModel comentario = service.obtenerPorId(id);
        if (comentario != null) {
            return ResponseEntity.ok(comentario);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("estado", 404, "mensaje", "Comentario no encontrado"));
    }

    @GetMapping("/ruta/{rutaId}")
    public ResponseEntity<?> buscarPorRutaId(@PathVariable Long rutaId) {
        List<comentariosModel> comentarios = service.obtenerPorRutaId(rutaId);
        if (!comentarios.isEmpty()) {
            return ResponseEntity.ok(comentarios);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("estado", 404, "mensaje", "No existen comentarios para la ruta indicada"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id,
                                        @Valid @RequestBody comentariosModel comentario) {
        comentariosModel actualizado = service.actualizar(id, comentario);
        if (actualizado != null) {
            return ResponseEntity.ok(actualizado);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("estado", 404, "mensaje", "Comentario no encontrado"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        if (service.eliminar(id)) {
            return ResponseEntity.ok(Map.of("mensaje", "Comentario eliminado correctamente"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("estado", 404, "mensaje", "Comentario no encontrado"));
    }
}
