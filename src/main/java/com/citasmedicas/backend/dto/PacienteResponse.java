package com.citasmedicas.backend.dto;

import java.time.LocalDate;

public class PacienteResponse {

    private Long idPaciente;
    private String codigoPaciente;
    private Long idUsuario;
    private String nombre;
    private String apellido;
    private String correo;
    private String telefono;
    private LocalDate fechaNacimiento;
    private String direccion;
    private String contactoEmergencia;
    private String telefonoEmergencia;
    private Boolean activo;

    public PacienteResponse() {
    }

    public PacienteResponse(
            Long idPaciente,
            String codigoPaciente,
            Long idUsuario,
            String nombre,
            String apellido,
            String correo,
            String telefono,
            LocalDate fechaNacimiento,
            String direccion,
            String contactoEmergencia,
            String telefonoEmergencia,
            Boolean activo) {

        this.idPaciente = idPaciente;
        this.codigoPaciente = codigoPaciente;
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.correo = correo;
        this.telefono = telefono;
        this.fechaNacimiento = fechaNacimiento;
        this.direccion = direccion;
        this.contactoEmergencia = contactoEmergencia;
        this.telefonoEmergencia = telefonoEmergencia;
        this.activo = activo;
    }

    public Long getIdPaciente() {
        return idPaciente;
    }

    public String getCodigoPaciente() {
        return codigoPaciente;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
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

    public String getDireccion() {
        return direccion;
    }

    public String getContactoEmergencia() {
        return contactoEmergencia;
    }

    public String getTelefonoEmergencia() {
        return telefonoEmergencia;
    }

    public Boolean getActivo() {
        return activo;
    }
}