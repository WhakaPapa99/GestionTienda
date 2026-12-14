package com.example.gestiontienda.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CrearPedidoRequest {
    @SerializedName("cliente_nombre")
    private final String clienteNombre;

    private final String direccion;
    private final String notas;
    private final String idioma;
    private final double total;
    private final List<LineaPedidoRequest> lineas;

    public CrearPedidoRequest(String clienteNombre, String direccion, String notas,
                              String idioma, double total, List<LineaPedidoRequest> lineas) {
        this.clienteNombre = clienteNombre;
        this.direccion = direccion;
        this.notas = notas;
        this.idioma = idioma;
        this.total = total;
        this.lineas = lineas;
    }
}
