package com.example.gestiontienda.model;

public class CategoriaItem {
    private String codigo;
    private String nombre;

    public CategoriaItem(String codigo, String nombre) {
        this.codigo = codigo;
        this.nombre = nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }
}
