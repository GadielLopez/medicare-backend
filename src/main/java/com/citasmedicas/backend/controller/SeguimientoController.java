package com.citasmedicas.backend.controller;

import com.citasmedicas.backend.dto.SeguimientoRequest;
import com.citasmedicas.backend.dto.SeguimientoResponse;
import com.citasmedicas.backend.entity.EstadoSeguimiento;
import com.citasmedicas.backend.service.SeguimientoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seguimientos")
@CrossOrigin(origins = "*")
public class SeguimientoController {

    private final SeguimientoService seguimientoService;

    public SeguimientoController(
            SeguimientoService seguimientoService) {

        this.seguimientoService =
                seguimientoService;
    }

    /* =========================================
       REGISTRAR
    ========================================= */

    @PostMapping
    public ResponseEntity<SeguimientoResponse>
    registrarSeguimiento(
            @Valid
            @RequestBody
            SeguimientoRequest request) {

        return ResponseEntity
                .status(
                        HttpStatus.CREATED
                )
                .body(
                        seguimientoService
                                .registrarSeguimiento(
                                        request
                                )
                );
    }

    /* =========================================
       LISTAR
    ========================================= */

    @GetMapping
    public ResponseEntity<List<SeguimientoResponse>>
    listarSeguimientos() {

        return ResponseEntity.ok(
                seguimientoService
                        .listarSeguimientos()
        );
    }

    /* =========================================
       BUSCAR
    ========================================= */

    @GetMapping("/{id}")
    public ResponseEntity<SeguimientoResponse>
    buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                seguimientoService
                        .buscarPorId(
                                id
                        )
        );
    }

    /* =========================================
       POR PACIENTE
    ========================================= */

    @GetMapping("/paciente/{idPaciente}")
    public ResponseEntity<List<SeguimientoResponse>>
    listarPorPaciente(
            @PathVariable Long idPaciente) {

        return ResponseEntity.ok(
                seguimientoService
                        .listarPorPaciente(
                                idPaciente
                        )
        );
    }

    /* =========================================
       CAMBIAR ESTADO
    ========================================= */

    @PutMapping("/{id}/estado")
    public ResponseEntity<SeguimientoResponse>
    cambiarEstado(
            @PathVariable Long id,
            @RequestParam
            EstadoSeguimiento estado) {

        return ResponseEntity.ok(
                seguimientoService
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
    eliminarSeguimiento(
            @PathVariable Long id) {

        seguimientoService
                .eliminarDefinitivamente(
                        id
                );

        return ResponseEntity.ok(
                Map.of(
                        "mensaje",
                        "Seguimiento eliminado definitivamente"
                )
        );
    }
}