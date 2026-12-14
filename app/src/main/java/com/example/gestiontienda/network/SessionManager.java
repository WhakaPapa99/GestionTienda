package com.example.gestiontienda.network;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.gestiontienda.model.Usuario;

import java.util.Locale;

public class SessionManager {

    private static final String PREF_NAME = "freshmarket_session";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_ADDRESS = "address";
    private static final String KEY_LANG = "lang";
    private static final String KEY_BASE_URL = "base_url";

    public static final String DEFAULT_BASE_URL = "http://10.0.2.2/freshmarket_web/";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void guardarSesion(String token, Usuario usuario) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putInt(KEY_USER_ID, usuario.getId())
                .putString(KEY_USERNAME, usuario.getUsername())
                .putString(KEY_FULL_NAME, usuario.getNombreCompleto())
                .putString(KEY_ADDRESS, usuario.getDireccionDefecto())
                .apply();
    }

    public void cerrarSesion() {
        prefs.edit()
                .remove(KEY_TOKEN)
                .remove(KEY_USER_ID)
                .remove(KEY_USERNAME)
                .remove(KEY_FULL_NAME)
                .remove(KEY_ADDRESS)
                .apply();
    }

    public boolean estaLogueado() {
        String token = getToken();
        return token != null && !token.isEmpty();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, "");
    }

    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, 0);
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    public String getFullName() {
        return prefs.getString(KEY_FULL_NAME, "");
    }

    public String getAddress() {
        return prefs.getString(KEY_ADDRESS, "");
    }

    public String getIdioma() {
        String saved = prefs.getString(KEY_LANG, null);
        if (saved != null && (saved.equals("es") || saved.equals("en"))) {
            return saved;
        }
        String deviceLang = Locale.getDefault().getLanguage();
        return "en".equalsIgnoreCase(deviceLang) ? "en" : "es";
    }

    public void setIdioma(String lang) {
        String normalized = "en".equalsIgnoreCase(lang) ? "en" : "es";
        prefs.edit().putString(KEY_LANG, normalized).apply();
    }

    public String getBaseUrl() {
        String url = prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL);
        if (url == null || url.trim().isEmpty()) {
            return DEFAULT_BASE_URL;
        }
        return url.endsWith("/") ? url : (url + "/");
    }

    public void setBaseUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            prefs.edit().putString(KEY_BASE_URL, DEFAULT_BASE_URL).apply();
            return;
        }
        String cleaned = baseUrl.trim();
        if (!cleaned.endsWith("/")) {
            cleaned += "/";
        }
        prefs.edit().putString(KEY_BASE_URL, cleaned).apply();
    }
}
