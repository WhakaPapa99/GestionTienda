package com.example.gestiontienda.model;

import com.google.gson.annotations.SerializedName;

public class LineaPedidoRequest {
    @SerializedName("producto_id")
    private final int productoId;

    private final int cantidad;

    @SerializedName("precio_unitario")
    private final double precioUnitario;

    public LineaPedidoRequest(int productoId, int cantidad, double precioUnitario) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }
}
