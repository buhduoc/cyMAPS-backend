package com.cymap.ms_historial.service;

import java.util.List;
import java.util.Optional;

import com.cymap.ms_historial.model.historialModel;
import com.cymap.ms_historial.repository.historialRepository;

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
public class historialService {

    private static final Logger log =
            LoggerFactory.getLogger(historialService.class);

    private final historialRepository repo;
    private final WebClient webClientUsuarios;
    private final WebClient webClientRutas;

    public historialService(
            historialRepository repo,
            @Qualifier("webClientUsuarios")
            WebClient webClientUsuarios,
            @Qualifier("webClientRutas")
            WebClient webClientRutas) {

        this.repo = repo;
        this.webClientUsuarios = webClientUsuarios;
        this.webClientRutas = webClientRutas;
    }

    @CircuitBreaker(
            name = "historialCB",
            fallbackMethod = "fallbackRegistrar"
    )
    public historialModel registrar(
            historialModel historial,
            String authorization) {

        validarUsuario(historial.getUsuarioId(), authorization);
        validarRuta(historial.getRutaId(), authorization);

        historialModel guardado = repo.save(historial);

        log.info("Historial guardado con ID {}", guardado.getId());

        return guardado;
    }

    public List<historialModel> listar() {
        return repo.findAll();
    }

    public historialModel obtenerPorId(Long id) {
        return repo.findById(id).orElse(null);
    }

    public List<historialModel> obtenerPorUsuarioId(Long usuarioId) {
        return repo.findByUsuarioId(usuarioId);
    }

    @CircuitBreaker(
            name = "historialCB",
            fallbackMethod = "fallbackActualizar"
    )
    public historialModel actualizar(
            Long id,
            historialModel nuevosDatos,
            String authorization) {

        Optional<historialModel> existente = repo.findById(id);

        if (existente.isEmpty()) {
            return null;
        }

        validarUsuario(nuevosDatos.getUsuarioId(), authorization);
        validarRuta(nuevosDatos.getRutaId(), authorization);

        historialModel historial = existente.get();

        historial.setUsuarioId(nuevosDatos.getUsuarioId());
        historial.setRutaId(nuevosDatos.getRutaId());
        historial.setFechaRealizada(nuevosDatos.getFechaRealizada());
        historial.setTiempoMinutos(nuevosDatos.getTiempoMinutos());

        historialModel actualizado = repo.save(historial);

        log.info("Historial actualizado con ID {}", actualizado.getId());

        return actualizado;
    }

    public boolean eliminar(Long id) {

        if (!repo.existsById(id)) {
            return false;
        }

        repo.deleteById(id);
        log.info("Historial eliminado con ID {}", id);
        return true;
    }

    private void validarUsuario(
            Long usuarioId,
            String authorization) {

        webClientUsuarios.get()
                .uri("/{id}", usuarioId)
                .headers(headers ->
                        agregarAuthorization(headers, authorization)
                )
                .retrieve()
                .onStatus(
                        HttpStatusCode::is4xxClientError,
                        response -> Mono.error(
                                new RuntimeException(
                                        "El usuario con ID "
                                                + usuarioId
                                                + " no existe"
                                )
                        )
                )
                .onStatus(
                        HttpStatusCode::is5xxServerError,
                        response -> Mono.error(
                                new RuntimeException(
                                        "El servicio de usuarios no está disponible"
                                )
                        )
                )
                .bodyToMono(Object.class)
                .block();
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
                        HttpStatusCode::is4xxClientError,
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

    public historialModel fallbackRegistrar(
            historialModel historial,
            String authorization,
            Throwable throwable) {

        throw new RuntimeException(obtenerMensaje(throwable));
    }

    public historialModel fallbackActualizar(
            Long id,
            historialModel historial,
            String authorization,
            Throwable throwable) {

        throw new RuntimeException(obtenerMensaje(throwable));
    }

    private String obtenerMensaje(Throwable throwable) {

        if (throwable.getMessage() == null
                || throwable.getMessage().isBlank()) {
            return "No se pudo validar el usuario o la ruta";
        }

        return throwable.getMessage();
    }
}
