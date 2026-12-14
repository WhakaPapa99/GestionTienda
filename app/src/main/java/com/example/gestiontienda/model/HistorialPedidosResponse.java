package com.example.gestiontienda.model;

import java.util.List;

public class HistorialPedidosResponse {
    private String estado;
    private String idioma;
    private String mensaje;
    private List<Pedido> pedidos;

    public String getEstado() {
        return estado;
    }

    public String getIdioma() {
        return idioma;
    }

    public String getMensaje() {
        return mensaje;
    }

    public List<Pedido> getPedidos() {
        return pedidos;
    }
}
