package com.citasmedicas.backend.controller;

import com.citasmedicas.backend.dto.ClinicaResponse;
import com.citasmedicas.backend.dto.MedicoRequest;
import com.citasmedicas.backend.dto.MedicoResponse;
import com.citasmedicas.backend.service.MedicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/medicos")
@CrossOrigin(origins = "*")
public class MedicoController {

    private final MedicoService medicoService;

    public MedicoController(
            MedicoService medicoService) {

        this.medicoService =
                medicoService;
    }

    @PostMapping
    public ResponseEntity<MedicoResponse>
    registrarMedico(
            @Valid
            @RequestBody
            MedicoRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        medicoService
                                .registrarMedico(
                                        request
                                )
                );
    }

    @GetMapping
    public ResponseEntity<List<MedicoResponse>>
    listarMedicos() {

        return ResponseEntity.ok(
                medicoService.listarMedicos()
        );
    }

    @GetMapping("/activos")
    public ResponseEntity<List<MedicoResponse>>
    listarMedicosActivos() {

        return ResponseEntity.ok(
                medicoService
                        .listarMedicosActivos()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicoResponse>
    buscarMedico(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                medicoService.buscarPorId(id)
        );
    }

    @PostMapping("/{idMedico}/clinicas/{idClinica}")
    public ResponseEntity<Map<String, String>>
    asignarClinica(
            @PathVariable Long idMedico,
            @PathVariable Long idClinica) {

        medicoService.asignarClinica(
                idMedico,
                idClinica
        );

        return ResponseEntity.ok(
                Map.of(
                        "mensaje",
                        "Clínica asignada correctamente"
                )
        );
    }

    @DeleteMapping("/{idMedico}/clinicas/{idClinica}")
    public ResponseEntity<Map<String, String>>
    quitarClinica(
            @PathVariable Long idMedico,
            @PathVariable Long idClinica) {

        medicoService.quitarClinica(
                idMedico,
                idClinica
        );

        return ResponseEntity.ok(
                Map.of(
                        "mensaje",
                        "Clínica retirada correctamente"
                )
        );
    }

    @GetMapping("/{idMedico}/clinicas")
    public ResponseEntity<List<ClinicaResponse>>
    listarClinicasDelMedico(
            @PathVariable Long idMedico) {

        List<ClinicaResponse> respuesta =
                medicoService
                        .listarClinicasDelMedico(
                                idMedico
                        )
                        .stream()
                        .map(
                                clinica ->
                                        new ClinicaResponse(
                                                clinica.getIdClinica(),
                                                clinica.getNombre(),
                                                clinica.getDireccion(),
                                                clinica.getTelefono(),
                                                clinica.getActivo()
                                        )
                        )
                        .toList();

        return ResponseEntity.ok(
                respuesta
        );
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<Map<String, String>>
    cambiarEstado(
            @PathVariable Long id,
            @RequestParam boolean activo) {

        medicoService.cambiarEstado(
                id,
                activo
        );

        return ResponseEntity.ok(
                Map.of(
                        "mensaje",
                        activo
                                ? "Médico activado correctamente"
                                : "Médico desactivado correctamente"
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>>
    eliminarMedico(
            @PathVariable Long id) {

        medicoService
                .eliminarDefinitivamente(
                        id
                );

        return ResponseEntity.ok(
                Map.of(
                        "mensaje",
                        "Médico eliminado definitivamente"
                )
        );
    }
}