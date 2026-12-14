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
import com.example.gestiontienda.model.Producto;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ViewHolder> {

    public interface OnProductoActionListener {
        void onAnadirCarrito(Producto producto, int cantidad);
        void onToggleFavorito(Producto producto, boolean nuevoEstado);
    }

    private final List<Producto> productos = new ArrayList<>();
    private final Map<Integer, Integer> cantidades = new HashMap<>();
    private Set<Integer> favoritosIds = new HashSet<>();
    private final OnProductoActionListener listener;

    public ProductoAdapter(OnProductoActionListener listener) {
        this.listener = listener;
    }

    public void setDatos(List<Producto> nuevosProductos, Set<Integer> favoritosIds) {
        productos.clear();
        if (nuevosProductos != null) {
            productos.addAll(nuevosProductos);
        }
        this.favoritosIds = favoritosIds != null ? new HashSet<>(favoritosIds) : new HashSet<>();
        notifyDataSetChanged();
    }

    public void setFavoritosIds(Set<Integer> favoritosIds) {
        this.favoritosIds = favoritosIds != null ? new HashSet<>(favoritosIds) : new HashSet<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Producto p = productos.get(position);
        int cantidad = cantidades.getOrDefault(p.getId(), 1);
        if (cantidad < 1) {
            cantidad = 1;
        }
        if (p.getStock() > 0 && cantidad > p.getStock()) {
            cantidad = p.getStock();
        }
        cantidades.put(p.getId(), cantidad);

        holder.tvNombre.setText(p.getNombre());
        holder.tvCategoria.setText(p.getCategoria());
        holder.tvPrecio.setText(String.format(Locale.getDefault(), "%.2f €", p.getPrecio()));
        holder.tvStock.setText(holder.itemView.getContext().getString(R.string.catalog_stock_fmt, p.getStock()));
        holder.tvCantidad.setText(String.valueOf(cantidad));

        boolean esFav = favoritosIds.contains(p.getId());
        holder.btnFavorito.setImageResource(
                esFav ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border
        );

        Glide.with(holder.ivProducto.getContext())
                .load(p.getImagenUrl())
                .placeholder(R.drawable.ic_product_placeholder)
                .error(R.drawable.ic_product_placeholder)
                .into(holder.ivProducto);

        holder.btnMenos.setOnClickListener(v -> {
            int actual = cantidades.getOrDefault(p.getId(), 1);
            if (actual > 1) {
                cantidades.put(p.getId(), actual - 1);
                holder.tvCantidad.setText(String.valueOf(actual - 1));
            }
        });

        holder.btnMas.setOnClickListener(v -> {
            int actual = cantidades.getOrDefault(p.getId(), 1);
            if (actual < p.getStock()) {
                cantidades.put(p.getId(), actual + 1);
                holder.tvCantidad.setText(String.valueOf(actual + 1));
            }
        });

        holder.btnAnadir.setOnClickListener(v -> {
            int cant = cantidades.getOrDefault(p.getId(), 1);
            listener.onAnadirCarrito(p, cant);
        });

        holder.btnFavorito.setOnClickListener(v -> {
            boolean nuevoEstado = !favoritosIds.contains(p.getId());
            if (nuevoEstado) {
                favoritosIds.add(p.getId());
            } else {
                favoritosIds.remove(p.getId());
            }
            holder.btnFavorito.setImageResource(
                    nuevoEstado ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border
            );
            listener.onToggleFavorito(p, nuevoEstado);
        });
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivProducto;
        final ImageButton btnFavorito;
        final TextView tvNombre;
        final TextView tvCategoria;
        final TextView tvPrecio;
        final TextView tvStock;
        final TextView tvCantidad;
        final MaterialButton btnMenos;
        final MaterialButton btnMas;
        final MaterialButton btnAnadir;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProducto = itemView.findViewById(R.id.iv_producto);
            btnFavorito = itemView.findViewById(R.id.btn_favorito);
            tvNombre = itemView.findViewById(R.id.tv_producto_nombre);
            tvCategoria = itemView.findViewById(R.id.tv_producto_categoria);
            tvPrecio = itemView.findViewById(R.id.tv_producto_precio);
            tvStock = itemView.findViewById(R.id.tv_producto_stock);
            tvCantidad = itemView.findViewById(R.id.tv_cantidad);
            btnMenos = itemView.findViewById(R.id.btn_menos);
            btnMas = itemView.findViewById(R.id.btn_mas);
            btnAnadir = itemView.findViewById(R.id.btn_anadir);
        }
    }
}
