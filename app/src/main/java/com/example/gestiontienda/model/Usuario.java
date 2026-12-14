package com.example.gestiontienda.model;

import com.google.gson.annotations.SerializedName;

public class Usuario {
    private int id;
    private String username;

    @SerializedName("nombre_completo")
    private String nombreCompleto;

    @SerializedName("direccion_defecto")
    private String direccionDefecto;

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getDireccionDefecto() {
        return direccionDefecto;
    }
}
