package com.citasmedicas.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class ReporteConsultaResponse {

    private Long idConsulta;
    private String codigoConsulta;

    private Long idCita;
    private String codigoCita;

    private String paciente;

    private String medico;
    private String especialidad;

    private String clinica;
    private String direccionClinica;

    private LocalDate fechaCita;
    private LocalTime horaCita;

    private String diagnostico;
    private String observaciones;

    private LocalDateTime fechaConsulta;

    private List<ReporteConsultaMedicamentoResponse> medicamentos;

    public ReporteConsultaResponse() {
    }

    public ReporteConsultaResponse(
            Long idConsulta,
            String codigoConsulta,
            Long idCita,
            String codigoCita,
            String paciente,
            String medico,
            String especialidad,
            String clinica,
            String direccionClinica,
            LocalDate fechaCita,
            LocalTime horaCita,
            String diagnostico,
            String observaciones,
            LocalDateTime fechaConsulta,
            List<ReporteConsultaMedicamentoResponse> medicamentos) {

        this.idConsulta = idConsulta;
        this.codigoConsulta = codigoConsulta;
        this.idCita = idCita;
        this.codigoCita = codigoCita;
        this.paciente = paciente;
        this.medico = medico;
        this.especialidad = especialidad;
        this.clinica = clinica;
        this.direccionClinica = direccionClinica;
        this.fechaCita = fechaCita;
        this.horaCita = horaCita;
        this.diagnostico = diagnostico;
        this.observaciones = observaciones;
        this.fechaConsulta = fechaConsulta;
        this.medicamentos = medicamentos;
    }

    public Long getIdConsulta() {
        return idConsulta;
    }

    public String getCodigoConsulta() {
        return codigoConsulta;
    }

    public Long getIdCita() {
        return idCita;
    }

    public String getCodigoCita() {
        return codigoCita;
    }

    public String getPaciente() {
        return paciente;
    }

    public String getMedico() {
        return medico;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public String getClinica() {
        return clinica;
    }

    public String getDireccionClinica() {
        return direccionClinica;
    }

    public LocalDate getFechaCita() {
        return fechaCita;
    }

    public LocalTime getHoraCita() {
        return horaCita;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public LocalDateTime getFechaConsulta() {
        return fechaConsulta;
    }

    public List<ReporteConsultaMedicamentoResponse> getMedicamentos() {
        return medicamentos;
    }
}