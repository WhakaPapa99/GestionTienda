package com.example.gestiontienda.model;

import java.util.List;

public class ProductosResponse {
    private String estado;
    private String idioma;
    private String mensaje;
    private List<Producto> productos;
    private List<CategoriaItem> categorias;

    public String getEstado() {
        return estado;
    }

    public String getIdioma() {
        return idioma;
    }

    public String getMensaje() {
        return mensaje;
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public List<CategoriaItem> getCategorias() {
        return categorias;
    }
}
