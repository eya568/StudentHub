package com.example.tp4.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tp4.R;
import com.example.tp4.data.DatabaseHelper;
import com.example.tp4.data.SessionManager;
import com.example.tp4.model.User;
import com.example.tp4.settings.ProfileActivity;
import com.example.tp4.util.BottomNavHelper;
import com.example.tp4.util.ToastUtils;
import com.example.tp4.util.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;

public class ChangePasswordActivity extends AppCompatActivity {

    private int userId;
    private DatabaseHelper dbHelper;
    private TextInputEditText etCurrentPassword, etNewPassword, etConfirmPassword;
    private Button btnSavePassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        dbHelper = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            SessionManager sessionManager = new SessionManager(this);
            userId = sessionManager.getUserId();
        }

        Button btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnSavePassword = findViewById(R.id.btnSavePassword);

        btnSavePassword.setOnClickListener(v -> validateAndChangePassword());

        BottomNavHelper.setup(this, userId, R.id.nav_profile);
    }

    private void validateAndChangePassword() {
        if (ValidationUtils.checkRequiredField(etCurrentPassword, getString(R.string.saisir_le_mot_de_passe_actuel), this)) return;
        if (ValidationUtils.checkRequiredField(etNewPassword, getString(R.string.saisir_un_nouveau_mot_de_passe), this)) return;
        if (ValidationUtils.checkRequiredField(etConfirmPassword, getString(R.string.repeter_le_nouveau_mot_de_passe), this)) return;

        if (!ValidationUtils.isValidPassword(etNewPassword, this)) return;
        if (!ValidationUtils.doPasswordsMatch(etNewPassword, etConfirmPassword, this)) return;

        User user = dbHelper.getUserById(userId);
        if (user != null) {
            String passText = etCurrentPassword.getText() != null ? etCurrentPassword.getText().toString().trim() : "";
            String currentHashed = ValidationUtils.hashPassword(passText);
            if (!currentHashed.equals(user.getPassword())) {
                ValidationUtils.setErrorOnField(etCurrentPassword, getString(R.string.mot_de_passe_actuel_incorrect));
                ToastUtils.showToast(this, R.string.mot_de_passe_actuel_incorrect);
                etCurrentPassword.requestFocus();
                return;
            } else {
                ValidationUtils.clearErrorOnField(etCurrentPassword);
            }
        }

        String newPass = etNewPassword.getText() != null ? etNewPassword.getText().toString().trim() : "";
        boolean updated = dbHelper.updatePassword(userId, newPass);
        if (updated) {
            ToastUtils.showToast(this, R.string.mot_de_passe_modifie_avec_succes);
            Intent intent = new Intent(ChangePasswordActivity.this, ProfileActivity.class);
            intent.putExtra("USER_ID", userId);
            intent.putExtra("TOAST_MESSAGE", getString(R.string.mot_de_passe_modifie_avec_succes));
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        } else {
            ToastUtils.showToast(this, R.string.erreur_lors_de_la_modification);
        }
    }
}
