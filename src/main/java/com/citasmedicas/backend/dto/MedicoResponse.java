package com.citasmedicas.backend.dto;

public class MedicoResponse {

    private Long idMedico;
    private Long idUsuario;
    private String nombre;
    private String apellido;
    private String correo;
    private String telefono;
    private String especialidad;
    private String numeroColegiado;
    private Boolean activo;

    public MedicoResponse() {
    }

    public MedicoResponse(
            Long idMedico,
            Long idUsuario,
            String nombre,
            String apellido,
            String correo,
            String telefono,
            String especialidad,
            String numeroColegiado,
            Boolean activo) {

        this.idMedico = idMedico;
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.correo = correo;
        this.telefono = telefono;
        this.especialidad = especialidad;
        this.numeroColegiado = numeroColegiado;
        this.activo = activo;
    }

    public Long getIdMedico() {
        return idMedico;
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

    public String getEspecialidad() {
        return especialidad;
    }

    public String getNumeroColegiado() {
        return numeroColegiado;
    }

    public Boolean getActivo() {
        return activo;
    }
}