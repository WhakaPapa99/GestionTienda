package com.example.gestiontienda.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestiontienda.R;
import com.example.gestiontienda.model.HistorialPedidosResponse;
import com.example.gestiontienda.model.LineaPedido;
import com.example.gestiontienda.model.Pedido;
import com.example.gestiontienda.network.RetrofitClient;
import com.example.gestiontienda.network.SessionManager;
import com.example.gestiontienda.ui.adapters.PedidoAdapter;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PedidosFragment extends Fragment implements PedidoAdapter.OnPedidoClickListener {

    private SessionManager sessionManager;
    private PedidoAdapter adapter;
    private ProgressBar progressBar;
    private LinearLayout layoutError;
    private TextView tvError;
    private TextView tvEmpty;
    private RecyclerView recyclerView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pedidos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        progressBar = view.findViewById(R.id.progress_pedidos);
        layoutError = view.findViewById(R.id.layout_error_pedidos);
        tvError = view.findViewById(R.id.tv_error_pedidos);
        tvEmpty = view.findViewById(R.id.tv_empty_pedidos);
        recyclerView = view.findViewById(R.id.rv_pedidos);
        MaterialButton btnReintentar = view.findViewById(R.id.btn_reintentar_pedidos);

        adapter = new PedidoAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        btnReintentar.setOnClickListener(v -> cargarHistorial());

        if (!sessionManager.estaLogueado()) {
            mostrarError(getString(R.string.cart_login_required));
            return;
        }

        cargarHistorial();
    }

    private void cargarHistorial() {
        progressBar.setVisibility(View.VISIBLE);
        layoutError.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);

        RetrofitClient.getApiService(requireContext())
                .obtenerHistorialPedidos(sessionManager.getIdioma())
                .enqueue(new Callback<HistorialPedidosResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<HistorialPedidosResponse> call,
                                           @NonNull Response<HistorialPedidosResponse> response) {
                        if (!isAdded()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        HistorialPedidosResponse body = response.body();
                        if (response.isSuccessful() && body != null && "ok".equalsIgnoreCase(body.getEstado())) {
                            boolean vacio = body.getPedidos() == null || body.getPedidos().isEmpty();
                            adapter.setPedidos(body.getPedidos());
                            tvEmpty.setVisibility(vacio ? View.VISIBLE : View.GONE);
                            recyclerView.setVisibility(vacio ? View.GONE : View.VISIBLE);
                        } else {
                            mostrarError(getString(R.string.orders_offline_error));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<HistorialPedidosResponse> call, @NonNull Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        mostrarError(getString(R.string.orders_offline_error));
                    }
                });
    }

    private void mostrarError(String mensaje) {
        tvError.setText(mensaje);
        layoutError.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);
    }

    @Override
    public void onPedidoClick(Pedido pedido) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View sheetView = LayoutInflater.from(requireContext())
                .inflate(R.layout.bottom_sheet_detalle_pedido, null);

        TextView tvTitulo = sheetView.findViewById(R.id.tv_bs_titulo);
        TextView tvDireccion = sheetView.findViewById(R.id.tv_bs_direccion);
        TextView tvNotas = sheetView.findViewById(R.id.tv_bs_notas);
        TextView tvLineas = sheetView.findViewById(R.id.tv_bs_lineas);
        TextView tvTotal = sheetView.findViewById(R.id.tv_bs_total);

        tvTitulo.setText(getString(R.string.orders_detail_title, pedido.getId()));
        tvDireccion.setText(getString(R.string.orders_detail_address_fmt, pedido.getDireccion()));

        if (pedido.getNotas() != null && !pedido.getNotas().trim().isEmpty()) {
            tvNotas.setText(getString(R.string.orders_detail_notes_fmt, pedido.getNotas()));
            tvNotas.setVisibility(View.VISIBLE);
        } else {
            tvNotas.setVisibility(View.GONE);
        }

        StringBuilder sb = new StringBuilder();
        if (pedido.getLineas() != null) {
            for (LineaPedido lp : pedido.getLineas()) {
                double sub = lp.getPrecioUnitario() * lp.getCantidad();
                sb.append("• ")
                        .append(lp.getNombreProducto())
                        .append(" × ")
                        .append(lp.getCantidad())
                        .append("  (")
                        .append(String.format(Locale.getDefault(), "%.2f €", sub))
                        .append(")\n");
            }
        }
        tvLineas.setText(sb.toString().trim());
        tvTotal.setText(String.format(Locale.getDefault(), "%.2f €", pedido.getTotal()));

        dialog.setContentView(sheetView);
        dialog.show();
    }
}
