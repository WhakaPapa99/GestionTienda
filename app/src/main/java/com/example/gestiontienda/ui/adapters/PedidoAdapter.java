package com.example.gestiontienda.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestiontienda.R;
import com.example.gestiontienda.model.Pedido;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PedidoAdapter extends RecyclerView.Adapter<PedidoAdapter.ViewHolder> {

    public interface OnPedidoClickListener {
        void onPedidoClick(Pedido pedido);
    }

    private final List<Pedido> pedidos = new ArrayList<>();
    private final OnPedidoClickListener listener;

    public PedidoAdapter(OnPedidoClickListener listener) {
        this.listener = listener;
    }

    public void setPedidos(List<Pedido> nuevosPedidos) {
        pedidos.clear();
        if (nuevosPedidos != null) {
            pedidos.addAll(nuevosPedidos);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pedido, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pedido p = pedidos.get(position);
        holder.tvId.setText(holder.itemView.getContext().getString(R.string.orders_id_fmt, p.getId()));
        holder.tvTotal.setText(String.format(Locale.getDefault(), "%.2f €", p.getTotal()));
        holder.tvCliente.setText(p.getClienteNombre());
        holder.tvFecha.setText(p.getFechaPedido());
        holder.tvArticulos.setText(holder.itemView.getContext().getString(R.string.orders_items_fmt, p.getNumArticulos()));

        holder.itemView.setOnClickListener(v -> listener.onPedidoClick(p));
    }

    @Override
    public int getItemCount() {
        return pedidos.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvId;
        final TextView tvTotal;
        final TextView tvCliente;
        final TextView tvFecha;
        final TextView tvArticulos;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tv_pedido_id);
            tvTotal = itemView.findViewById(R.id.tv_pedido_total);
            tvCliente = itemView.findViewById(R.id.tv_pedido_cliente);
            tvFecha = itemView.findViewById(R.id.tv_pedido_fecha);
            tvArticulos = itemView.findViewById(R.id.tv_pedido_articulos);
        }
    }
}
