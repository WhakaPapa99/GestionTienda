package com.example.gestiontienda;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.gestiontienda.database.CarritoDao;
import com.example.gestiontienda.network.LocaleHelper;
import com.example.gestiontienda.network.RetrofitClient;
import com.example.gestiontienda.network.SessionManager;
import com.example.gestiontienda.ui.fragments.CarritoFragment;
import com.example.gestiontienda.ui.fragments.CatalogoFragment;
import com.example.gestiontienda.ui.fragments.FavoritosFragment;
import com.example.gestiontienda.ui.fragments.PedidosFragment;
import com.example.gestiontienda.ui.login.LoginActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_OFFLINE_MODE = "extra_offline_mode";

    private BottomNavigationView bottomNav;
    private CarritoDao carritoDao;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);
        carritoDao = new CarritoDao(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        bottomNav = findViewById(R.id.bottom_nav);

        toolbar.setOnMenuItemClickListener(this::onToolbarMenuClick);

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selected = crearFragmentParaItem(item.getItemId());
            if (selected != null) {
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, selected)
                        .commit();
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            boolean offlineMode = getIntent().getBooleanExtra(EXTRA_OFFLINE_MODE, false);
            int initialTab = offlineMode ? R.id.nav_carrito : R.id.nav_catalogo;
            bottomNav.setSelectedItemId(initialTab);
        }

        actualizarBadgeCarrito();
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualizarBadgeCarrito();
    }

    private Fragment crearFragmentParaItem(int itemId) {
        if (itemId == R.id.nav_catalogo) {
            return new CatalogoFragment();
        } else if (itemId == R.id.nav_carrito) {
            return new CarritoFragment();
        } else if (itemId == R.id.nav_pedidos) {
            return new PedidosFragment();
        } else if (itemId == R.id.nav_favoritos) {
            return new FavoritosFragment();
        }
        return null;
    }

    private boolean onToolbarMenuClick(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_language) {
            String siguiente = "es".equals(sessionManager.getIdioma()) ? "en" : "es";
            LocaleHelper.aplicarIdioma(this, siguiente);
            return true;
        } else if (id == R.id.action_logout) {
            sessionManager.cerrarSesion();
            RetrofitClient.reset();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return true;
        }
        return false;
    }

    public void actualizarBadgeCarrito() {
        if (bottomNav == null || carritoDao == null) {
            return;
        }
        int totalItems = carritoDao.obtenerCantidadTotalItems();
        BadgeDrawable badge = bottomNav.getOrCreateBadge(R.id.nav_carrito);
        if (totalItems > 0) {
            badge.setVisible(true);
            badge.setNumber(totalItems);
        } else {
            badge.setVisible(false);
            badge.clearNumber();
        }
    }
}
