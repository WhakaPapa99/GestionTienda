package com.example.gestiontienda.network;

import com.example.gestiontienda.model.CrearPedidoRequest;
import com.example.gestiontienda.model.CrearPedidoResponse;
import com.example.gestiontienda.model.HistorialPedidosResponse;
import com.example.gestiontienda.model.LoginRequest;
import com.example.gestiontienda.model.LoginResponse;
import com.example.gestiontienda.model.ProductosResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    @POST("login.php")
    Call<LoginResponse> login(@Body LoginRequest request);

    @GET("productos.php")
    Call<ProductosResponse> obtenerProductos(
            @Query("lang") String lang,
            @Query("categoria") String categoria,
            @Query("q") String query
    );

    @POST("crear_pedido.php")
    Call<CrearPedidoResponse> crearPedido(
            @Query("lang") String lang,
            @Body CrearPedidoRequest request
    );

    @GET("historial_pedidos.php")
    Call<HistorialPedidosResponse> obtenerHistorialPedidos(
            @Query("lang") String lang
    );
}
