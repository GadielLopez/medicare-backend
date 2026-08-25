package com.citasmedicas.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

public class RecetaResponse {

    private Long idReceta;
    private Long idConsulta;
    private String paciente;
    private String indicacionesGenerales;
    private LocalDateTime fechaReceta;
    private List<DetalleRecetaResponse> medicamentos;

    public RecetaResponse() {
    }

    public RecetaResponse(
            Long idReceta,
            Long idConsulta,
            String paciente,
            String indicacionesGenerales,
            LocalDateTime fechaReceta,
            List<DetalleRecetaResponse> medicamentos) {

        this.idReceta = idReceta;
        this.idConsulta = idConsulta;
        this.paciente = paciente;
        this.indicacionesGenerales = indicacionesGenerales;
        this.fechaReceta = fechaReceta;
        this.medicamentos = medicamentos;
    }

    public Long getIdReceta() {
        return idReceta;
    }

    public Long getIdConsulta() {
        return idConsulta;
    }

    public String getPaciente() {
        return paciente;
    }

    public String getIndicacionesGenerales() {
        return indicacionesGenerales;
    }

    public LocalDateTime getFechaReceta() {
        return fechaReceta;
    }

    public List<DetalleRecetaResponse> getMedicamentos() {
        return medicamentos;
    }
}
