package com.citasmedicas.backend.dto;

import com.citasmedicas.backend.entity.Rol;

public class UsuarioResponse {

    private Long idUsuario;
    private String nombre;
    private String apellido;
    private String correo;
    private String telefono;
    private Rol rol;
    private Boolean activo;
    private Boolean primerIngreso;

    public UsuarioResponse() {
    }

    public UsuarioResponse(
            Long idUsuario,
            String nombre,
            String apellido,
            String correo,
            String telefono,
            Rol rol,
            Boolean activo,
            Boolean primerIngreso) {

        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.correo = correo;
        this.telefono = telefono;
        this.rol = rol;
        this.activo = activo;
        this.primerIngreso = primerIngreso;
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

    public Rol getRol() {
        return rol;
    }

    public Boolean getActivo() {
        return activo;
    }

    public Boolean getPrimerIngreso() {
        return primerIngreso;
    }
}
