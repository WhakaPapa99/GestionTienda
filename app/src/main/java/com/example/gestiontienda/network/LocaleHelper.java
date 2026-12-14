package com.example.gestiontienda.network;

import android.content.Context;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public final class LocaleHelper {

    private LocaleHelper() {
    }

    public static void aplicarIdioma(Context context, String lang) {
        String normalized = "en".equalsIgnoreCase(lang) ? "en" : "es";
        new SessionManager(context).setIdioma(normalized);
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(normalized));
    }
}
