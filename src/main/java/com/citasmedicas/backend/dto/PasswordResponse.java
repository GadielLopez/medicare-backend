package com.citasmedicas.backend.dto;

public class PasswordResponse {

    private String mensaje;

    public PasswordResponse() {
    }

    public PasswordResponse(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getMensaje() {
        return mensaje;
    }
}
