package com.cymap.ms_mapas.controller;

import java.util.List;
import java.util.Map;

import com.cymap.ms_mapas.Assamblers.MapasModelAssamblers;
import com.cymap.ms_mapas.model.mapasModel;
import com.cymap.ms_mapas.service.mapasService;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mapas")
public class mapasController {

    private static final Logger log =
            LoggerFactory.getLogger(mapasController.class);

    private final mapasService service;
    private final MapasModelAssamblers assembler;

    public mapasController(
            mapasService service,
            MapasModelAssamblers assembler) {
        this.service = service;
        this.assembler = assembler;
    }

    @PostMapping
    public ResponseEntity<?> crear(
            @Valid @RequestBody mapasModel mapa) {

        log.info("POST mapa con capa {}", mapa.getNombreCapa());

        mapasModel guardado = service.registrar(mapa);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(assembler.toModel(guardado));
    }

    @GetMapping
    public ResponseEntity<?> listar() {

        log.info("GET listado de mapas");

        List<EntityModel<mapasModel>> resultado =
                service.listar()
                        .stream()
                        .map(assembler::toModel)
                        .toList();

        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {

        log.info("GET mapa por ID {}", id);

        mapasModel encontrado = service.obtenerPorId(id);

        if (encontrado == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "estado", 404,
                            "mensaje", "Mapa no encontrado"
                    ));
        }

        return ResponseEntity.ok(assembler.toModel(encontrado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody mapasModel mapa) {

        log.info("PUT mapa con ID {}", id);

        mapasModel actualizado = service.actualizar(id, mapa);

        if (actualizado == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "estado", 404,
                            "mensaje", "Mapa no encontrado"
                    ));
        }

        return ResponseEntity.ok(assembler.toModel(actualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {

        log.info("DELETE mapa con ID {}", id);

        if (!service.eliminar(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "estado", 404,
                            "mensaje", "Mapa no encontrado"
                    ));
        }

        return ResponseEntity.ok(Map.of(
                "estado", 200,
                "mensaje", "Mapa eliminado correctamente"
        ));
    }
}
