package com.cymap.ms_geolocalizacion.controller;

import com.cymap.ms_geolocalizacion.model.geolocalizacionModel;
import com.cymap.ms_geolocalizacion.service.geolocalizacionService;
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
@RequestMapping("/api/geolocalizacion")
public class geolocalizacionController {

    private static final Logger log = LoggerFactory.getLogger(geolocalizacionController.class);

    @Autowired
    private geolocalizacionService service;

    @PostMapping
    public Mono<ResponseEntity<Object>> crear(
            @Valid @RequestBody geolocalizacionModel g,
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        log.info("Solicitud POST para registrar geolocalización del usuario {}", g.getUsuarioId());

        return service.registrarReactivo(g, authorization)
                .map(guardado -> ResponseEntity.status(HttpStatus.CREATED).body((Object) guardado))
                .onErrorResume(e -> {
                    log.error("Error al registrar geolocalización: {}", e.getMessage());
                    Map<String, Object> error = new LinkedHashMap<>();
                    error.put("estado", 400);
                    error.put("mensaje", e.getMessage());
                    return Mono.just(ResponseEntity.badRequest().body(error));
                });
    }

    @GetMapping
    public ResponseEntity<List<geolocalizacionModel>> listar() {
        log.info("Solicitud GET para listar geolocalizaciones");
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        geolocalizacionModel encontrado = service.obtenerPorId(id);
        if (encontrado != null) return ResponseEntity.ok(encontrado);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("estado", 404, "mensaje", "Geolocalización no encontrada"));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<?> buscarUltimaUbicacion(@PathVariable Long usuarioId) {
        geolocalizacionModel ubi = service.obtenerUltimaUbicacion(usuarioId);
        if (ubi != null) return ResponseEntity.ok(ubi);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("estado", 404, "mensaje", "No existe una ubicación para el usuario indicado"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id,
                                        @Valid @RequestBody geolocalizacionModel g) {
        geolocalizacionModel actualizado = service.actualizar(id, g);
        if (actualizado != null) return ResponseEntity.ok(actualizado);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("estado", 404, "mensaje", "Geolocalización no encontrada"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        if (service.eliminar(id)) {
            return ResponseEntity.ok(Map.of("mensaje", "Geolocalización eliminada correctamente"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("estado", 404, "mensaje", "Geolocalización no encontrada"));
    }
}
