package com.cymap.ms_disponibilidad.service;

import com.cymap.ms_disponibilidad.model.disponibilidadModel;
import com.cymap.ms_disponibilidad.repository.disponibilidadRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class disponibilidadService {

    private static final Logger log =
            LoggerFactory.getLogger(disponibilidadService.class);

    private final disponibilidadRepository repo;
    private final WebClient webClientRutas;

    public disponibilidadService(
            disponibilidadRepository repo,
            @Qualifier("webClientRutas") WebClient webClientRutas
    ) {
        this.repo = repo;
        this.webClientRutas = webClientRutas;
    }

    @CircuitBreaker(
            name = "disponibilidadCB",
            fallbackMethod = "fallbackRegistrar"
    )
    public Mono<disponibilidadModel> registrarReactivo(
            disponibilidadModel disponibilidad,
            String authorization
    ) {

        log.info(
                "Validando existencia de la ruta con ID {}",
                disponibilidad.getRutaId()
        );

        return webClientRutas.get()
                .uri("/{id}", disponibilidad.getRutaId())
                .header("Authorization", authorization)
                .retrieve()

                .onStatus(
                        status -> status.value() == 401,
                        response -> Mono.error(
                                new WebClientResponseException(
                                        "Token inválido o vencido",
                                        HttpStatus.UNAUTHORIZED.value(),
                                        "Unauthorized",
                                        null,
                                        null,
                                        null
                                )
                        )
                )

                .onStatus(
                        status -> status.value() == 403,
                        response -> Mono.error(
                                new WebClientResponseException(
                                        "No tiene autorización para consultar la ruta",
                                        HttpStatus.FORBIDDEN.value(),
                                        "Forbidden",
                                        null,
                                        null,
                                        null
                                )
                        )
                )

                .onStatus(
                        status -> status.value() == 404,
                        response -> Mono.error(
                                new WebClientResponseException(
                                        "La ruta con ID "
                                                + disponibilidad.getRutaId()
                                                + " no existe",
                                        HttpStatus.NOT_FOUND.value(),
                                        "Not Found",
                                        null,
                                        null,
                                        null
                                )
                        )
                )

                .bodyToMono(Object.class)

                .flatMap(ruta -> guardarDisponibilidad(disponibilidad));
    }

    private Mono<disponibilidadModel> guardarDisponibilidad(
            disponibilidadModel nuevosDatos
    ) {

        Optional<disponibilidadModel> existente =
                repo.findByRutaId(nuevosDatos.getRutaId());

        disponibilidadModel entidad;

        if (existente.isPresent()) {
            entidad = existente.get();
            entidad.setEstado(nuevosDatos.getEstado());
            entidad.setMotivo(nuevosDatos.getMotivo());

            log.info(
                    "Actualizando disponibilidad existente para la ruta {}",
                    nuevosDatos.getRutaId()
            );

        } else {
            entidad = nuevosDatos;

            log.info(
                    "Creando disponibilidad para la ruta {}",
                    nuevosDatos.getRutaId()
            );
        }

        entidad.setUltimaActualizacion(
                LocalDateTime.now().toString()
        );

        disponibilidadModel guardado = repo.save(entidad);

        log.info(
                "Disponibilidad guardada correctamente con ID {}",
                guardado.getId()
        );

        return Mono.just(guardado);
    }

    public Mono<disponibilidadModel> fallbackRegistrar(
            disponibilidadModel disponibilidad,
            String authorization,
            Throwable error
    ) {

        log.error(
                "Fallback activado al validar la ruta {}. Causa: {}",
                disponibilidad.getRutaId(),
                error.getMessage()
        );

        /*
         * Los errores de respuesta de ms-rutas se mantienen
         * para que el controller pueda devolver 401, 403 o 404.
         */
        if (error instanceof WebClientResponseException) {
            return Mono.error(error);
        }

        return Mono.error(
                new RuntimeException(
                        "El servicio de rutas no está disponible en este momento"
                )
        );
    }

    public disponibilidadModel registrar(
            disponibilidadModel disponibilidad
    ) {

        disponibilidad.setUltimaActualizacion(
                LocalDateTime.now().toString()
        );

        return repo.save(disponibilidad);
    }

    public List<disponibilidadModel> listar() {
        return repo.findAll();
    }

    public disponibilidadModel obtenerPorId(Long id) {
        return repo.findById(id).orElse(null);
    }

    public disponibilidadModel obtenerPorRutaId(Long rutaId) {
        return repo.findByRutaId(rutaId).orElse(null);
    }

    public disponibilidadModel actualizar(
            Long id,
            disponibilidadModel nuevosDatos
    ) {

        Optional<disponibilidadModel> existente =
                repo.findById(id);

        if (existente.isEmpty()) {
            return null;
        }

        disponibilidadModel disponibilidad = existente.get();

        disponibilidad.setRutaId(nuevosDatos.getRutaId());
        disponibilidad.setEstado(nuevosDatos.getEstado());
        disponibilidad.setMotivo(nuevosDatos.getMotivo());
        disponibilidad.setUltimaActualizacion(
                LocalDateTime.now().toString()
        );

        return repo.save(disponibilidad);
    }

    public boolean eliminar(Long id) {

        if (!repo.existsById(id)) {
            return false;
        }

        repo.deleteById(id);
        return true;
    }
}