package com.example.tp4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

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

        String email = emailEditText.getText().toString().trim();
        if (dbHelper.checkEmailExists(email)) {
            String msg = getString(R.string.cet_email_est_deja_utilise);
            ValidationUtils.setErrorOnField(emailEditText, msg);
            emailEditText.requestFocus();
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            return false;
        }

        String nom = nomEditText.getText().toString().trim();
        String prenom = prenomEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        boolean success = dbHelper.addUser(nom, prenom, email, password);
        if (success) {
            Toast.makeText(this, R.string.compte_cr_avec_succ_s, Toast.LENGTH_SHORT).show();
            return true;
        } else {
            Toast.makeText(this, R.string.erreur_lors_de_l_inscription, Toast.LENGTH_SHORT).show();
            return false;
        }
    }
}