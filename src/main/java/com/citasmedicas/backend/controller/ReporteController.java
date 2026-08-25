package com.citasmedicas.backend.controller;

import com.citasmedicas.backend.dto.ReporteConsultaResponse;
import com.citasmedicas.backend.dto.ReporteMedicamentoResponse;
import com.citasmedicas.backend.service.ReporteService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@CrossOrigin(origins = "*")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(
            ReporteService reporteService) {

        this.reporteService =
                reporteService;
    }

    /* =========================================
       MEDICAMENTOS RECETADOS
    ========================================= */

    @GetMapping("/medicamentos-recetados")
    public ResponseEntity<List<ReporteMedicamentoResponse>>
    medicamentosRecetados(

            @RequestParam(
                    required = false
            )
            String medicamento,

            @RequestParam(
                    required = false
            )
            String paciente,

            @RequestParam(
                    required = false
            )
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE
            )
            LocalDate desde,

            @RequestParam(
                    required = false
            )
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE
            )
            LocalDate hasta) {

        return ResponseEntity.ok(
                reporteService
                        .obtenerMedicamentosRecetados(
                                medicamento,
                                paciente,
                                desde,
                                hasta
                        )
        );
    }

    /* =========================================
       CONSULTAS MÉDICAS
    ========================================= */

    @GetMapping("/consultas")
    public ResponseEntity<List<ReporteConsultaResponse>>
    consultas(

            @RequestParam(
                    required = false
            )
            Long idConsulta,

            @RequestParam(
                    required = false
            )
            String paciente) {

        return ResponseEntity.ok(
                reporteService
                        .obtenerConsultas(
                                idConsulta,
                                paciente
                        )
        );
    }
}