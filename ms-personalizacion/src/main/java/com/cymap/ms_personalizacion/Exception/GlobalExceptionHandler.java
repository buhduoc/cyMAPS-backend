package com.cymap.ms_personalizacion.Exception;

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
        respuesta.put("estado", HttpStatus.BAD_REQUEST.value());
        respuesta.put("mensaje", "Error de validación");
        respuesta.put("errores", errores);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(respuesta);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> manejarResponseStatusException(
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
    public ResponseEntity<Map<String, Object>> manejarRuntimeException(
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

        return ResponseEntity
                .status(estado)
                .body(respuesta);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> manejarException(
            Exception exception) {

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("fecha", LocalDateTime.now());
        respuesta.put(
                "estado",
                HttpStatus.INTERNAL_SERVER_ERROR.value()
        );
        respuesta.put(
                "mensaje",
                "Error interno del servidor"
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(respuesta);
    }

    private HttpStatus determinarEstado(String mensaje) {

        String mensajeNormalizado = mensaje.toLowerCase();

        if (mensajeNormalizado.contains("no existe")
                || mensajeNormalizado.contains("no encontrada")
                || mensajeNormalizado.contains("no encontrado")) {
            return HttpStatus.NOT_FOUND;
        }

        if (mensajeNormalizado.contains("token")
                || mensajeNormalizado.contains("no autorizado")
                || mensajeNormalizado.contains("authorization")) {
            return HttpStatus.UNAUTHORIZED;
        }

        if (mensajeNormalizado.contains("no está disponible")
                || mensajeNormalizado.contains("servicio no disponible")) {
            return HttpStatus.SERVICE_UNAVAILABLE;
        }

        return HttpStatus.BAD_REQUEST;
    }
}