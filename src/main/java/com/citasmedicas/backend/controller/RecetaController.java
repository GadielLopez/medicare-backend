package com.citasmedicas.backend.controller;

import com.citasmedicas.backend.dto.DetalleRecetaRequest;
import com.citasmedicas.backend.dto.RecetaRequest;
import com.citasmedicas.backend.dto.RecetaResponse;
import com.citasmedicas.backend.service.RecetaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recetas")
@CrossOrigin(origins = "*")
public class RecetaController {

    private final RecetaService recetaService;

    public RecetaController(
            RecetaService recetaService) {

        this.recetaService =
                recetaService;
    }

    /* =========================================
       CREAR RECETA
    ========================================= */

    @PostMapping
    public ResponseEntity<RecetaResponse>
    registrarReceta(
            @Valid
            @RequestBody
            RecetaRequest request) {

        return ResponseEntity
                .status(
                        HttpStatus.CREATED
                )
                .body(
                        recetaService
                                .registrarReceta(
                                        request
                                )
                );
    }

    /* =========================================
       BUSCAR RECETA
    ========================================= */

    @GetMapping("/{id}")
    public ResponseEntity<RecetaResponse>
    buscarReceta(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                recetaService
                        .buscarPorId(
                                id
                        )
        );
    }

    /* =========================================
       RECETAS DE UNA CONSULTA
    ========================================= */

    @GetMapping("/consulta/{idConsulta}")
    public ResponseEntity<List<RecetaResponse>>
    listarPorConsulta(
            @PathVariable Long idConsulta) {

        return ResponseEntity.ok(
                recetaService
                        .listarPorConsulta(
                                idConsulta
                        )
        );
    }

    /* =========================================
       AGREGAR MEDICAMENTO
    ========================================= */

    @PostMapping("/{idReceta}/medicamentos")
    public ResponseEntity<RecetaResponse>
    agregarMedicamento(
            @PathVariable Long idReceta,
            @Valid
            @RequestBody
            DetalleRecetaRequest request) {

        return ResponseEntity.ok(
                recetaService
                        .agregarMedicamento(
                                idReceta,
                                request
                        )
        );
    }

    /* =========================================
       QUITAR MEDICAMENTO
    ========================================= */

    @DeleteMapping(
            "/{idReceta}/medicamentos/{idDetalle}"
    )
    public ResponseEntity<RecetaResponse>
    quitarMedicamento(
            @PathVariable Long idReceta,
            @PathVariable Long idDetalle) {

        return ResponseEntity.ok(
                recetaService
                        .quitarMedicamento(
                                idReceta,
                                idDetalle
                        )
        );
    }

    /* =========================================
       ELIMINAR RECETA
    ========================================= */

    @DeleteMapping("/{idReceta}")
    public ResponseEntity<Map<String, String>>
    eliminarReceta(
            @PathVariable Long idReceta) {

        recetaService
                .eliminarReceta(
                        idReceta
                );

        return ResponseEntity.ok(
                Map.of(
                        "mensaje",
                        "Receta eliminada definitivamente"
                )
        );
    }
}