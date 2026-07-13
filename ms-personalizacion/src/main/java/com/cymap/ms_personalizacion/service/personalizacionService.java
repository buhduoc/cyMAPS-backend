package com.cymap.ms_personalizacion.service;

import com.cymap.ms_personalizacion.model.personalizacionModel;
import com.cymap.ms_personalizacion.repository.personalizacionRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;

@Service
public class personalizacionService {

    private static final Logger log =
            LoggerFactory.getLogger(personalizacionService.class);

    private final personalizacionRepository repo;
    private final WebClient webClientUsuarios;

    public personalizacionService(
            personalizacionRepository repo,
            @Qualifier("webClientUsuarios") WebClient webClientUsuarios) {
        this.repo = repo;
        this.webClientUsuarios = webClientUsuarios;
    }

    @CircuitBreaker(
            name = "personalizacionCB",
            fallbackMethod = "fallbackRegistrar"
    )
    public personalizacionModel registrar(
            personalizacionModel personalizacion,
            String authorization) {

        validarUsuario(
                personalizacion.getUsuarioId(),
                authorization
        );

        personalizacionModel entidad =
                repo.findByUsuarioId(personalizacion.getUsuarioId())
                        .map(existente -> {
                            existente.setColorRutaHex(
                                    personalizacion.getColorRutaHex()
                            );
                            existente.setModoOscuro(
                                    personalizacion.isModoOscuro()
                            );
                            existente.setVistaMapaDefecto(
                                    personalizacion.getVistaMapaDefecto()
                            );
                            return existente;
                        })
                        .orElse(personalizacion);

        personalizacionModel guardada = repo.save(entidad);

        log.info(
                "Personalización guardada con ID {}",
                guardada.getId()
        );

        return guardada;
    }

    public List<personalizacionModel> listar() {
        return repo.findAll();
    }

    public personalizacionModel obtenerPorId(Long id) {
        return repo.findById(id).orElse(null);
    }

    public personalizacionModel obtenerPorUsuarioId(Long usuarioId) {
        return repo.findByUsuarioId(usuarioId).orElse(null);
    }

    @CircuitBreaker(
            name = "personalizacionCB",
            fallbackMethod = "fallbackActualizar"
    )
    public personalizacionModel actualizar(
            Long id,
            personalizacionModel nuevasPreferencias,
            String authorization) {

        Optional<personalizacionModel> existente =
                repo.findById(id);

        if (existente.isEmpty()) {
            return null;
        }

        validarUsuario(
                nuevasPreferencias.getUsuarioId(),
                authorization
        );

        personalizacionModel personalizacion =
                existente.get();

        personalizacion.setUsuarioId(
                nuevasPreferencias.getUsuarioId()
        );
        personalizacion.setColorRutaHex(
                nuevasPreferencias.getColorRutaHex()
        );
        personalizacion.setModoOscuro(
                nuevasPreferencias.isModoOscuro()
        );
        personalizacion.setVistaMapaDefecto(
                nuevasPreferencias.getVistaMapaDefecto()
        );

        personalizacionModel actualizada =
                repo.save(personalizacion);

        log.info(
                "Personalización actualizada con ID {}",
                actualizada.getId()
        );

        return actualizada;
    }

    public boolean eliminar(Long id) {

        if (!repo.existsById(id)) {
            return false;
        }

        repo.deleteById(id);
        log.info("Personalización eliminada con ID {}", id);
        return true;
    }

    private void validarUsuario(
            Long usuarioId,
            String authorization) {

        webClientUsuarios.get()
                .uri("/{id}", usuarioId)
                .headers(headers ->
                        agregarAuthorization(
                                headers,
                                authorization
                        )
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

    public personalizacionModel fallbackRegistrar(
            personalizacionModel personalizacion,
            String authorization,
            Throwable throwable) {

        throw new RuntimeException(
                obtenerMensajeFallback(throwable)
        );
    }

    public personalizacionModel fallbackActualizar(
            Long id,
            personalizacionModel personalizacion,
            String authorization,
            Throwable throwable) {

        throw new RuntimeException(
                obtenerMensajeFallback(throwable)
        );
    }

    private String obtenerMensajeFallback(
            Throwable throwable) {

        if (throwable.getMessage() == null
                || throwable.getMessage().isBlank()) {
            return "No se pudo validar al usuario";
        }

        return throwable.getMessage();
    }
}