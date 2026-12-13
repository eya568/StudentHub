package com.example.tp4.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.example.tp4.R;
import com.example.tp4.model.User;
import com.example.tp4.model.Task;
import com.example.tp4.model.Matiere;
import com.example.tp4.data.DatabaseHelper;
import com.example.tp4.data.SessionManager;
import com.example.tp4.util.BottomNavHelper;
import com.example.tp4.util.ToastUtils;
import com.example.tp4.util.ValidationUtils;

public class LanguageActivity extends AppCompatActivity {

    private RadioButton radioFrench, radioEnglish;
    private TextView tvSubFrench, tvSubEnglish;
    private LinearLayout rowFrench, rowEnglish;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language);

        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            userId = new SessionManager(this).getUserId();
        }
        BottomNavHelper.setup(this, userId, R.id.nav_home);

        rowFrench = findViewById(R.id.rowFrench);
        rowEnglish = findViewById(R.id.rowEnglish);
        radioFrench = findViewById(R.id.radioFrench);
        radioEnglish = findViewById(R.id.radioEnglish);
        tvSubFrench = findViewById(R.id.tvSubFrench);
        tvSubEnglish = findViewById(R.id.tvSubEnglish);

        // Active language currently saved and running in the app
        String activeAppLang = getSharedPreferences("Settings", MODE_PRIVATE)
                .getString("My_Lang", "fr");

        if ("en".equalsIgnoreCase(activeAppLang)) {
            radioEnglish.setChecked(true);
            tvSubEnglish.setVisibility(View.VISIBLE);
            tvSubFrench.setVisibility(View.GONE);
        } else {
            radioFrench.setChecked(true);
            tvSubFrench.setVisibility(View.VISIBLE);
            tvSubEnglish.setVisibility(View.GONE);
        }

        rowFrench.setOnClickListener(v -> {
            radioFrench.setChecked(true);
            radioEnglish.setChecked(false);
        });

        rowEnglish.setOnClickListener(v -> {
            radioFrench.setChecked(false);
            radioEnglish.setChecked(true);
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnSaveLang).setOnClickListener(v -> {
            String selectedLang = radioEnglish.isChecked() ? "en" : "fr";

            // Save to SharedPreferences
            getSharedPreferences("Settings", MODE_PRIVATE)
                    .edit()
                    .putString("My_Lang", selectedLang)
                    .apply();

            // Apply the locale using AndroidX
            LocaleListCompat locales = LocaleListCompat.forLanguageTags(selectedLang);
            AppCompatDelegate.setApplicationLocales(locales);

            ToastUtils.showToast(this, R.string.langue_enregistree_avec_succes);

            // Relaunch ProfileActivity with NEW_TASK | CLEAR_TASK to re-inflate all app views in the new language!
            Intent intent = new Intent(LanguageActivity.this, ProfileActivity.class);
            intent.putExtra("USER_ID", userId);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        BottomNavHelper.setup(this, userId, R.id.nav_profile);
    }
}
