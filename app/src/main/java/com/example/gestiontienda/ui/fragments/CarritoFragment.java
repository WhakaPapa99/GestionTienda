package com.example.gestiontienda.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestiontienda.MainActivity;
import com.example.gestiontienda.R;
import com.example.gestiontienda.database.CarritoDao;
import com.example.gestiontienda.model.CrearPedidoRequest;
import com.example.gestiontienda.model.CrearPedidoResponse;
import com.example.gestiontienda.model.ItemCarrito;
import com.example.gestiontienda.model.LineaPedidoRequest;
import com.example.gestiontienda.network.RetrofitClient;
import com.example.gestiontienda.network.SessionManager;
import com.example.gestiontienda.ui.adapters.CarritoAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CarritoFragment extends Fragment implements CarritoAdapter.OnCarritoActionListener {

    private CarritoDao carritoDao;
    private SessionManager sessionManager;
    private CarritoAdapter adapter;

    private RecyclerView recyclerView;
    private TextView tvEmpty;
    private TextView tvBaseImponible;
    private TextView tvIva;
    private TextView tvTotal;
    private ProgressBar progressBar;
    private MaterialButton btnConfirmar;

    private List<ItemCarrito> itemsActuales = new ArrayList<>();
    private double totalActual = 0.0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_carrito, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        carritoDao = new CarritoDao(requireContext());
        sessionManager = new SessionManager(requireContext());

        recyclerView = view.findViewById(R.id.rv_carrito);
        tvEmpty = view.findViewById(R.id.tv_empty_carrito);
        tvBaseImponible = view.findViewById(R.id.tv_base_imponible);
        tvIva = view.findViewById(R.id.tv_iva);
        tvTotal = view.findViewById(R.id.tv_total_carrito);
        progressBar = view.findViewById(R.id.progress_carrito);
        btnConfirmar = view.findViewById(R.id.btn_confirmar_pedido);

        adapter = new CarritoAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        btnConfirmar.setOnClickListener(v -> intentarConfirmarPedido());

        recargarCarrito();
    }

    private void recargarCarrito() {
        itemsActuales = carritoDao.obtenerTodos();
        adapter.setItems(itemsActuales);

        boolean vacio = itemsActuales.isEmpty();
        tvEmpty.setVisibility(vacio ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(vacio ? View.GONE : View.VISIBLE);

        double total = 0.0;
        for (ItemCarrito item : itemsActuales) {
            total += item.getSubtotal();
        }
        totalActual = Math.round(total * 100.0) / 100.0;

        // Precios con IVA (10%) incluido: Base = Total / 1.10, IVA = Total - Base
        double base = totalActual / 1.10;
        double iva = totalActual - base;

        tvBaseImponible.setText(String.format(Locale.getDefault(), "%.2f €", base));
        tvIva.setText(String.format(Locale.getDefault(), "%.2f €", iva));
        tvTotal.setText(String.format(Locale.getDefault(), "%.2f €", totalActual));

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).actualizarBadgeCarrito();
        }
    }

    @Override
    public void onCambiarCantidad(ItemCarrito item, int nuevaCantidad) {
        carritoDao.actualizarCantidad(item.getProductoId(), nuevaCantidad);
        recargarCarrito();
    }

    @Override
    public void onEliminarItem(ItemCarrito item) {
        carritoDao.eliminarPorProductoId(item.getProductoId());
        recargarCarrito();
    }

    private void intentarConfirmarPedido() {
        if (itemsActuales.isEmpty()) {
            Toast.makeText(requireContext(), R.string.cart_empty_error, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!sessionManager.estaLogueado()) {
            Toast.makeText(requireContext(), R.string.cart_login_required, Toast.LENGTH_LONG).show();
            return;
        }

        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_confirmar_pedido, null);

        TextInputEditText etCliente = dialogView.findViewById(R.id.et_dialog_cliente);
        TextInputEditText etDireccion = dialogView.findViewById(R.id.et_dialog_direccion);
        TextInputEditText etNotas = dialogView.findViewById(R.id.et_dialog_notas);

        etCliente.setText(sessionManager.getFullName());
        etDireccion.setText(sessionManager.getAddress());

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.order_dialog_title)
                .setView(dialogView)
                .setNegativeButton(R.string.order_cancel_btn, null)
                .setPositiveButton(R.string.order_send_btn, (dialog, which) -> {
                    String cliente = etCliente.getText() != null ? etCliente.getText().toString().trim() : "";
                    String direccion = etDireccion.getText() != null ? etDireccion.getText().toString().trim() : "";
                    String notas = etNotas.getText() != null ? etNotas.getText().toString().trim() : "";

                    if (cliente.isEmpty() || direccion.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.order_fields_required, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    enviarPedidoAlServidor(cliente, direccion, notas);
                })
                .show();
    }

    private void enviarPedidoAlServidor(String cliente, String direccion, String notas) {
        List<LineaPedidoRequest> lineas = new ArrayList<>();
        for (ItemCarrito item : itemsActuales) {
            lineas.add(new LineaPedidoRequest(
                    item.getProductoId(),
                    item.getCantidad(),
                    item.getPrecio()
            ));
        }

        String lang = sessionManager.getIdioma();
        CrearPedidoRequest request = new CrearPedidoRequest(
                cliente, direccion, notas, lang, totalActual, lineas
        );

        progressBar.setVisibility(View.VISIBLE);
        btnConfirmar.setEnabled(false);

        RetrofitClient.getApiService(requireContext())
                .crearPedido(lang, request)
                .enqueue(new Callback<CrearPedidoResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<CrearPedidoResponse> call,
                                           @NonNull Response<CrearPedidoResponse> response) {
                        if (!isAdded()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        btnConfirmar.setEnabled(true);

                        CrearPedidoResponse body = response.body();
                        if (response.isSuccessful() && body != null && "ok".equalsIgnoreCase(body.getEstado())) {
                            carritoDao.vaciarCarrito();
                            recargarCarrito();

                            String totalStr = String.format(Locale.getDefault(), "%.2f €", body.getTotal());
                            new AlertDialog.Builder(requireContext())
                                    .setTitle(R.string.order_success_title)
                                    .setMessage(getString(R.string.order_success_msg, body.getPedidoId(), totalStr))
                                    .setPositiveButton(R.string.ok, null)
                                    .show();
                        } else {
                            String err = body != null && body.getMensaje() != null
                                    ? body.getMensaje()
                                    : "HTTP " + response.code();
                            Toast.makeText(requireContext(),
                                    getString(R.string.order_error_msg, err), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<CrearPedidoResponse> call, @NonNull Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        btnConfirmar.setEnabled(true);
                        Toast.makeText(requireContext(),
                                getString(R.string.order_error_msg, t.getMessage()), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
