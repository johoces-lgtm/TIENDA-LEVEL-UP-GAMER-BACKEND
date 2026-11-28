package cl.duoc.levelup.controller;

import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> manejarError(
        ResponseStatusException error
    ) {
        String mensaje = error.getReason() == null
            ? "No fue posible completar la operacion."
            : error.getReason();

        return ResponseEntity
            .status(error.getStatusCode())
            .body(Map.of("mensaje", mensaje));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> manejarValidacion(
        MethodArgumentNotValidException error
    ) {
        String mensaje = error.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(campo -> campo.getField() + ": " + campo.getDefaultMessage())
            .findFirst()
            .orElse("Los datos enviados no son validos.");

        return ResponseEntity
            .badRequest()
            .body(Map.of("mensaje", mensaje));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> manejarIntegridad(
        DataIntegrityViolationException error
    ) {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(Map.of(
                "mensaje",
                "La operacion viola una restriccion de integridad."
            ));
    }
}