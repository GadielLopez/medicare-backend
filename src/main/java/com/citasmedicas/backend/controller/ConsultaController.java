package com.citasmedicas.backend.controller;

import com.citasmedicas.backend.dto.ConsultaRequest;
import com.citasmedicas.backend.dto.ConsultaResponse;
import com.citasmedicas.backend.service.ConsultaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/consultas")
@CrossOrigin(origins = "*")
public class ConsultaController {

    private final ConsultaService consultaService;

    public ConsultaController(
            ConsultaService consultaService) {

        this.consultaService =
                consultaService;
    }

    /* =========================================
       REGISTRAR
    ========================================= */

    @PostMapping
    public ResponseEntity<ConsultaResponse>
    registrarConsulta(
            @Valid
            @RequestBody
            ConsultaRequest request) {

        return ResponseEntity
                .status(
                        HttpStatus.CREATED
                )
                .body(
                        consultaService
                                .registrarConsulta(
                                        request
                                )
                );
    }

    /* =========================================
       LISTAR
    ========================================= */

    @GetMapping
    public ResponseEntity<List<ConsultaResponse>>
    listarConsultas() {

        return ResponseEntity.ok(
                consultaService
                        .listarConsultas()
        );
    }

    /* =========================================
       BUSCAR POR ID
    ========================================= */

    @GetMapping("/{id}")
    public ResponseEntity<ConsultaResponse>
    buscarConsulta(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                consultaService
                        .buscarPorId(id)
        );
    }

    /* =========================================
       BUSCAR POR CITA
    ========================================= */

    @GetMapping("/cita/{idCita}")
    public ResponseEntity<ConsultaResponse>
    buscarPorCita(
            @PathVariable Long idCita) {

        return ResponseEntity.ok(
                consultaService
                        .buscarPorCita(
                                idCita
                        )
        );
    }

    /* =========================================
       ELIMINAR DEFINITIVAMENTE
    ========================================= */

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>>
    eliminarConsulta(
            @PathVariable Long id) {

        consultaService
                .eliminarDefinitivamente(
                        id
                );

        return ResponseEntity.ok(
                Map.of(
                        "mensaje",
                        "Consulta eliminada definitivamente"
                )
        );
    }
}