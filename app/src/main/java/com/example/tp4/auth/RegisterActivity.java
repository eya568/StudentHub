package com.example.tp4.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tp4.R;
import com.example.tp4.model.User;
import com.example.tp4.model.Task;
import com.example.tp4.model.Matiere;
import com.example.tp4.data.DatabaseHelper;
import com.example.tp4.data.SessionManager;
import com.example.tp4.util.BottomNavHelper;
import com.example.tp4.util.ToastUtils;
import com.example.tp4.util.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {
    Button registerButton;
    TextInputEditText nomEditText;
    TextInputEditText prenomEditText;
    TextInputEditText emailEditText;
    TextInputEditText passwordEditText;
    TextInputEditText confirmPasswordEditText;
    DatabaseHelper dbHelper;
    TextView tvGoToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        registerButton = findViewById(R.id.btnRegister);
        nomEditText = findViewById(R.id.etNom);
        prenomEditText = findViewById(R.id.etPrenom);
        emailEditText = findViewById(R.id.etRegEmail);
        passwordEditText = findViewById(R.id.etRegPassword);
        confirmPasswordEditText = findViewById(R.id.etConfirmPassword);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);
        dbHelper = new DatabaseHelper(this);

        registerButton.setOnClickListener(v -> {
            if (validateAndRegister()) {
                finish();
            }
        });

        tvGoToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private boolean validateAndRegister() {
        if (ValidationUtils.checkRequiredField(nomEditText, getString(R.string.veuillez_saisir_votre_nom), this)) return false;
        if (ValidationUtils.checkRequiredField(prenomEditText, getString(R.string.veuillez_saisir_votre_pr_nom), this)) return false;
        if (ValidationUtils.checkRequiredField(emailEditText, getString(R.string.veuillez_saisir_votre_e_mail), this)) return false;
        if (ValidationUtils.checkRequiredField(passwordEditText, getString(R.string.veuillez_saisir_un_mot_de_passe), this)) return false;
        if (ValidationUtils.checkRequiredField(confirmPasswordEditText, getString(R.string.veuillez_confirmer_le_mot_de_passe), this)) return false;

        if (!ValidationUtils.isValidName(nomEditText, this) || !ValidationUtils.isValidName(prenomEditText, this)) return false;
        if (!ValidationUtils.isValidEmail(emailEditText, this)) return false;
        if (!ValidationUtils.isValidPassword(passwordEditText, this)) return false;
        if (!ValidationUtils.doPasswordsMatch(passwordEditText, confirmPasswordEditText, this)) return false;

        String email = emailEditText.getText() != null ? emailEditText.getText().toString().trim() : "";
        if (dbHelper.checkEmailExists(email)) {
            String msg = getString(R.string.cet_email_est_deja_utilise);
            ValidationUtils.setErrorOnField(emailEditText, msg);
            emailEditText.requestFocus();
            ToastUtils.showToast(this, msg);
            return false;
        }

        String nom = nomEditText.getText() != null ? nomEditText.getText().toString().trim() : "";
        String prenom = prenomEditText.getText() != null ? prenomEditText.getText().toString().trim() : "";
        String password = passwordEditText.getText() != null ? passwordEditText.getText().toString().trim() : "";

        boolean success = dbHelper.addUser(nom, prenom, email, password);
        if (success) {
            ToastUtils.showToast(this, R.string.compte_cr_avec_succ_s);
            return true;
        } else {
            ToastUtils.showToast(this, R.string.erreur_lors_de_l_inscription);
            return false;
        }
    }
}
