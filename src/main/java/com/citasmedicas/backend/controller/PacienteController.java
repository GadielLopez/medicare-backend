package com.citasmedicas.backend.controller;

import com.citasmedicas.backend.dto.PacienteRequest;
import com.citasmedicas.backend.dto.PacienteResponse;
import com.citasmedicas.backend.service.PacienteService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pacientes")
@CrossOrigin(origins = "*")
public class PacienteController {

    private final PacienteService pacienteService;

    public PacienteController(
            PacienteService pacienteService) {

        this.pacienteService =
                pacienteService;
    }

    /* =========================================
       REGISTRAR
    ========================================= */

    @PostMapping
    public ResponseEntity<PacienteResponse>
    registrarPaciente(
            @Valid
            @RequestBody
            PacienteRequest request) {

        return ResponseEntity
                .status(
                        HttpStatus.CREATED
                )
                .body(
                        pacienteService
                                .registrarPaciente(
                                        request
                                )
                );
    }

    /* =========================================
       LISTAR
    ========================================= */

    @GetMapping
    public ResponseEntity<List<PacienteResponse>>
    listarPacientes() {

        return ResponseEntity.ok(
                pacienteService
                        .listarPacientes()
        );
    }

    /* =========================================
       ACTIVOS
    ========================================= */

    @GetMapping("/activos")
    public ResponseEntity<List<PacienteResponse>>
    listarPacientesActivos() {

        return ResponseEntity.ok(
                pacienteService
                        .listarPacientesActivos()
        );
    }

    /* =========================================
       MI PERFIL
    ========================================= */

    @GetMapping("/mi-perfil")
    public ResponseEntity<PacienteResponse>
    obtenerMiPerfil() {

        return ResponseEntity.ok(
                pacienteService
                        .obtenerMiPerfil()
        );
    }

    /* =========================================
       BUSCAR
    ========================================= */

    @GetMapping("/{id}")
    public ResponseEntity<PacienteResponse>
    buscarPaciente(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                pacienteService
                        .buscarPorId(
                                id
                        )
        );
    }

    /* =========================================
       ACTIVAR / DESACTIVAR
    ========================================= */

    @PutMapping("/{id}/estado")
    public ResponseEntity<Map<String, String>>
    cambiarEstado(
            @PathVariable Long id,
            @RequestParam boolean activo) {

        pacienteService
                .cambiarEstado(
                        id,
                        activo
                );

        return ResponseEntity.ok(
                Map.of(
                        "mensaje",
                        activo
                                ? "Paciente activado correctamente"
                                : "Paciente desactivado correctamente"
                )
        );
    }

    /* =========================================
       ELIMINAR
    ========================================= */

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>>
    eliminarPaciente(
            @PathVariable Long id) {

        pacienteService
                .eliminarDefinitivamente(
                        id
                );

        return ResponseEntity.ok(
                Map.of(
                        "mensaje",
                        "Paciente eliminado definitivamente"
                )
        );
    }
}