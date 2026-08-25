package com.citasmedicas.backend.dto;

public class ClinicaResponse {

    private Long idClinica;
    private String nombre;
    private String direccion;
    private String telefono;
    private Boolean activo;

    public ClinicaResponse() {
    }

    public ClinicaResponse(
            Long idClinica,
            String nombre,
            String direccion,
            String telefono,
            Boolean activo) {

        this.idClinica = idClinica;
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
        this.activo = activo;
    }

    public Long getIdClinica() {
        return idClinica;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public Boolean getActivo() {
        return activo;
    }
}