package com.citasmedicas.backend.dto;

import java.time.LocalDateTime;

public class ConsultaResponse {

    private Long idConsulta;
    private Long idCita;
    private String codigoCita;
    private String paciente;
    private String medico;
    private String diagnostico;
    private String observaciones;
    private LocalDateTime fechaConsulta;

    public ConsultaResponse() {
    }

    public ConsultaResponse(
            Long idConsulta,
            Long idCita,
            String codigoCita,
            String paciente,
            String medico,
            String diagnostico,
            String observaciones,
            LocalDateTime fechaConsulta) {

        this.idConsulta = idConsulta;
        this.idCita = idCita;
        this.codigoCita = codigoCita;
        this.paciente = paciente;
        this.medico = medico;
        this.diagnostico = diagnostico;
        this.observaciones = observaciones;
        this.fechaConsulta = fechaConsulta;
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

    public String getPaciente() {
        return paciente;
    }

    public String getMedico() {
        return medico;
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
}
