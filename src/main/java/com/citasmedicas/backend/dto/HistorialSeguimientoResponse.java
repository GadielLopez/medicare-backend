package com.citasmedicas.backend.dto;

import com.citasmedicas.backend.entity.EstadoSeguimiento;

import java.time.LocalDate;
import java.time.LocalTime;

public class HistorialSeguimientoResponse {

    private Long idSeguimiento;
    private String medico;
    private LocalDate fecha;
    private LocalTime hora;
    private String observaciones;
    private EstadoSeguimiento estado;

    public HistorialSeguimientoResponse() {
    }

    public HistorialSeguimientoResponse(
            Long idSeguimiento,
            String medico,
            LocalDate fecha,
            LocalTime hora,
            String observaciones,
            EstadoSeguimiento estado) {

        this.idSeguimiento = idSeguimiento;
        this.medico = medico;
        this.fecha = fecha;
        this.hora = hora;
        this.observaciones = observaciones;
        this.estado = estado;
    }

    public Long getIdSeguimiento() {
        return idSeguimiento;
    }

    public String getMedico() {
        return medico;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public EstadoSeguimiento getEstado() {
        return estado;
    }
}

