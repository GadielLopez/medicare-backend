package com.citasmedicas.backend.controller;

import com.citasmedicas.backend.dto.CitaRequest;
import com.citasmedicas.backend.dto.CitaResponse;
import com.citasmedicas.backend.entity.EstadoCita;
import com.citasmedicas.backend.service.CitaService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/citas")
@CrossOrigin(origins = "*")
public class CitaController {

    private final CitaService citaService;

    public CitaController(
            CitaService citaService) {

        this.citaService =
                citaService;
    }

    /* =========================================
       REGISTRAR
    ========================================= */

    @PostMapping
    public ResponseEntity<CitaResponse>
    registrarCita(
            @Valid
            @RequestBody
            CitaRequest request) {

        return ResponseEntity
                .status(
                        HttpStatus.CREATED
                )
                .body(
                        citaService
                                .registrarCita(
                                        request
                                )
                );
    }

    /* =========================================
       LISTAR SEGÚN ROL
    ========================================= */

    @GetMapping
    public ResponseEntity<List<CitaResponse>>
    listarCitas() {

        return ResponseEntity.ok(
                citaService.listarCitas()
        );
    }

    /* =========================================
       MIS CITAS
    ========================================= */

    @GetMapping("/mis-citas")
    public ResponseEntity<List<CitaResponse>>
    listarMisCitas() {

        return ResponseEntity.ok(
                citaService
                        .listarMisCitas()
        );
    }

    /* =========================================
       POR FECHA
    ========================================= */

    @GetMapping("/fecha/{fecha}")
    public ResponseEntity<List<CitaResponse>>
    listarPorFecha(
            @PathVariable
            LocalDate fecha) {

        return ResponseEntity.ok(
                citaService
                        .listarPorFecha(
                                fecha
                        )
        );
    }

    /* =========================================
       POR MÉDICO
    ========================================= */

    @GetMapping("/medico/{idMedico}")
    public ResponseEntity<List<CitaResponse>>
    listarPorMedico(
            @PathVariable
            Long idMedico) {

        return ResponseEntity.ok(
                citaService
                        .listarPorMedico(
                                idMedico
                        )
        );
    }

    /* =========================================
       POR PACIENTE
    ========================================= */

    @GetMapping("/paciente/{idPaciente}")
    public ResponseEntity<List<CitaResponse>>
    listarPorPaciente(
            @PathVariable
            Long idPaciente) {

        return ResponseEntity.ok(
                citaService
                        .listarPorPaciente(
                                idPaciente
                        )
        );
    }

    /* =========================================
       POR ESTADO
    ========================================= */

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<CitaResponse>>
    listarPorEstado(
            @PathVariable
            EstadoCita estado) {

        return ResponseEntity.ok(
                citaService
                        .listarPorEstado(
                                estado
                        )
        );
    }

    /* =========================================
       BUSCAR POR ID
    ========================================= */

    @GetMapping("/{id}")
    public ResponseEntity<CitaResponse>
    buscarCita(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                citaService
                        .buscarPorId(
                                id
                        )
        );
    }

    /* =========================================
       CAMBIAR ESTADO
    ========================================= */

    @PutMapping("/{id}/estado")
    public ResponseEntity<CitaResponse>
    cambiarEstado(
            @PathVariable Long id,
            @RequestParam
            EstadoCita estado) {

        return ResponseEntity.ok(
                citaService
                        .cambiarEstado(
                                id,
                                estado
                        )
        );
    }

    /* =========================================
       ELIMINAR
    ========================================= */

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>>
    eliminarCita(
            @PathVariable Long id) {

        citaService
                .eliminarCita(
                        id
                );

        return ResponseEntity.ok(
                Map.of(
                        "mensaje",
                        "Cita eliminada definitivamente"
                )
        );
    }
}