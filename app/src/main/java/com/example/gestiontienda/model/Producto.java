package com.example.gestiontienda.model;

import com.google.gson.annotations.SerializedName;

public class Producto {
    private int id;

    @SerializedName("categoria_codigo")
    private String categoriaCodigo;

    private String categoria;
    private String nombre;
    private String descripcion;
    private double precio;
    private int stock;

    @SerializedName("imagen_url")
    private String imagenUrl;

    public int getId() {
        return id;
    }

    public String getCategoriaCodigo() {
        return categoriaCodigo;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getPrecio() {
        return precio;
    }

    public int getStock() {
        return stock;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }
}
