package com.example.gestiontienda.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestiontienda.MainActivity;
import com.example.gestiontienda.R;
import com.example.gestiontienda.database.CarritoDao;
import com.example.gestiontienda.database.FavoritosDao;
import com.example.gestiontienda.model.FavoritoItem;
import com.example.gestiontienda.ui.adapters.FavoritoAdapter;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class FavoritosFragment extends Fragment implements FavoritoAdapter.OnFavoritoActionListener {

    private FavoritosDao favoritosDao;
    private CarritoDao carritoDao;
    private FavoritoAdapter adapter;
    private RecyclerView recyclerView;
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favoritos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        favoritosDao = new FavoritosDao(requireContext());
        carritoDao = new CarritoDao(requireContext());

        recyclerView = view.findViewById(R.id.rv_favoritos);
        tvEmpty = view.findViewById(R.id.tv_empty_favoritos);

        adapter = new FavoritoAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        recargarFavoritos();
    }

    private void recargarFavoritos() {
        List<FavoritoItem> lista = favoritosDao.obtenerTodos();
        adapter.setFavoritos(lista);
        boolean vacio = lista.isEmpty();
        tvEmpty.setVisibility(vacio ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(vacio ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onQuitarFavorito(FavoritoItem item) {
        favoritosDao.eliminar(item.getProductoId());
        recargarFavoritos();
        mostrarSnackbar(getString(R.string.favorites_removed));
    }

    @Override
    public void onAnadirAlCarrito(FavoritoItem item) {
        carritoDao.agregarOIncrementar(
                item.getProductoId(),
                item.getNombre(),
                item.getPrecio(),
                1,
                item.getImagenUrl()
        );
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).actualizarBadgeCarrito();
        }
        mostrarSnackbar(getString(R.string.catalog_added_fmt, item.getNombre(), 1));
    }

    private void mostrarSnackbar(String mensaje) {
        View root = getView();
        if (root != null) {
            Snackbar.make(root, mensaje, Snackbar.LENGTH_SHORT).show();
        } else {
            Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show();
        }
    }
}
