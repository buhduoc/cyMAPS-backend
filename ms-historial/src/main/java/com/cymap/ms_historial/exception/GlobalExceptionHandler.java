package com.cymap.ms_historial.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidaciones(
            MethodArgumentNotValidException exception) {

        Map<String, String> errores = new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error -> errores.put(
                        error.getField(),
                        error.getDefaultMessage()
                ));

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("fecha", LocalDateTime.now());
        respuesta.put("estado", 400);
        respuesta.put("mensaje", "Error de validación");
        respuesta.put("errores", errores);

        return ResponseEntity.badRequest().body(respuesta);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> manejarResponseStatus(
            ResponseStatusException exception) {

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("fecha", LocalDateTime.now());
        respuesta.put("estado", exception.getStatusCode().value());
        respuesta.put(
                "mensaje",
                exception.getReason() != null
                        ? exception.getReason()
                        : "Error en la solicitud"
        );

        return ResponseEntity
                .status(exception.getStatusCode())
                .body(respuesta);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> manejarRuntime(
            RuntimeException exception) {

        String mensaje = exception.getMessage();

        if (mensaje == null || mensaje.isBlank()) {
            mensaje = "No se pudo completar la operación";
        }

        HttpStatus estado = determinarEstado(mensaje);

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("fecha", LocalDateTime.now());
        respuesta.put("estado", estado.value());
        respuesta.put("mensaje", mensaje);

        return ResponseEntity.status(estado).body(respuesta);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> manejarException(
            Exception exception) {

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("fecha", LocalDateTime.now());
        respuesta.put("estado", 500);
        respuesta.put("mensaje", "Error interno del servidor");

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(respuesta);
    }

    private HttpStatus determinarEstado(String mensaje) {

        String normalizado = mensaje.toLowerCase();

        if (normalizado.contains("no existe")
                || normalizado.contains("no encontrado")
                || normalizado.contains("no encontrada")) {
            return HttpStatus.NOT_FOUND;
        }

        if (normalizado.contains("token")
                || normalizado.contains("authorization")
                || normalizado.contains("no autorizado")) {
            return HttpStatus.UNAUTHORIZED;
        }

        if (normalizado.contains("no está disponible")
                || normalizado.contains("servicio no disponible")) {
            return HttpStatus.SERVICE_UNAVAILABLE;
        }

        return HttpStatus.BAD_REQUEST;
    }
}
