package com.citasmedicas.backend.controller;

import com.citasmedicas.backend.dto.RecepcionistaRequest;
import com.citasmedicas.backend.dto.RecepcionistaResponse;
import com.citasmedicas.backend.service.RecepcionistaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recepcionistas")
@CrossOrigin(origins = "*")
public class RecepcionistaController {

    private final RecepcionistaService recepcionistaService;

    public RecepcionistaController(
            RecepcionistaService recepcionistaService) {

        this.recepcionistaService = recepcionistaService;
    }

    @PostMapping
    public ResponseEntity<RecepcionistaResponse> registrarRecepcionista(
            @Valid @RequestBody RecepcionistaRequest request) {

        RecepcionistaResponse response =
                recepcionistaService.registrarRecepcionista(
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<RecepcionistaResponse>>
    listarRecepcionistas() {

        return ResponseEntity.ok(
                recepcionistaService.listarRecepcionistas()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecepcionistaResponse> buscarRecepcionista(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                recepcionistaService.buscarPorId(id)
        );
    }
}
