package com.example.gestiontienda.model;

public class LoginResponse {
    private String estado;
    private String mensaje;
    private String token;
    private Usuario usuario;

    public String getEstado() {
        return estado;
    }

    public String getMensaje() {
        return mensaje;
    }

    public String getToken() {
        return token;
    }

    public Usuario getUsuario() {
        return usuario;
    }
}
