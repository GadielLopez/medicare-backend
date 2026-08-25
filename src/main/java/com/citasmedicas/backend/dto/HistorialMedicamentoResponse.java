package com.citasmedicas.backend.dto;

public class HistorialMedicamentoResponse {

    private String nombre;
    private String unidadMedida;
    private String dosis;
    private String frecuencia;
    private String duracion;
    private Integer cantidad;

    public HistorialMedicamentoResponse() {
    }

    public HistorialMedicamentoResponse(
            String nombre,
            String unidadMedida,
            String dosis,
            String frecuencia,
            String duracion,
            Integer cantidad) {

        this.nombre = nombre;
        this.unidadMedida = unidadMedida;
        this.dosis = dosis;
        this.frecuencia = frecuencia;
        this.duracion = duracion;
        this.cantidad = cantidad;
    }

    public String getNombre() {
        return nombre;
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