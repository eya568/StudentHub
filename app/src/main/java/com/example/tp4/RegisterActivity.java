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
        if (ValidationUtils.checkRequiredField(nomEditText, "Veuillez saisir votre nom.", this)) return false;
        if (ValidationUtils.checkRequiredField(prenomEditText, "Veuillez saisir votre prénom.", this)) return false;
        if (ValidationUtils.checkRequiredField(emailEditText, "Veuillez saisir votre e-mail.", this)) return false;
        if (ValidationUtils.checkRequiredField(passwordEditText, "Veuillez saisir un mot de passe.", this)) return false;
        if (ValidationUtils.checkRequiredField(confirmPasswordEditText, "Veuillez confirmer le mot de passe.", this)) return false;

        if (!ValidationUtils.isValidName(nomEditText, this) || !ValidationUtils.isValidName(prenomEditText, this)) return false;
        if (!ValidationUtils.isValidEmail(emailEditText, this)) return false;
        if (!ValidationUtils.isValidPassword(passwordEditText, this)) return false;
        if (!ValidationUtils.doPasswordsMatch(passwordEditText, confirmPasswordEditText, this)) return false;

        String email = emailEditText.getText().toString().trim();
        if (dbHelper.checkEmailExists(email)) {
            String msg = "Cet email est déjà utilisé";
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
            Toast.makeText(this, "Compte créé avec succès", Toast.LENGTH_SHORT).show();
            return true;
        } else {
            Toast.makeText(this, "Erreur lors de l'inscription", Toast.LENGTH_SHORT).show();
            return false;
        }
    }
}