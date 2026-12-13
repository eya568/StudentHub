package com.example.tp4;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.example.tp4.data.DatabaseSeeder;

public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Apply the saved locale before any activity is created
        // (AppCompatDelegate persists the last applied locale automatically)
        String savedLang = getSharedPreferences("Settings", MODE_PRIVATE)
                .getString("My_Lang", "fr");

        if (!savedLang.isEmpty()) {
            LocaleListCompat locales = LocaleListCompat.forLanguageTags(savedLang);
            AppCompatDelegate.setApplicationLocales(locales);
        }

        // Seed demo data if database is empty
        DatabaseSeeder.seedIfEmpty(this);
    }
}
