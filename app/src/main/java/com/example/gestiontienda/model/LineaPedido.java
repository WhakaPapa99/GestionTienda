package com.example.gestiontienda.model;

import com.google.gson.annotations.SerializedName;

public class LineaPedido {
    @SerializedName("producto_id")
    private int productoId;

    @SerializedName("nombre_producto")
    private String nombreProducto;

    private int cantidad;

    @SerializedName("precio_unitario")
    private double precioUnitario;

    public int getProductoId() {
        return productoId;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }
}
