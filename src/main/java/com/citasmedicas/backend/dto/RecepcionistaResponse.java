package com.citasmedicas.backend.dto;

public class RecepcionistaResponse {

    private Long idRecepcionista;
    private Long idUsuario;
    private String nombre;
    private String apellido;
    private String correo;
    private String telefono;

    public RecepcionistaResponse() {
    }

    public RecepcionistaResponse(
            Long idRecepcionista,
            Long idUsuario,
            String nombre,
            String apellido,
            String correo,
            String telefono) {

        this.idRecepcionista = idRecepcionista;
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.correo = correo;
        this.telefono = telefono;
    }

    public Long getIdRecepcionista() {
        return idRecepcionista;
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
}
