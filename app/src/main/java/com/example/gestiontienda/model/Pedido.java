package com.example.gestiontienda.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Pedido {
    private int id;

    @SerializedName("cliente_nombre")
    private String clienteNombre;

    private String direccion;
    private String notas;

    @SerializedName("idioma_codigo")
    private String idiomaCodigo;

    private double total;

    @SerializedName("fecha_pedido")
    private String fechaPedido;

    @SerializedName("num_articulos")
    private int numArticulos;

    private List<LineaPedido> lineas;

    public int getId() {
        return id;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getNotas() {
        return notas;
    }

    public String getIdiomaCodigo() {
        return idiomaCodigo;
    }

    public double getTotal() {
        return total;
    }

    public String getFechaPedido() {
        return fechaPedido;
    }

    public int getNumArticulos() {
        return numArticulos;
    }

    public List<LineaPedido> getLineas() {
        return lineas;
    }
}
