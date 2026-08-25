package com.citasmedicas.backend.controller;

import com.citasmedicas.backend.dto.ClinicaRequest;
import com.citasmedicas.backend.dto.ClinicaResponse;
import com.citasmedicas.backend.service.ClinicaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/clinicas")
@CrossOrigin(origins = "*")
public class ClinicaController {

    private final ClinicaService clinicaService;

    public ClinicaController(
            ClinicaService clinicaService) {

        this.clinicaService =
                clinicaService;
    }

    @PostMapping
    public ResponseEntity<ClinicaResponse>
    registrarClinica(
            @Valid
            @RequestBody
            ClinicaRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        clinicaService
                                .registrarClinica(
                                        request
                                )
                );
    }

    @GetMapping
    public ResponseEntity<List<ClinicaResponse>>
    listarClinicas() {

        return ResponseEntity.ok(
                clinicaService
                        .listarClinicas()
        );
    }

    @GetMapping("/activas")
    public ResponseEntity<List<ClinicaResponse>>
    listarActivas() {

        return ResponseEntity.ok(
                clinicaService
                        .listarClinicasActivas()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClinicaResponse>
    buscarClinica(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                clinicaService
                        .buscarPorId(id)
        );
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<Map<String, String>>
    cambiarEstado(
            @PathVariable Long id,
            @RequestParam boolean activo) {

        clinicaService.cambiarEstado(
                id,
                activo
        );

        return ResponseEntity.ok(
                Map.of(
                        "mensaje",
                        activo
                                ? "Clínica activada correctamente"
                                : "Clínica desactivada correctamente"
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>>
    eliminarClinica(
            @PathVariable Long id) {

        clinicaService
                .eliminarDefinitivamente(
                        id
                );

        return ResponseEntity.ok(
                Map.of(
                        "mensaje",
                        "Clínica eliminada definitivamente"
                )
        );
    }
}