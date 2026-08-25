package com.citasmedicas.backend.dto;

import com.citasmedicas.backend.entity.EstadoSeguimiento;

import java.time.LocalDate;
import java.time.LocalTime;

public class SeguimientoResponse {

    private Long idSeguimiento;
    private String codigoSeguimiento;

    private Long idPaciente;
    private String codigoPaciente;
    private String paciente;

    private Long idMedico;
    private String medico;
    private String especialidad;

    private LocalDate fecha;
    private LocalTime hora;

    private String observaciones;

    private EstadoSeguimiento estado;

    public SeguimientoResponse() {
    }

    public SeguimientoResponse(
            Long idSeguimiento,
            String codigoSeguimiento,
            Long idPaciente,
            String codigoPaciente,
            String paciente,
            Long idMedico,
            String medico,
            String especialidad,
            LocalDate fecha,
            LocalTime hora,
            String observaciones,
            EstadoSeguimiento estado) {

        this.idSeguimiento =
                idSeguimiento;

        this.codigoSeguimiento =
                codigoSeguimiento;

        this.idPaciente =
                idPaciente;

        this.codigoPaciente =
                codigoPaciente;

        this.paciente =
                paciente;

        this.idMedico =
                idMedico;

        this.medico =
                medico;

        this.especialidad =
                especialidad;

        this.fecha =
                fecha;

        this.hora =
                hora;

        this.observaciones =
                observaciones;

        this.estado =
                estado;
    }

    public Long getIdSeguimiento() {
        return idSeguimiento;
    }

    public String getCodigoSeguimiento() {
        return codigoSeguimiento;
    }

    public Long getIdPaciente() {
        return idPaciente;
    }

    public String getCodigoPaciente() {
        return codigoPaciente;
    }

    public String getPaciente() {
        return paciente;
    }

    public Long getIdMedico() {
        return idMedico;
    }

    public String getMedico() {
        return medico;
    }

    public String getEspecialidad() {
        return especialidad;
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