package com.cymap.ms_comunidad.service;

import com.cymap.ms_comunidad.model.comunidadModel;
import com.cymap.ms_comunidad.repository.comunidadRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class comunidadService {

    private static final Logger log = LoggerFactory.getLogger(comunidadService.class);

    @Autowired
    private comunidadRepository repo;

    @Autowired
    @Qualifier("webClientUsuarios")
    private WebClient webClientUsuarios;

    public Mono<comunidadModel> registrarReactivo(comunidadModel comunidad) {
        return registrarReactivo(comunidad, null);
    }

    @CircuitBreaker(name = "comunidadCB", fallbackMethod = "fallbackRegistrar")
    public Mono<comunidadModel> registrarReactivo(comunidadModel comunidad, String authorization) {
        log.info("Validando existencia del usuario {}", comunidad.getUsuarioId());

        return webClientUsuarios.get()
                .uri("/{id}", comunidad.getUsuarioId())
                .headers(headers -> {
                    if (authorization != null && !authorization.isBlank()) {
                        headers.set("Authorization", authorization);
                    }
                })
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response ->
                        Mono.error(new RuntimeException(
                                "El usuario con ID " + comunidad.getUsuarioId() + " no existe en el sistema.")))
                .onStatus(HttpStatusCode::is5xxServerError, response ->
                        Mono.error(new RuntimeException("El servicio de usuarios respondió con un error.")))
                .bodyToMono(Object.class)
                .then(Mono.fromCallable(() -> {
                    comunidadModel guardada = repo.save(comunidad);
                    log.info("Comunidad creada correctamente con ID {}", guardada.getId());
                    return guardada;
                }));
    }

    public Mono<comunidadModel> fallbackRegistrar(comunidadModel comunidad,
                                                  String authorization,
                                                  Throwable error) {
        log.error("Fallback al registrar comunidad: {}", error.getMessage());
        if (error.getMessage() != null && error.getMessage().contains("no existe")) {
            return Mono.error(new RuntimeException(error.getMessage()));
        }
        return Mono.error(new RuntimeException(
                "El servicio de verificación de usuarios no está disponible en este momento."));
    }

    public comunidadModel registrar(comunidadModel comunidad) {
        return repo.save(comunidad);
    }

    public List<comunidadModel> listar() {
        return repo.findAll();
    }

    public comunidadModel obtenerPorId(Long id) {
        return repo.findById(id).orElse(null);
    }

    public List<comunidadModel> obtenerPorUsuarioId(Long usuarioId) {
        return repo.findByUsuarioId(usuarioId);
    }

    public comunidadModel actualizar(Long id, comunidadModel nuevosDatos) {
        return repo.findById(id).map(comunidad -> {
            comunidad.setNombreGrupo(nuevosDatos.getNombreGrupo());
            comunidad.setDescripcion(nuevosDatos.getDescripcion());
            comunidad.setUsuarioId(nuevosDatos.getUsuarioId());
            return repo.save(comunidad);
        }).orElse(null);
    }

    public boolean eliminar(Long id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        return true;
    }
}
