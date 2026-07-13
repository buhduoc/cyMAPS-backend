package com.cymap.ms_rutas.controller;

import com.cymap.ms_rutas.model.rutasModel;
import com.cymap.ms_rutas.service.rutasService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/rutas")
public class rutasController {

    private static final Logger log = LoggerFactory.getLogger(rutasController.class);
    private final rutasService service;

    public rutasController(rutasService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<rutasModel> crearRuta(@Valid @RequestBody rutasModel ruta) {
        log.info("Creando ruta ={}", ruta.getNombre());
        return ResponseEntity.status(HttpStatus.CREATED).body(service.guardarRuta(ruta));
    }

    @GetMapping
    public ResponseEntity<List<rutasModel>> listar() {
        log.info("Listando rutas");
        return ResponseEntity.ok(service.obtenerTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        log.info("Buscando ruta id={}", id);
        rutasModel ruta = service.obtenerPorId(id);
        if (ruta != null) {
            return ResponseEntity.ok(ruta);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(java.util.Map.of("estado", 404, "mensaje", "Ruta no encontrada", "id", id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id,
                                        @Valid @RequestBody rutasModel ruta) {
        rutasModel actualizada = service.actualizar(id, ruta);
        if (actualizada != null) {
            return ResponseEntity.ok(actualizada);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(java.util.Map.of("estado", 404, "mensaje", "Ruta no encontrada", "id", id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        if (service.eliminar(id)) {
            return ResponseEntity.ok(java.util.Map.of(
                    "estado", 200,
                    "mensaje", "Ruta eliminada correctamente",
                    "id", id));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(java.util.Map.of("estado", 404, "mensaje", "Ruta no encontrada", "id", id));
    }
}
