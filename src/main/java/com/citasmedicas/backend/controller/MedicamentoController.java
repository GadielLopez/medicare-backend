package com.citasmedicas.backend.controller;

import com.citasmedicas.backend.dto.MedicamentoRequest;
import com.citasmedicas.backend.dto.MedicamentoResponse;
import com.citasmedicas.backend.service.MedicamentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/medicamentos")
@CrossOrigin(origins = "*")
public class MedicamentoController {

    private final MedicamentoService medicamentoService;

    public MedicamentoController(
            MedicamentoService medicamentoService) {

        this.medicamentoService =
                medicamentoService;
    }

    /* =========================================
       REGISTRAR
    ========================================= */

    @PostMapping
    public ResponseEntity<MedicamentoResponse>
    registrarMedicamento(
            @Valid
            @RequestBody
            MedicamentoRequest request) {

        return ResponseEntity
                .status(
                        HttpStatus.CREATED
                )
                .body(
                        medicamentoService
                                .registrarMedicamento(
                                        request
                                )
                );
    }

    /* =========================================
       LISTAR TODOS
    ========================================= */

    @GetMapping
    public ResponseEntity<List<MedicamentoResponse>>
    listarMedicamentos() {

        return ResponseEntity.ok(
                medicamentoService
                        .listarMedicamentos()
        );
    }

    /* =========================================
       ACTIVOS
    ========================================= */

    @GetMapping("/activos")
    public ResponseEntity<List<MedicamentoResponse>>
    listarActivos() {

        return ResponseEntity.ok(
                medicamentoService
                        .listarActivos()
        );
    }

    /* =========================================
       BUSCAR POR ID
    ========================================= */

    @GetMapping("/{id}")
    public ResponseEntity<MedicamentoResponse>
    buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                medicamentoService
                        .buscarPorId(id)
        );
    }

    /* =========================================
       ACTIVAR / DESACTIVAR
    ========================================= */

    @PutMapping("/{id}/estado")
    public ResponseEntity<MedicamentoResponse>
    cambiarEstado(
            @PathVariable Long id,
            @RequestParam boolean activo) {

        return ResponseEntity.ok(
                medicamentoService
                        .cambiarEstado(
                                id,
                                activo
                        )
        );
    }

    /* =========================================
       ELIMINAR DEFINITIVAMENTE
    ========================================= */

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>>
    eliminarMedicamento(
            @PathVariable Long id) {

        medicamentoService
                .eliminarDefinitivamente(
                        id
                );

        return ResponseEntity.ok(
                Map.of(
                        "mensaje",
                        "Medicamento eliminado definitivamente"
                )
        );
    }
}