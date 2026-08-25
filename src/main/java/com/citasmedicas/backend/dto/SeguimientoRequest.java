package com.citasmedicas.backend.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public class SeguimientoRequest {

    @NotNull(
            message = "La consulta es obligatoria"
    )
    private Long idConsulta;

    @NotNull(
            message = "La fecha es obligatoria"
    )
    @FutureOrPresent(
            message = "La fecha del seguimiento no puede estar en el pasado"
    )
    private LocalDate fecha;

    private LocalTime hora;

    private String observaciones;

    public SeguimientoRequest() {
    }

    public Long getIdConsulta() {
        return idConsulta;
    }

    public void setIdConsulta(
            Long idConsulta) {

        this.idConsulta =
                idConsulta;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(
            LocalDate fecha) {

        this.fecha =
                fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(
            LocalTime hora) {

        this.hora =
                hora;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(
            String observaciones) {

        this.observaciones =
                observaciones;
    }
}