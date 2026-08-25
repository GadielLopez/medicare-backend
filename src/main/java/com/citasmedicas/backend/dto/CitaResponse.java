package com.citasmedicas.backend.dto;

import com.citasmedicas.backend.entity.EstadoCita;

import java.time.LocalDate;
import java.time.LocalTime;

public class CitaResponse {

    private Long idCita;
    private String codigoCita;

    private Long idPaciente;
    private String codigoPaciente;
    private String nombrePaciente;

    private Long idMedico;
    private String nombreMedico;
    private String especialidad;

    private Long idClinica;
    private String nombreClinica;
    private String direccionClinica;
    private String telefonoClinica;

    private LocalDate fecha;
    private LocalTime hora;

    private String motivo;
    private EstadoCita estado;

    public CitaResponse() {
    }

    public CitaResponse(
            Long idCita,
            String codigoCita,
            Long idPaciente,
            String codigoPaciente,
            String nombrePaciente,
            Long idMedico,
            String nombreMedico,
            String especialidad,
            Long idClinica,
            String nombreClinica,
            String direccionClinica,
            String telefonoClinica,
            LocalDate fecha,
            LocalTime hora,
            String motivo,
            EstadoCita estado) {

        this.idCita = idCita;
        this.codigoCita = codigoCita;
        this.idPaciente = idPaciente;
        this.codigoPaciente = codigoPaciente;
        this.nombrePaciente = nombrePaciente;
        this.idMedico = idMedico;
        this.nombreMedico = nombreMedico;
        this.especialidad = especialidad;
        this.idClinica = idClinica;
        this.nombreClinica = nombreClinica;
        this.direccionClinica = direccionClinica;
        this.telefonoClinica = telefonoClinica;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
        this.estado = estado;
    }

    public Long getIdCita() {
        return idCita;
    }

    public String getCodigoCita() {
        return codigoCita;
    }

    public Long getIdPaciente() {
        return idPaciente;
    }

    public String getCodigoPaciente() {
        return codigoPaciente;
    }

    public String getNombrePaciente() {
        return nombrePaciente;
    }

    public Long getIdMedico() {
        return idMedico;
    }

    public String getNombreMedico() {
        return nombreMedico;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public Long getIdClinica() {
        return idClinica;
    }

    public String getNombreClinica() {
        return nombreClinica;
    }

    public String getDireccionClinica() {
        return direccionClinica;
    }

    public String getTelefonoClinica() {
        return telefonoClinica;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public String getMotivo() {
        return motivo;
    }

    public EstadoCita getEstado() {
        return estado;
    }
}

