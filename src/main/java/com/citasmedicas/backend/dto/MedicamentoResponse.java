package com.citasmedicas.backend.dto;

public class MedicamentoResponse {

    private Long idMedicamento;
    private String nombre;
    private String descripcion;
    private String unidadMedida;
    private Integer existencia;
    private Boolean activo;

    public MedicamentoResponse() {
    }

    public MedicamentoResponse(
            Long idMedicamento,
            String nombre,
            String descripcion,
            String unidadMedida,
            Integer existencia,
            Boolean activo) {

        this.idMedicamento = idMedicamento;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.unidadMedida = unidadMedida;
        this.existencia = existencia;
        this.activo = activo;
    }

    public Long getIdMedicamento() {
        return idMedicamento;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public Integer getExistencia() {
        return existencia;
    }

    public Boolean getActivo() {
        return activo;
    }
}
