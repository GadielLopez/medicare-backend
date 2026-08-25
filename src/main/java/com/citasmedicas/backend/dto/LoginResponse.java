package com.citasmedicas.backend.dto;

import com.citasmedicas.backend.entity.Rol;

public class LoginResponse {

    private String mensaje;

    private Long idUsuario;

    private String nombre;
    private String apellido;
    private String correo;

    private Rol rol;

    private Boolean primerIngreso;

    private String token;

    public LoginResponse() {
    }

    public LoginResponse(
            String mensaje,
            Long idUsuario,
            String nombre,
            String apellido,
            String correo,
            Rol rol,
            Boolean primerIngreso,
            String token) {

        this.mensaje = mensaje;
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.correo = correo;
        this.rol = rol;
        this.primerIngreso = primerIngreso;
        this.token = token;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public Boolean getPrimerIngreso() {
        return primerIngreso;
    }

    public void setPrimerIngreso(Boolean primerIngreso) {
        this.primerIngreso = primerIngreso;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}