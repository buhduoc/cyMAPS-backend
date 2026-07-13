package com.cymap.ms_imagenes.controller;

import java.util.List;
import java.util.Map;

import com.cymap.ms_imagenes.Assamblers.ImagenesModelAssamblers;
import com.cymap.ms_imagenes.model.imagenesModel;
import com.cymap.ms_imagenes.service.imagenesService;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/imagenes")
public class imagenesController {

    private static final Logger log =
            LoggerFactory.getLogger(imagenesController.class);

    private final imagenesService service;
    private final ImagenesModelAssamblers assembler;

    public imagenesController(
            imagenesService service,
            ImagenesModelAssamblers assembler) {
        this.service = service;
        this.assembler = assembler;
    }

    @PostMapping
    public ResponseEntity<?> crear(
            @Valid @RequestBody imagenesModel imagen,
            @RequestHeader(value = "Authorization", required = false)
            String authorization) {

        log.info(
                "POST imagen para ruta {}",
                imagen.getRutaId()
        );

        imagenesModel guardada =
                service.registrar(imagen, authorization);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(assembler.toModel(guardada));
    }

    @GetMapping
    public ResponseEntity<?> listar() {

        log.info("GET listado de imágenes");

        List<EntityModel<imagenesModel>> resultado =
                service.listar()
                        .stream()
                        .map(assembler::toModel)
                        .toList();

        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {

        log.info("GET imagen por ID {}", id);

        imagenesModel encontrada = service.obtenerPorId(id);

        if (encontrada == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "estado", 404,
                            "mensaje", "Imagen no encontrada"
                    ));
        }

        return ResponseEntity.ok(assembler.toModel(encontrada));
    }

    @GetMapping("/ruta/{rutaId}")
    public ResponseEntity<?> buscarPorRutaId(
            @PathVariable Long rutaId) {

        log.info("GET imágenes de la ruta {}", rutaId);

        List<EntityModel<imagenesModel>> resultado =
                service.obtenerPorRutaId(rutaId)
                        .stream()
                        .map(assembler::toModel)
                        .toList();

        return ResponseEntity.ok(resultado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody imagenesModel imagen,
            @RequestHeader(value = "Authorization", required = false)
            String authorization) {

        log.info("PUT imagen con ID {}", id);

        imagenesModel actualizada =
                service.actualizar(id, imagen, authorization);

        if (actualizada == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "estado", 404,
                            "mensaje", "Imagen no encontrada"
                    ));
        }

        return ResponseEntity.ok(assembler.toModel(actualizada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {

        log.info("DELETE imagen con ID {}", id);

        if (!service.eliminar(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "estado", 404,
                            "mensaje", "Imagen no encontrada"
                    ));
        }

        return ResponseEntity.ok(Map.of(
                "estado", 200,
                "mensaje", "Imagen eliminada correctamente"
        ));
    }
}
