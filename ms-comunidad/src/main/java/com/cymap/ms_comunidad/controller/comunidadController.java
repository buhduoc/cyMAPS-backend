package com.cymap.ms_comunidad.controller;

import com.cymap.ms_comunidad.model.comunidadModel;
import com.cymap.ms_comunidad.service.comunidadService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comunidad")
public class comunidadController {

    private static final Logger log = LoggerFactory.getLogger(comunidadController.class);

    @Autowired
    private comunidadService service;

    @PostMapping
    public Mono<ResponseEntity<Object>> crear(
            @Valid @RequestBody comunidadModel comunidad,
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        log.info("Solicitud POST para crear comunidad del usuario {}", comunidad.getUsuarioId());

        return service.registrarReactivo(comunidad, authorization)
                .map(guardado -> ResponseEntity.status(HttpStatus.CREATED).body((Object) guardado))
                .onErrorResume(error -> {
                    log.error("Error al crear comunidad: {}", error.getMessage());
                    Map<String, Object> respuesta = new LinkedHashMap<>();
                    respuesta.put("estado", 400);
                    respuesta.put("mensaje", error.getMessage());
                    return Mono.just(ResponseEntity.badRequest().body(respuesta));
                });
    }

    @GetMapping
    public ResponseEntity<List<comunidadModel>> listar() {
        log.info("Solicitud GET para listar comunidades");
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        log.info("Solicitud GET de comunidad con ID {}", id);
        comunidadModel encontrado = service.obtenerPorId(id);
        if (encontrado != null) {
            return ResponseEntity.ok(encontrado);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("estado", 404, "mensaje", "Comunidad no encontrada"));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<comunidadModel>> buscarPorCreadorId(@PathVariable Long usuarioId) {
        log.info("Solicitud GET de comunidades del usuario {}", usuarioId);
        return ResponseEntity.ok(service.obtenerPorUsuarioId(usuarioId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id,
                                        @Valid @RequestBody comunidadModel comunidad) {
        log.info("Solicitud PUT para actualizar comunidad con ID {}", id);
        comunidadModel actualizado = service.actualizar(id, comunidad);
        if (actualizado != null) {
            return ResponseEntity.ok(actualizado);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("estado", 404, "mensaje", "Comunidad no encontrada"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        log.info("Solicitud DELETE para eliminar comunidad con ID {}", id);
        if (service.eliminar(id)) {
            return ResponseEntity.ok(Map.of("mensaje", "Comunidad eliminada correctamente"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("estado", 404, "mensaje", "Comunidad no encontrada"));
    }
}
