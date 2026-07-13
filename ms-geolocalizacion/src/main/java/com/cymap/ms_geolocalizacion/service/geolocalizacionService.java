package com.cymap.ms_geolocalizacion.service;

import com.cymap.ms_geolocalizacion.model.geolocalizacionModel;
import com.cymap.ms_geolocalizacion.repository.geolocalizacionRepository;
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
import java.util.Optional;

@Service
public class geolocalizacionService {

    private static final Logger log = LoggerFactory.getLogger(geolocalizacionService.class);

    @Autowired
    private geolocalizacionRepository repo;

    @Autowired
    @Qualifier("webClientUsuarios")
    private WebClient webClientUsuarios;

    public Mono<geolocalizacionModel> registrarReactivo(geolocalizacionModel g) {
        return registrarReactivo(g, null);
    }

    @CircuitBreaker(name = "geolocalizacionCB", fallbackMethod = "fallbackRegistrar")
    public Mono<geolocalizacionModel> registrarReactivo(geolocalizacionModel g, String authorization) {
        log.info("Validando usuario con ID {}", g.getUsuarioId());

        return webClientUsuarios.get()
                .uri("/{id}", g.getUsuarioId())
                .headers(headers -> {
                    if (authorization != null && !authorization.isBlank()) {
                        headers.set("Authorization", authorization);
                    }
                })
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response ->
                        Mono.error(new RuntimeException("El usuario con ID " + g.getUsuarioId() + " no existe")))
                .bodyToMono(Object.class)
                .defaultIfEmpty(new Object())
                .map(respuesta -> {
                    log.info("Usuario {} validado. Guardando geolocalización", g.getUsuarioId());
                    return repo.save(g);
                });
    }

    public Mono<geolocalizacionModel> fallbackRegistrar(geolocalizacionModel g,
                                                        String authorization,
                                                        Throwable t) {
        log.error("Fallback de geolocalización activado: {}", t.getMessage());
        if (t.getMessage() != null && t.getMessage().contains("no existe")) {
            return Mono.error(new RuntimeException(t.getMessage()));
        }
        return Mono.error(new RuntimeException(
                "El servicio de verificación de usuarios no está disponible en este momento"));
    }

    public geolocalizacionModel registrar(geolocalizacionModel g) { return repo.save(g); }
    public List<geolocalizacionModel> listar() { return repo.findAll(); }
    public geolocalizacionModel obtenerPorId(Long id) { return repo.findById(id).orElse(null); }
    public geolocalizacionModel obtenerUltimaUbicacion(Long usuarioId) {
        return repo.findTopByUsuarioIdOrderByIdDesc(usuarioId).orElse(null);
    }

    public geolocalizacionModel actualizar(Long id, geolocalizacionModel nuevosDatos) {
        Optional<geolocalizacionModel> existente = repo.findById(id);
        if (existente.isEmpty()) return null;
        geolocalizacionModel g = existente.get();
        g.setUsuarioId(nuevosDatos.getUsuarioId());
        g.setLatitud(nuevosDatos.getLatitud());
        g.setLongitud(nuevosDatos.getLongitud());
        return repo.save(g);
    }

    public boolean eliminar(Long id) {
        if (!repo.existsById(id)) return false;
        repo.deleteById(id);
        return true;
    }
}
