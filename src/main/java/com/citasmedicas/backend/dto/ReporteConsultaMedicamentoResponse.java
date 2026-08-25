package com.citasmedicas.backend.dto;

public class ReporteConsultaMedicamentoResponse {

    private String medicamento;
    private String unidadMedida;

    private String dosis;
    private String frecuencia;
    private String duracion;

    private Integer cantidad;

    public ReporteConsultaMedicamentoResponse() {
    }

    public ReporteConsultaMedicamentoResponse(
            String medicamento,
            String unidadMedida,
            String dosis,
            String frecuencia,
            String duracion,
            Integer cantidad) {

        this.medicamento = medicamento;
        this.unidadMedida = unidadMedida;
        this.dosis = dosis;
        this.frecuencia = frecuencia;
        this.duracion = duracion;
        this.cantidad = cantidad;
    }

    public String getMedicamento() {
        return medicamento;
    }

    public String getUnidadMedida() {
        return unidadMedida;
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

    public Integer getCantidad() {
        return cantidad;
    }
}