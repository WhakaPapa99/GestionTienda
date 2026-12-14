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
import com.example.gestiontienda.model.FavoritoItem;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FavoritoAdapter extends RecyclerView.Adapter<FavoritoAdapter.ViewHolder> {

    public interface OnFavoritoActionListener {
        void onQuitarFavorito(FavoritoItem item);
        void onAnadirAlCarrito(FavoritoItem item);
    }

    private final List<FavoritoItem> favoritos = new ArrayList<>();
    private final OnFavoritoActionListener listener;

    public FavoritoAdapter(OnFavoritoActionListener listener) {
        this.listener = listener;
    }

    public void setFavoritos(List<FavoritoItem> nuevosFavoritos) {
        favoritos.clear();
        if (nuevosFavoritos != null) {
            favoritos.addAll(nuevosFavoritos);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorito, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FavoritoItem item = favoritos.get(position);
        holder.tvNombre.setText(item.getNombre());
        holder.tvCategoria.setText(item.getCategoria());
        holder.tvPrecio.setText(String.format(Locale.getDefault(), "%.2f €", item.getPrecio()));

        Glide.with(holder.ivImg.getContext())
                .load(item.getImagenUrl())
                .placeholder(R.drawable.ic_product_placeholder)
                .error(R.drawable.ic_product_placeholder)
                .into(holder.ivImg);

        holder.btnQuitar.setOnClickListener(v -> listener.onQuitarFavorito(item));
        holder.btnAnadir.setOnClickListener(v -> listener.onAnadirAlCarrito(item));
    }

    @Override
    public int getItemCount() {
        return favoritos.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivImg;
        final ImageButton btnQuitar;
        final TextView tvNombre;
        final TextView tvCategoria;
        final TextView tvPrecio;
        final MaterialButton btnAnadir;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImg = itemView.findViewById(R.id.iv_fav_img);
            btnQuitar = itemView.findViewById(R.id.btn_fav_quitar);
            tvNombre = itemView.findViewById(R.id.tv_fav_nombre);
            tvCategoria = itemView.findViewById(R.id.tv_fav_categoria);
            tvPrecio = itemView.findViewById(R.id.tv_fav_precio);
            btnAnadir = itemView.findViewById(R.id.btn_fav_anadir);
        }
    }
}
