package com.cymap.ms_comentarios.service;

import com.cymap.ms_comentarios.model.comentariosModel;
import com.cymap.ms_comentarios.repository.comentariosRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;

@Service
public class comentariosService {

    @Autowired
    private comentariosRepository repo;

    @Autowired
    @Qualifier("webClientUsuarios")
    private WebClient webClientUsuarios;

    @Autowired
    @Qualifier("webClientRutas")
    private WebClient webClientRutas;

    public comentariosModel registrar(comentariosModel comentario) {
        return registrar(comentario, null);
    }

    @CircuitBreaker(name = "comentariosCB", fallbackMethod = "fallbackRegistrar")
    public comentariosModel registrar(comentariosModel comentario, String authorization) {
        validarUsuario(comentario.getUsuarioId(), authorization);
        validarRuta(comentario.getRutaId(), authorization);
        return repo.save(comentario);
    }

    private void validarUsuario(Long usuarioId, String authorization) {
        webClientUsuarios.get()
                .uri("/{id}", usuarioId)
                .headers(headers -> agregarAuthorization(headers, authorization))
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError,
                        response -> Mono.error(new RuntimeException("El usuario con ID " + usuarioId + " no existe")))
                .onStatus(HttpStatusCode::is5xxServerError,
                        response -> Mono.error(new RuntimeException("El servicio de usuarios no está disponible")))
                .bodyToMono(Object.class)
                .block();
    }

    private void validarRuta(Long rutaId, String authorization) {
        webClientRutas.get()
                .uri("/{id}", rutaId)
                .headers(headers -> agregarAuthorization(headers, authorization))
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError,
                        response -> Mono.error(new RuntimeException("La ruta con ID " + rutaId + " no existe")))
                .onStatus(HttpStatusCode::is5xxServerError,
                        response -> Mono.error(new RuntimeException("El servicio de rutas no está disponible")))
                .bodyToMono(Object.class)
                .block();
    }

    private void agregarAuthorization(org.springframework.http.HttpHeaders headers, String authorization) {
        if (authorization != null && !authorization.isBlank()) {
            headers.set("Authorization", authorization);
        }
    }

    public comentariosModel fallbackRegistrar(comentariosModel comentario, String authorization, Throwable throwable) {
        String mensaje = throwable.getMessage() == null
                ? "No se pudo validar el comentario"
                : throwable.getMessage();
        throw new RuntimeException(mensaje);
    }

    public List<comentariosModel> listar() {
        return repo.findAll();
    }

    public comentariosModel obtenerPorId(Long id) {
        return repo.findById(id).orElse(null);
    }

    public List<comentariosModel> obtenerPorRutaId(Long rutaId) {
        return repo.findByRutaId(rutaId);
    }

    public comentariosModel actualizar(Long id, comentariosModel nuevosDatos) {
        Optional<comentariosModel> comentarioExistente = repo.findById(id);
        if (comentarioExistente.isEmpty()) {
            return null;
        }

        comentariosModel comentario = comentarioExistente.get();
        comentario.setRutaId(nuevosDatos.getRutaId());
        comentario.setUsuarioId(nuevosDatos.getUsuarioId());
        comentario.setContenido(nuevosDatos.getContenido());
        return repo.save(comentario);
    }

    public boolean eliminar(Long id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        return true;
    }
}
