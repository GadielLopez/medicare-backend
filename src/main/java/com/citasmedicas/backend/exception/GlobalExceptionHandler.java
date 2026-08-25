package com.citasmedicas.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>>
    manejarRuntimeException(
            RuntimeException ex) {

        Map<String, Object> respuesta =
                new HashMap<>();

        respuesta.put(
                "timestamp",
                LocalDateTime.now()
        );

        respuesta.put(
                "status",
                HttpStatus.BAD_REQUEST.value()
        );

        respuesta.put(
                "error",
                ex.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(respuesta);
    }

    @ExceptionHandler(
            MethodArgumentNotValidException.class
    )
    public ResponseEntity<Map<String, Object>>
    manejarValidacion(
            MethodArgumentNotValidException ex) {

        Map<String, Object> errores =
                new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errores.put(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        Map<String, Object> respuesta =
                new HashMap<>();

        respuesta.put(
                "timestamp",
                LocalDateTime.now()
        );

        respuesta.put(
                "status",
                HttpStatus.BAD_REQUEST.value()
        );

        respuesta.put(
                "error",
                "Error de validación"
        );

        respuesta.put(
                "detalles",
                errores
        );

        return ResponseEntity
                .badRequest()
                .body(respuesta);
    }
}

