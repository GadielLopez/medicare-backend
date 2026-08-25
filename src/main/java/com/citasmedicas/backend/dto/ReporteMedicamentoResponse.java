package com.citasmedicas.backend.dto;

import java.time.LocalDateTime;

public class ReporteMedicamentoResponse {

    private Long idDetalle;
    private Long idReceta;
    private Long idConsulta;

    private String codigoConsulta;

    private String medicamento;
    private String unidadMedida;

    private Integer cantidad;

    private String dosis;
    private String frecuencia;
    private String duracion;

    private String paciente;
    private String medico;

    private LocalDateTime fechaReceta;

    public ReporteMedicamentoResponse() {
    }

    public ReporteMedicamentoResponse(
            Long idDetalle,
            Long idReceta,
            Long idConsulta,
            String codigoConsulta,
            String medicamento,
            String unidadMedida,
            Integer cantidad,
            String dosis,
            String frecuencia,
            String duracion,
            String paciente,
            String medico,
            LocalDateTime fechaReceta) {

        this.idDetalle = idDetalle;
        this.idReceta = idReceta;
        this.idConsulta = idConsulta;
        this.codigoConsulta = codigoConsulta;
        this.medicamento = medicamento;
        this.unidadMedida = unidadMedida;
        this.cantidad = cantidad;
        this.dosis = dosis;
        this.frecuencia = frecuencia;
        this.duracion = duracion;
        this.paciente = paciente;
        this.medico = medico;
        this.fechaReceta = fechaReceta;
    }

    public Long getIdDetalle() {
        return idDetalle;
    }

    public Long getIdReceta() {
        return idReceta;
    }

    public Long getIdConsulta() {
        return idConsulta;
    }

    public String getCodigoConsulta() {
        return codigoConsulta;
    }

    public String getMedicamento() {
        return medicamento;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public String getDosis() {
        return dosis;
    }

    public String getFrecuencia() {
        return frecuencia;
    }

    public String getDuracion() {
        return duracion;
    }

    public String getPaciente() {
        return paciente;
    }

    public String getMedico() {
        return medico;
    }

    public LocalDateTime getFechaReceta() {
        return fechaReceta;
    }
}