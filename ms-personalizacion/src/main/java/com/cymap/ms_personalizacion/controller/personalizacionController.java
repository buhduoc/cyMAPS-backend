package com.cymap.ms_personalizacion.controller;

import com.cymap.ms_personalizacion.Assamblers.PersonalizacionModelAssamblers;
import com.cymap.ms_personalizacion.model.personalizacionModel;
import com.cymap.ms_personalizacion.service.personalizacionService;
import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/personalizacion")
public class personalizacionController {

    private static final Logger log =
            LoggerFactory.getLogger(personalizacionController.class);

    private final personalizacionService service;
    private final PersonalizacionModelAssamblers assembler;

    public personalizacionController(
            personalizacionService service,
            PersonalizacionModelAssamblers assembler) {
        this.service = service;
        this.assembler = assembler;
    }

    // POST /api/personalizacion
    @PostMapping
    public ResponseEntity<?> crear(
            @Valid @RequestBody personalizacionModel personalizacion,
            @RequestHeader(value = "Authorization", required = false)
            String authorization) {

        log.info(
                "POST personalización para usuario {}",
                personalizacion.getUsuarioId()
        );

        personalizacionModel guardada =
                service.registrar(personalizacion, authorization);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(assembler.toModel(guardada));
    }

    // GET /api/personalizacion
    @GetMapping
    public ResponseEntity<?> listar() {

        log.info("GET listado de personalizaciones");

        List<EntityModel<personalizacionModel>> resultado =
                service.listar()
                        .stream()
                        .map(assembler::toModel)
                        .toList();

        return ResponseEntity.ok(resultado);
    }

    // GET /api/personalizacion/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {

        log.info("GET personalización por ID {}", id);

        personalizacionModel encontrada = service.obtenerPorId(id);

        if (encontrada == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "estado", 404,
                            "mensaje", "Personalización no encontrada"
                    ));
        }

        return ResponseEntity.ok(assembler.toModel(encontrada));
    }

    // GET /api/personalizacion/usuario/{usuarioId}
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<?> buscarPorUsuarioId(
            @PathVariable Long usuarioId) {

        log.info(
                "GET personalización del usuario {}",
                usuarioId
        );

        personalizacionModel encontrada =
                service.obtenerPorUsuarioId(usuarioId);

        if (encontrada == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "estado", 404,
                            "mensaje",
                            "Personalización no encontrada para el usuario indicado"
                    ));
        }

        return ResponseEntity.ok(assembler.toModel(encontrada));
    }

    // PUT /api/personalizacion/{id}
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody personalizacionModel personalizacion,
            @RequestHeader(value = "Authorization", required = false)
            String authorization) {

        log.info("PUT personalización con ID {}", id);

        personalizacionModel actualizada =
                service.actualizar(id, personalizacion, authorization);

        if (actualizada == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "estado", 404,
                            "mensaje", "Personalización no encontrada"
                    ));
        }

        return ResponseEntity.ok(assembler.toModel(actualizada));
    }

    // DELETE /api/personalizacion/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {

        log.info("DELETE personalización con ID {}", id);

        boolean eliminada = service.eliminar(id);

        if (!eliminada) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "estado", 404,
                            "mensaje", "Personalización no encontrada"
                    ));
        }

        return ResponseEntity.ok(Map.of(
                "estado", 200,
                "mensaje", "Personalización eliminada correctamente"
        ));
    }
}