package com.citasmedicas.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class RecetaRequest {

    @NotNull(
            message = "La consulta es obligatoria"
    )
    private Long idConsulta;

    private String indicacionesGenerales;

    @Valid
    @NotEmpty(
            message = "La receta debe contener al menos un medicamento"
    )
    private List<DetalleRecetaRequest> medicamentos;

    public RecetaRequest() {
    }

    public Long getIdConsulta() {
        return idConsulta;
    }

    public void setIdConsulta(
            Long idConsulta) {

        this.idConsulta =
                idConsulta;
    }

    public String getIndicacionesGenerales() {
        return indicacionesGenerales;
    }

    public void setIndicacionesGenerales(
            String indicacionesGenerales) {

        this.indicacionesGenerales =
                indicacionesGenerales;
    }

    public List<DetalleRecetaRequest>
    getMedicamentos() {

        return medicamentos;
    }

    public void setMedicamentos(
            List<DetalleRecetaRequest> medicamentos) {

        this.medicamentos =
                medicamentos;
    }
}