package com.cymap.ms_imagenes.service;

import java.util.List;
import java.util.Optional;

import com.cymap.ms_imagenes.model.imagenesModel;
import com.cymap.ms_imagenes.repository.imagenesRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

@Service
public class imagenesService {

    private static final Logger log =
            LoggerFactory.getLogger(imagenesService.class);

    private final imagenesRepository repo;
    private final WebClient webClientRutas;

    public imagenesService(
            imagenesRepository repo,
            @Qualifier("webClientRutas")
            WebClient webClientRutas) {
        this.repo = repo;
        this.webClientRutas = webClientRutas;
    }

    @CircuitBreaker(
            name = "imagenesCB",
            fallbackMethod = "fallbackRegistrar"
    )
    public imagenesModel registrar(
            imagenesModel imagen,
            String authorization) {

        validarRuta(imagen.getRutaId(), authorization);

        imagenesModel guardada = repo.save(imagen);

        log.info("Imagen guardada con ID {}", guardada.getId());

        return guardada;
    }

    public List<imagenesModel> listar() {
        return repo.findAll();
    }

    public imagenesModel obtenerPorId(Long id) {
        return repo.findById(id).orElse(null);
    }

    public List<imagenesModel> obtenerPorRutaId(Long rutaId) {
        return repo.findByRutaId(rutaId);
    }

    @CircuitBreaker(
            name = "imagenesCB",
            fallbackMethod = "fallbackActualizar"
    )
    public imagenesModel actualizar(
            Long id,
            imagenesModel nuevosDatos,
            String authorization) {

        Optional<imagenesModel> existente = repo.findById(id);

        if (existente.isEmpty()) {
            return null;
        }

        validarRuta(nuevosDatos.getRutaId(), authorization);

        imagenesModel imagen = existente.get();
        imagen.setRutaId(nuevosDatos.getRutaId());
        imagen.setUrlStorage(nuevosDatos.getUrlStorage());
        imagen.setPesoKb(nuevosDatos.getPesoKb());

        imagenesModel actualizada = repo.save(imagen);

        log.info("Imagen actualizada con ID {}", actualizada.getId());

        return actualizada;
    }

    public boolean eliminar(Long id) {

        if (!repo.existsById(id)) {
            return false;
        }

        repo.deleteById(id);

        log.info("Imagen eliminada con ID {}", id);

        return true;
    }

    private void validarRuta(
            Long rutaId,
            String authorization) {

        webClientRutas.get()
                .uri("/{id}", rutaId)
                .headers(headers ->
                        agregarAuthorization(headers, authorization)
                )
                .retrieve()

                .onStatus(
                        status -> status.value() == 401,
                        response -> Mono.error(
                                new RuntimeException(
                                        "El token enviado a ms-rutas no es válido"
                                )
                        )
                )

                .onStatus(
                        status -> status.value() == 403,
                        response -> Mono.error(
                                new RuntimeException(
                                        "No tiene permisos para consultar rutas"
                                )
                        )
                )

                .onStatus(
                        status -> status.value() == 404,
                        response -> Mono.error(
                                new RuntimeException(
                                        "La ruta con ID "
                                                + rutaId
                                                + " no existe"
                                )
                        )
                )

                .onStatus(
                        HttpStatusCode::is5xxServerError,
                        response -> Mono.error(
                                new RuntimeException(
                                        "El servicio de rutas no está disponible"
                                )
                        )
                )

                .bodyToMono(Object.class)
                .block();
    }

    private void agregarAuthorization(
            HttpHeaders headers,
            String authorization) {

        if (authorization != null
                && !authorization.isBlank()) {

            headers.set(
                    HttpHeaders.AUTHORIZATION,
                    authorization
            );
        }
    }

    public imagenesModel fallbackRegistrar(
            imagenesModel imagen,
            String authorization,
            Throwable throwable) {

        throw new RuntimeException(obtenerMensaje(throwable));
    }

    public imagenesModel fallbackActualizar(
            Long id,
            imagenesModel imagen,
            String authorization,
            Throwable throwable) {

        throw new RuntimeException(obtenerMensaje(throwable));
    }

    private String obtenerMensaje(Throwable throwable) {

        if (throwable.getMessage() == null
                || throwable.getMessage().isBlank()) {
            return "No se pudo validar la ruta";
        }

        return throwable.getMessage();
    }
}
