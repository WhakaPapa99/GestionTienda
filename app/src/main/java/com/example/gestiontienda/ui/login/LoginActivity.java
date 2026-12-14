package com.example.gestiontienda.ui.login;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.gestiontienda.MainActivity;
import com.example.gestiontienda.R;
import com.example.gestiontienda.model.LoginRequest;
import com.example.gestiontienda.model.LoginResponse;
import com.example.gestiontienda.network.LocaleHelper;
import com.example.gestiontienda.network.RetrofitClient;
import com.example.gestiontienda.network.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private static final String PERM_ACCESS_LOCAL_NETWORK = "android.permission.ACCESS_LOCAL_NETWORK";

    private SessionManager sessionManager;
    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private TextInputEditText etServerUrl;
    private TextView tvError;
    private ProgressBar progressBar;
    private MaterialButton btnLogin;

    private final ActivityResultLauncher<String> localNetworkPermLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    intentarLogin();
                } else {
                    mostrarError(getString(R.string.login_error_local_network_perm, sessionManager.getBaseUrl()));
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);

        if (sessionManager.estaLogueado()) {
            abrirMain(false);
            return;
        }

        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        etServerUrl = findViewById(R.id.et_server_url);
        tvError = findViewById(R.id.tv_login_error);
        progressBar = findViewById(R.id.progress_login);
        btnLogin = findViewById(R.id.btn_login);
        MaterialButton btnOffline = findViewById(R.id.btn_offline);
        MaterialButtonToggleGroup toggleLang = findViewById(R.id.toggle_lang);

        etUsername.setText("usu_mvl");
        etServerUrl.setText(sessionManager.getBaseUrl());

        String langActual = sessionManager.getIdioma();
        toggleLang.check("en".equals(langActual) ? R.id.btn_lang_en : R.id.btn_lang_es);
        toggleLang.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            String nuevoLang = (checkedId == R.id.btn_lang_en) ? "en" : "es";
            if (!nuevoLang.equals(sessionManager.getIdioma())) {
                LocaleHelper.aplicarIdioma(this, nuevoLang);
            }
        });

        btnLogin.setOnClickListener(v -> intentarLogin());
        btnOffline.setOnClickListener(v -> abrirMain(true));
    }

    private void intentarLogin() {
        String user = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String pass = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String serverUrl = etServerUrl.getText() != null ? etServerUrl.getText().toString().trim() : "";

        if (user.isEmpty() || pass.isEmpty()) {
            mostrarError(getString(R.string.login_error_empty));
            return;
        }

        sessionManager.setBaseUrl(serverUrl);
        RetrofitClient.reset();

        if (Build.VERSION.SDK_INT >= 37 && ContextCompat.checkSelfPermission(
                this, PERM_ACCESS_LOCAL_NETWORK) != PackageManager.PERMISSION_GRANTED) {
            localNetworkPermLauncher.launch(PERM_ACCESS_LOCAL_NETWORK);
            return;
        }

        setCargando(true);
        tvError.setVisibility(View.GONE);

        RetrofitClient.getApiService(this)
                .login(new LoginRequest(user, pass))
                .enqueue(new Callback<LoginResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<LoginResponse> call, @NonNull Response<LoginResponse> response) {
                        setCargando(false);
                        LoginResponse body = response.body();
                        if (response.isSuccessful() && body != null
                                && "ok".equalsIgnoreCase(body.getEstado())
                                && body.getToken() != null && body.getUsuario() != null) {
                            sessionManager.guardarSesion(body.getToken(), body.getUsuario());
                            abrirMain(false);
                        } else {
                            mostrarError(getString(R.string.login_error_auth));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<LoginResponse> call, @NonNull Throwable t) {
                        setCargando(false);
                        Log.e("LoginActivity", "Error de red al iniciar sesion", t);
                        String detalle = t.getClass().getSimpleName() + ": " + t.getMessage();
                        mostrarError(getString(R.string.login_error_network, sessionManager.getBaseUrl()) + "\n(" + detalle + ")");
                    }
                });
    }

    private void setCargando(boolean cargando) {
        progressBar.setVisibility(cargando ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!cargando);
    }

    private void mostrarError(String mensaje) {
        tvError.setText(mensaje);
        tvError.setVisibility(View.VISIBLE);
    }

    private void abrirMain(boolean offlineMode) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(MainActivity.EXTRA_OFFLINE_MODE, offlineMode);
        startActivity(intent);
        finish();
    }
}
