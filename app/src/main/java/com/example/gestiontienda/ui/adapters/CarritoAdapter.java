package com.example.gestiontienda.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gestiontienda.R;
import com.example.gestiontienda.model.ItemCarrito;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.ViewHolder> {

    public interface OnCarritoActionListener {
        void onCambiarCantidad(ItemCarrito item, int nuevaCantidad);
        void onEliminarItem(ItemCarrito item);
    }

    private final List<ItemCarrito> items = new ArrayList<>();
    private final OnCarritoActionListener listener;

    public CarritoAdapter(OnCarritoActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<ItemCarrito> nuevosItems) {
        items.clear();
        if (nuevosItems != null) {
            items.addAll(nuevosItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_carrito, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ItemCarrito item = items.get(position);
        String precioStr = String.format(Locale.getDefault(), "%.2f €", item.getPrecio());
        String subtotalStr = String.format(Locale.getDefault(), "%.2f €", item.getSubtotal());

        holder.tvNombre.setText(item.getNombre());
        holder.tvPrecioUnit.setText(holder.itemView.getContext().getString(R.string.cart_unit_price_fmt, precioStr));
        holder.tvCantidad.setText(String.valueOf(item.getCantidad()));
        holder.tvSubtotal.setText(holder.itemView.getContext().getString(R.string.cart_subtotal_fmt, subtotalStr));

        Glide.with(holder.ivImg.getContext())
                .load(item.getImagenUrl())
                .placeholder(R.drawable.ic_product_placeholder)
                .error(R.drawable.ic_product_placeholder)
                .into(holder.ivImg);

        holder.btnMenos.setOnClickListener(v ->
                listener.onCambiarCantidad(item, item.getCantidad() - 1));

        holder.btnMas.setOnClickListener(v ->
                listener.onCambiarCantidad(item, item.getCantidad() + 1));

        holder.btnEliminar.setOnClickListener(v ->
                listener.onEliminarItem(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivImg;
        final ImageButton btnEliminar;
        final TextView tvNombre;
        final TextView tvPrecioUnit;
        final TextView tvCantidad;
        final TextView tvSubtotal;
        final MaterialButton btnMenos;
        final MaterialButton btnMas;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImg = itemView.findViewById(R.id.iv_carrito_img);
            btnEliminar = itemView.findViewById(R.id.btn_carrito_eliminar);
            tvNombre = itemView.findViewById(R.id.tv_carrito_nombre);
            tvPrecioUnit = itemView.findViewById(R.id.tv_carrito_precio_unit);
            tvCantidad = itemView.findViewById(R.id.tv_carrito_cantidad);
            tvSubtotal = itemView.findViewById(R.id.tv_carrito_subtotal);
            btnMenos = itemView.findViewById(R.id.btn_carrito_menos);
            btnMas = itemView.findViewById(R.id.btn_carrito_mas);
        }
    }
}
