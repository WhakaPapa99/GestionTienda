package com.example.gestiontienda.model;

public class FavoritoItem {
    private int productoId;
    private String nombre;
    private double precio;
    private String categoria;
    private String imagenUrl;

    public FavoritoItem(int productoId, String nombre, double precio, String categoria, String imagenUrl) {
        this.productoId = productoId;
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
        this.imagenUrl = imagenUrl;
    }

    public int getProductoId() {
        return productoId;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }
}
