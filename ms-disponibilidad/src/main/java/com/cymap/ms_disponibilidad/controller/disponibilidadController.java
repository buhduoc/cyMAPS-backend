package com.cymap.ms_disponibilidad.controller;

import com.cymap.ms_disponibilidad.model.disponibilidadModel;
import com.cymap.ms_disponibilidad.service.disponibilidadService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/disponibilidad")
public class disponibilidadController {

    private static final Logger log =
            LoggerFactory.getLogger(disponibilidadController.class);

    private final disponibilidadService service;

    public disponibilidadController(disponibilidadService service) {
        this.service = service;
    }

    @PostMapping
    public Mono<ResponseEntity<Object>> crear(
            @Valid @RequestBody disponibilidadModel disponibilidad,
            @RequestHeader(
                    value = "Authorization",
                    required = false
            ) String authorization) {

        log.info(
                "Solicitud POST para registrar disponibilidad de la ruta {}",
                disponibilidad.getRutaId()
        );

        if (authorization == null || authorization.isBlank()) {
            log.warn("Solicitud sin token de autorización");

            return Mono.just(
                    ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(Map.of(
                                    "estado", 401,
                                    "mensaje", "Debe enviar el token de autorización"
                            ))
            );
        }

        return service.registrarReactivo(disponibilidad, authorization)

                .map(guardado -> {
                    log.info(
                            "Disponibilidad registrada correctamente con ID {}",
                            guardado.getId()
                    );

                    return ResponseEntity
                            .status(HttpStatus.CREATED)
                            .body((Object) guardado);
                })

                .onErrorResume(
                        WebClientResponseException.Unauthorized.class,
                        error -> {
                            log.error(
                                    "Token rechazado por ms-rutas: {}",
                                    error.getMessage()
                            );

                            return Mono.just(
                                    ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                            .body(Map.of(
                                                    "estado", 401,
                                                    "mensaje", "El token es inválido o está vencido"
                                            ))
                            );
                        }
                )

                .onErrorResume(
                        WebClientResponseException.Forbidden.class,
                        error -> {
                            log.error(
                                    "Acceso denegado al consultar ms-rutas: {}",
                                    error.getMessage()
                            );

                            return Mono.just(
                                    ResponseEntity.status(HttpStatus.FORBIDDEN)
                                            .body(Map.of(
                                                    "estado", 403,
                                                    "mensaje",
                                                    "No tiene autorización para consultar la ruta"
                                            ))
                            );
                        }
                )

                .onErrorResume(
                        WebClientResponseException.NotFound.class,
                        error -> {
                            log.warn(
                                    "La ruta {} no existe",
                                    disponibilidad.getRutaId()
                            );

                            return Mono.just(
                                    ResponseEntity.status(HttpStatus.NOT_FOUND)
                                            .body(Map.of(
                                                    "estado", 404,
                                                    "mensaje", "La ruta indicada no existe"
                                            ))
                            );
                        }
                )

                .onErrorResume(
                        WebClientResponseException.class,
                        error -> {
                            log.error(
                                    "Error al comunicarse con ms-rutas. Estado: {}, mensaje: {}",
                                    error.getStatusCode(),
                                    error.getMessage()
                            );

                            return Mono.just(
                                    ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                                            .body(Map.of(
                                                    "estado", 502,
                                                    "mensaje",
                                                    "No se pudo obtener una respuesta válida de ms-rutas"
                                            ))
                            );
                        }
                )

                .onErrorResume(error -> {
                    log.error(
                            "Error al registrar disponibilidad",
                            error
                    );

                    String mensaje = error.getMessage() != null
                            ? error.getMessage()
                            : "Error interno al registrar la disponibilidad";

                    return Mono.just(
                            ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                    .body(Map.of(
                                            "estado", 400,
                                            "mensaje", mensaje
                                    ))
                    );
                });
    }

    @GetMapping
    public ResponseEntity<List<disponibilidadModel>> listar() {

        log.info("Solicitud GET para listar disponibilidades");

        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {

        log.info("Solicitud GET para buscar disponibilidad con ID {}", id);

        disponibilidadModel encontrado = service.obtenerPorId(id);

        if (encontrado != null) {
            return ResponseEntity.ok(encontrado);
        }

        log.warn("No se encontró disponibilidad con ID {}", id);

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "estado", 404,
                        "mensaje", "Disponibilidad no encontrada"
                ));
    }

    @GetMapping("/ruta/{rutaId}")
    public ResponseEntity<?> buscarPorRutaId(@PathVariable Long rutaId) {

        log.info(
                "Solicitud GET para buscar disponibilidad de la ruta {}",
                rutaId
        );

        disponibilidadModel disponibilidad =
                service.obtenerPorRutaId(rutaId);

        if (disponibilidad != null) {
            return ResponseEntity.ok(disponibilidad);
        }

        log.warn(
                "No existe disponibilidad para la ruta {}",
                rutaId
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "estado", 404,
                        "mensaje",
                        "No existe disponibilidad para la ruta indicada"
                ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody disponibilidadModel disponibilidad) {

        log.info(
                "Solicitud PUT para actualizar disponibilidad con ID {}",
                id
        );

        disponibilidadModel actualizado =
                service.actualizar(id, disponibilidad);

        if (actualizado != null) {
            return ResponseEntity.ok(actualizado);
        }

        log.warn(
                "No se pudo actualizar porque no existe disponibilidad con ID {}",
                id
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "estado", 404,
                        "mensaje", "Disponibilidad no encontrada"
                ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {

        log.info(
                "Solicitud DELETE para eliminar disponibilidad con ID {}",
                id
        );

        if (service.eliminar(id)) {
            log.info(
                    "Disponibilidad con ID {} eliminada correctamente",
                    id
            );

            return ResponseEntity.ok(
                    Map.of(
                            "estado", 200,
                            "mensaje",
                            "Disponibilidad eliminada correctamente"
                    )
            );
        }

        log.warn(
                "No se pudo eliminar porque no existe disponibilidad con ID {}",
                id
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "estado", 404,
                        "mensaje", "Disponibilidad no encontrada"
                ));
    }
}