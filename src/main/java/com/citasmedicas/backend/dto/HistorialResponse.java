package com.citasmedicas.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class HistorialResponse {

    private Long idPaciente;
    private String codigoPaciente;
    private String nombrePaciente;
    private String correo;
    private String telefono;
    private LocalDate fechaNacimiento;

    private List<HistorialConsultaResponse> consultas;
    private List<HistorialSeguimientoResponse> seguimientos;

    public HistorialResponse() {
    }

    public HistorialResponse(
            Long idPaciente,
            String codigoPaciente,
            String nombrePaciente,
            String correo,
            String telefono,
            LocalDate fechaNacimiento,
            List<HistorialConsultaResponse> consultas,
            List<HistorialSeguimientoResponse> seguimientos) {

        this.idPaciente = idPaciente;
        this.codigoPaciente = codigoPaciente;
        this.nombrePaciente = nombrePaciente;
        this.correo = correo;
        this.telefono = telefono;
        this.fechaNacimiento = fechaNacimiento;
        this.consultas = consultas;
        this.seguimientos = seguimientos;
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

    public String getCorreo() {
        return correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public List<HistorialConsultaResponse> getConsultas() {
        return consultas;
    }

    public List<HistorialSeguimientoResponse> getSeguimientos() {
        return seguimientos;
    }
}
