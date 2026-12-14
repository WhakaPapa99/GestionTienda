package com.example.gestiontienda.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestiontienda.MainActivity;
import com.example.gestiontienda.R;
import com.example.gestiontienda.database.CarritoDao;
import com.example.gestiontienda.database.FavoritosDao;
import com.example.gestiontienda.model.CategoriaItem;
import com.example.gestiontienda.model.Producto;
import com.example.gestiontienda.model.ProductosResponse;
import com.example.gestiontienda.network.RetrofitClient;
import com.example.gestiontienda.network.SessionManager;
import com.example.gestiontienda.ui.adapters.ProductoAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CatalogoFragment extends Fragment implements ProductoAdapter.OnProductoActionListener {

    private SessionManager sessionManager;
    private CarritoDao carritoDao;
    private FavoritosDao favoritosDao;

    private ProductoAdapter adapter;
    private ChipGroup chipGroup;
    private ProgressBar progressBar;
    private LinearLayout layoutError;
    private TextView tvError;
    private TextView tvEmpty;
    private RecyclerView recyclerView;

    private final List<Producto> todosLosProductos = new ArrayList<>();
    private String categoriaSeleccionadaCodigo = "";
    private String textoBusqueda = "";
    private boolean chipsConstruidos = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_catalogo, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        carritoDao = new CarritoDao(requireContext());
        favoritosDao = new FavoritosDao(requireContext());

        SearchView searchView = view.findViewById(R.id.search_view_productos);
        chipGroup = view.findViewById(R.id.chip_group_categorias);
        progressBar = view.findViewById(R.id.progress_catalogo);
        layoutError = view.findViewById(R.id.layout_error_catalogo);
        tvError = view.findViewById(R.id.tv_error_catalogo);
        tvEmpty = view.findViewById(R.id.tv_empty_catalogo);
        recyclerView = view.findViewById(R.id.rv_catalogo);
        MaterialButton btnReintentar = view.findViewById(R.id.btn_reintentar_catalogo);

        adapter = new ProductoAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                textoBusqueda = query != null ? query.trim() : "";
                aplicarFiltrosLocales();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                textoBusqueda = newText != null ? newText.trim() : "";
                aplicarFiltrosLocales();
                return true;
            }
        });

        btnReintentar.setOnClickListener(v -> cargarCatalogo());

        if (!sessionManager.estaLogueado()) {
            mostrarError(getString(R.string.cart_login_required));
            return;
        }

        cargarCatalogo();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null && favoritosDao != null) {
            adapter.setFavoritosIds(favoritosDao.obtenerIdsFavoritos());
        }
    }

    private void cargarCatalogo() {
        progressBar.setVisibility(View.VISIBLE);
        layoutError.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);

        String lang = sessionManager.getIdioma();
        RetrofitClient.getApiService(requireContext())
                .obtenerProductos(lang, null, null)
                .enqueue(new Callback<ProductosResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<ProductosResponse> call,
                                           @NonNull Response<ProductosResponse> response) {
                        if (!isAdded()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        ProductosResponse body = response.body();
                        if (response.isSuccessful() && body != null && "ok".equalsIgnoreCase(body.getEstado())) {
                            todosLosProductos.clear();
                            if (body.getProductos() != null) {
                                todosLosProductos.addAll(body.getProductos());
                            }
                            if (!chipsConstruidos) {
                                construirChips(body.getCategorias());
                                chipsConstruidos = true;
                            }
                            aplicarFiltrosLocales();
                        } else {
                            String msg = body != null && body.getMensaje() != null
                                    ? body.getMensaje()
                                    : getString(R.string.catalog_offline_error);
                            mostrarError(msg);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ProductosResponse> call, @NonNull Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        mostrarError(getString(R.string.catalog_offline_error));
                    }
                });
    }

    private void construirChips(@Nullable List<CategoriaItem> categorias) {
        chipGroup.removeAllViews();

        Chip chipTodas = crearChip("", getString(R.string.catalog_all_categories), true);
        chipGroup.addView(chipTodas);

        if (categorias != null) {
            for (CategoriaItem cat : categorias) {
                chipGroup.addView(crearChip(cat.getCodigo(), cat.getNombre(), false));
            }
        }
    }

    private Chip crearChip(String codigo, String titulo, boolean checked) {
        Chip chip = new Chip(requireContext());
        chip.setText(titulo);
        chip.setCheckable(true);
        chip.setChecked(checked);
        chip.setOnClickListener(v -> {
            categoriaSeleccionadaCodigo = codigo;
            aplicarFiltrosLocales();
        });
        return chip;
    }

    private void aplicarFiltrosLocales() {
        List<Producto> filtrados = new ArrayList<>();
        String queryLower = textoBusqueda.toLowerCase(Locale.getDefault());

        for (Producto p : todosLosProductos) {
            boolean coincideCat = categoriaSeleccionadaCodigo.isEmpty()
                    || categoriaSeleccionadaCodigo.equalsIgnoreCase(p.getCategoriaCodigo());
            boolean coincideTexto = queryLower.isEmpty()
                    || (p.getNombre() != null && p.getNombre().toLowerCase(Locale.getDefault()).contains(queryLower))
                    || (p.getDescripcion() != null && p.getDescripcion().toLowerCase(Locale.getDefault()).contains(queryLower));
            if (coincideCat && coincideTexto) {
                filtrados.add(p);
            }
        }

        adapter.setDatos(filtrados, favoritosDao.obtenerIdsFavoritos());
        tvEmpty.setVisibility(filtrados.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(filtrados.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void mostrarError(String msg) {
        tvError.setText(msg);
        layoutError.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);
    }

    @Override
    public void onAnadirCarrito(Producto producto, int cantidad) {
        carritoDao.agregarOIncrementar(
                producto.getId(),
                producto.getNombre(),
                producto.getPrecio(),
                cantidad,
                producto.getImagenUrl()
        );
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).actualizarBadgeCarrito();
        }
        mostrarSnackbar(getString(R.string.catalog_added_fmt, producto.getNombre(), cantidad));
    }

    @Override
    public void onToggleFavorito(Producto producto, boolean nuevoEstado) {
        if (nuevoEstado) {
            favoritosDao.agregar(
                    producto.getId(),
                    producto.getNombre(),
                    producto.getPrecio(),
                    producto.getCategoria(),
                    producto.getImagenUrl()
            );
            mostrarSnackbar(getString(R.string.favorites_added));
        } else {
            favoritosDao.eliminar(producto.getId());
            mostrarSnackbar(getString(R.string.favorites_removed));
        }
    }

    private void mostrarSnackbar(String msg) {
        View root = getView();
        if (root != null) {
            Snackbar.make(root, msg, Snackbar.LENGTH_SHORT).show();
        } else {
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
        }
    }
}
