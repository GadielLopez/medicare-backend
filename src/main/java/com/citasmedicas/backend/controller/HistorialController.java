package com.citasmedicas.backend.controller;

import com.citasmedicas.backend.dto.HistorialResponse;
import com.citasmedicas.backend.dto.PacienteResponse;
import com.citasmedicas.backend.service.HistorialService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/historial")
@CrossOrigin(origins = "*")
public class HistorialController {

    private final HistorialService historialService;

    public HistorialController(
            HistorialService historialService) {

        this.historialService =
                historialService;
    }

    /* =========================================
       MI HISTORIAL
       PACIENTE
    ========================================= */

    @GetMapping("/mi-historial")
    public ResponseEntity<HistorialResponse>
    obtenerMiHistorial() {

        return ResponseEntity.ok(
                historialService
                        .obtenerMiHistorial()
        );
    }

    /* =========================================
       MIS PACIENTES ATENDIDOS
       MÉDICO
    ========================================= */

    @GetMapping("/mis-pacientes-atendidos")
    public ResponseEntity<List<PacienteResponse>>
    listarMisPacientesAtendidos() {

        return ResponseEntity.ok(
                historialService
                        .listarMisPacientesAtendidos()
        );
    }

    /* =========================================
       HISTORIAL POR PACIENTE
    ========================================= */

    @GetMapping("/paciente/{idPaciente}")
    public ResponseEntity<HistorialResponse>
    obtenerHistorial(
            @PathVariable
            Long idPaciente) {

        return ResponseEntity.ok(
                historialService
                        .obtenerHistorial(
                                idPaciente
                        )
        );
    }
}