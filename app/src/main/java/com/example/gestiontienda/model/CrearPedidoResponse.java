package com.example.gestiontienda.model;

import com.google.gson.annotations.SerializedName;

public class CrearPedidoResponse {
    private String estado;
    private String mensaje;

    @SerializedName("pedido_id")
    private int pedidoId;

    private double total;

    public String getEstado() {
        return estado;
    }

    public String getMensaje() {
        return mensaje;
    }

    public int getPedidoId() {
        return pedidoId;
    }

    public double getTotal() {
        return total;
    }
}
