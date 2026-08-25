package com.citasmedicas.backend.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "citas")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cita")
    private Long idCita;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "id_paciente",
            nullable = false
    )
    private Paciente paciente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "id_medico",
            nullable = false
    )
    private Medico medico;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "id_clinica"
    )
    private Clinica clinica;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime hora;

    @Column(length = 255)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoCita estado =
            EstadoCita.PROGRAMADA;

    @Column(
            name = "fecha_creacion",
            nullable = false
    )
    private LocalDateTime fechaCreacion;

    public Cita() {
    }

    @PrePersist
    protected void alCrear() {

        if (fechaCreacion == null) {
            fechaCreacion =
                    LocalDateTime.now();
        }

        if (estado == null) {
            estado =
                    EstadoCita.PROGRAMADA;
        }
    }

    public Long getIdCita() {
        return idCita;
    }

    public void setIdCita(Long idCita) {
        this.idCita = idCita;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(
            Paciente paciente) {

        this.paciente = paciente;
    }

    public Medico getMedico() {
        return medico;
    }

    public void setMedico(
            Medico medico) {

        this.medico = medico;
    }

    public Clinica getClinica() {
        return clinica;
    }

    public void setClinica(
            Clinica clinica) {

        this.clinica = clinica;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(
            LocalDate fecha) {

        this.fecha = fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(
            LocalTime hora) {

        this.hora = hora;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(
            String motivo) {

        this.motivo = motivo;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public void setEstado(
            EstadoCita estado) {

        this.estado = estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(
            LocalDateTime fechaCreacion) {

        this.fechaCreacion =
                fechaCreacion;
    }
}