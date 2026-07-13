package com.cymap.ms_historial.controller;

import java.util.List;
import java.util.Map;

import com.cymap.ms_historial.Assamblers.HistorialModelAssamblers;
import com.cymap.ms_historial.model.historialModel;
import com.cymap.ms_historial.service.historialService;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/historial")
public class historialController {

    private static final Logger log =
            LoggerFactory.getLogger(historialController.class);

    private final historialService service;
    private final HistorialModelAssamblers assembler;

    public historialController(
            historialService service,
            HistorialModelAssamblers assembler) {
        this.service = service;
        this.assembler = assembler;
    }

    @PostMapping
    public ResponseEntity<?> crear(
            @Valid @RequestBody historialModel historial,
            @RequestHeader(value = "Authorization", required = false)
            String authorization) {

        log.info(
                "POST historial para usuario {} y ruta {}",
                historial.getUsuarioId(),
                historial.getRutaId()
        );

        historialModel guardado =
                service.registrar(historial, authorization);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(assembler.toModel(guardado));
    }

    @GetMapping
    public ResponseEntity<?> listar() {

        log.info("GET listado de historiales");

        List<EntityModel<historialModel>> resultado =
                service.listar()
                        .stream()
                        .map(assembler::toModel)
                        .toList();

        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {

        log.info("GET historial por ID {}", id);

        historialModel encontrado = service.obtenerPorId(id);

        if (encontrado == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "estado", 404,
                            "mensaje", "Historial no encontrado"
                    ));
        }

        return ResponseEntity.ok(assembler.toModel(encontrado));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<?> buscarPorUsuarioId(
            @PathVariable Long usuarioId) {

        log.info("GET historial del usuario {}", usuarioId);

        List<EntityModel<historialModel>> resultado =
                service.obtenerPorUsuarioId(usuarioId)
                        .stream()
                        .map(assembler::toModel)
                        .toList();

        return ResponseEntity.ok(resultado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody historialModel historial,
            @RequestHeader(value = "Authorization", required = false)
            String authorization) {

        log.info("PUT historial con ID {}", id);

        historialModel actualizado =
                service.actualizar(id, historial, authorization);

        if (actualizado == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "estado", 404,
                            "mensaje", "Historial no encontrado"
                    ));
        }

        return ResponseEntity.ok(assembler.toModel(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {

        log.info("DELETE historial con ID {}", id);

        if (!service.eliminar(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "estado", 404,
                            "mensaje", "Historial no encontrado"
                    ));
        }

        return ResponseEntity.ok(Map.of(
                "estado", 200,
                "mensaje", "Historial eliminado correctamente"
        ));
    }
}
