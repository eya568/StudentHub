package com.example.tp4.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.tp4.R;
import com.example.tp4.auth.ChangePasswordActivity;
import com.example.tp4.auth.LoginActivity;
import com.example.tp4.data.DatabaseHelper;
import com.example.tp4.data.SessionManager;
import com.example.tp4.model.Task;
import com.example.tp4.model.User;
import com.example.tp4.util.BottomNavHelper;
import com.example.tp4.util.ToastUtils;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private int userId;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private TextView tvUserName, tvUserEmail, tvSelectedLang;
    private LinearLayout rowLanguage, rowChangePassword, rowExportTasks;
    private MaterialButton btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            userId = sessionManager.getUserId();
        }

        tvUserName = findViewById(R.id.tvUserName);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvSelectedLang = findViewById(R.id.tvSelectedLang);
        rowLanguage = findViewById(R.id.rowLanguage);
        rowChangePassword = findViewById(R.id.rowChangePassword);
        rowExportTasks = findViewById(R.id.rowExportTasks);
        btnLogout = findViewById(R.id.btnLogout);

        loadUserData();
        updateLanguageLabel();

        rowLanguage.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, LanguageActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        rowChangePassword.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, ChangePasswordActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        if (rowExportTasks != null) {
            rowExportTasks.setOnClickListener(v -> exportTasks());
        }

        btnLogout.setOnClickListener(v -> showLogoutDialog());

        BottomNavHelper.setup(this, userId, R.id.nav_profile);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserData();
        updateLanguageLabel();
        BottomNavHelper.setup(this, userId, R.id.nav_profile);
        checkToastIntent();
    }

    private void checkToastIntent() {
        if (getIntent() != null && getIntent().hasExtra("TOAST_MESSAGE")) {
            String msg = getIntent().getStringExtra("TOAST_MESSAGE");
            getIntent().removeExtra("TOAST_MESSAGE");
            ToastUtils.showToast(this, msg);
        }
    }

    private void updateLanguageLabel() {
        if (tvSelectedLang != null) {
            String currentLang = getSharedPreferences("Settings", MODE_PRIVATE)
                    .getString("My_Lang", "fr");
            if ("en".equalsIgnoreCase(currentLang)) {
                tvSelectedLang.setText(R.string.lang_english);
            } else {
                tvSelectedLang.setText(R.string.lang_french);
            }
        }
    }

    private void loadUserData() {
        if (userId != -1) {
            User user = dbHelper.getUserById(userId);
            if (user != null) {
                String fullName = user.getPrenom() + " " + user.getNom();
                tvUserName.setText(fullName);
                tvUserEmail.setText(user.getEmail());
            }
        }
    }

    private void exportTasks() {
        if (userId == -1 || dbHelper == null) return;
        List<Task> tasks = dbHelper.getAllTasksByUser(userId);
        if (tasks == null || tasks.isEmpty()) {
            ToastUtils.showToast(this, R.string.aucune_t_che_ajout_e_pour_le_moment);
            return;
        }

        StringBuilder sb = new StringBuilder("=== StudentHub - Mes Tâches ===\n\n");
        for (Task t : tasks) {
            sb.append("• ").append(t.getTitle())
              .append("\n  - Matière : ").append(t.getSubjectName() != null ? t.getSubjectName() : "N/A")
              .append("\n  - Échéance : ").append(t.getDueDate() != null ? t.getDueDate() : "N/A")
              .append("\n  - Statut : ").append(t.getStatus() != null ? t.getStatus() : "N/A")
              .append("\n  - Priorité : ").append(t.getPriority() != null ? t.getPriority() : "N/A")
              .append("\n\n");
        }

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "StudentHub - Export des tâches");
        shareIntent.putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(shareIntent, "Partager via"));
    }

    private void showLogoutDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_confirm_action, null);
        TextView tvKicker = dialogView.findViewById(R.id.tvDialogKicker);
        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btnDialogConfirm);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnDialogCancel);

        tvKicker.setText(R.string.dialog_kicker);
        tvTitle.setText(R.string.dialog_title_logout);
        tvMessage.setText(R.string.dialog_message_logout);
        btnConfirm.setText(R.string.btn_oui);
        btnConfirm.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.color_delete));
        btnCancel.setText(R.string.btn_non);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnConfirm.setOnClickListener(v -> {
            dialog.dismiss();
            sessionManager.logout();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.putExtra("TOAST_MESSAGE", getString(R.string.deconnexion_reussie));
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        if (dialog.getWindow() != null) {
            int widthPx = (int) (getResources().getDisplayMetrics().density * 300);
            dialog.getWindow().setLayout(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}
