package com.citasmedicas.backend.dto;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class HistorialConsultaResponse {

    private Long idConsulta;
    private Long idCita;
    private String codigoCita;

    private LocalDate fechaCita;
    private LocalTime horaCita;

    private String medico;
    private String especialidad;

    private String clinica;
    private String direccionClinica;

    private String diagnostico;
    private String observaciones;

    private LocalDateTime fechaConsulta;

    private List<HistorialMedicamentoResponse> medicamentos;

    public HistorialConsultaResponse() {
    }

    public HistorialConsultaResponse(
            Long idConsulta,
            Long idCita,
            String codigoCita,
            LocalDate fechaCita,
            LocalTime horaCita,
            String medico,
            String especialidad,
            String clinica,
            String direccionClinica,
            String diagnostico,
            String observaciones,
            LocalDateTime fechaConsulta,
            List<HistorialMedicamentoResponse> medicamentos) {

        this.idConsulta = idConsulta;
        this.idCita = idCita;
        this.codigoCita = codigoCita;
        this.fechaCita = fechaCita;
        this.horaCita = horaCita;
        this.medico = medico;
        this.especialidad = especialidad;
        this.clinica = clinica;
        this.direccionClinica = direccionClinica;
        this.diagnostico = diagnostico;
        this.observaciones = observaciones;
        this.fechaConsulta = fechaConsulta;
        this.medicamentos = medicamentos;
    }

    public Long getIdConsulta() {
        return idConsulta;
    }

    public Long getIdCita() {
        return idCita;
    }

    public String getCodigoCita() {
        return codigoCita;
    }

    public LocalDate getFechaCita() {
        return fechaCita;
    }

    public LocalTime getHoraCita() {
        return horaCita;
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

    public String getDiagnostico() {
        return diagnostico;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public LocalDateTime getFechaConsulta() {
        return fechaConsulta;
    }

    public List<HistorialMedicamentoResponse> getMedicamentos() {
        return medicamentos;
    }
}