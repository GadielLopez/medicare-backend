package com.citasmedicas.backend.dto;

public class DetalleRecetaResponse {

    private Long idDetalle;
    private Long idMedicamento;
    private String medicamento;
    private String unidadMedida;
    private String dosis;
    private String frecuencia;
    private String duracion;
    private Integer cantidad;

    public DetalleRecetaResponse() {
    }

    public DetalleRecetaResponse(
            Long idDetalle,
            Long idMedicamento,
            String medicamento,
            String unidadMedida,
            String dosis,
            String frecuencia,
            String duracion,
            Integer cantidad) {

        this.idDetalle = idDetalle;
        this.idMedicamento = idMedicamento;
        this.medicamento = medicamento;
        this.unidadMedida = unidadMedida;
        this.dosis = dosis;
        this.frecuencia = frecuencia;
        this.duracion = duracion;
        this.cantidad = cantidad;
    }

    public Long getIdDetalle() {
        return idDetalle;
    }

    public Long getIdMedicamento() {
        return idMedicamento;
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