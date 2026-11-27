package com.example.tp4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RegisterActivity extends AppCompatActivity {
   Button registerButton;
   EditText nomEditText;
   EditText prenomEditText;
   EditText emailEditText;
   EditText passwordEditText;
   EditText confirmPasswordEditText;
   //the db helper
    DatabaseHelper dbHelper;
    TextView tvGoToLogin;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        registerButton = findViewById(R.id.btnRegister);
        nomEditText = findViewById(R.id.etNom);
        prenomEditText = findViewById(R.id.etPrenom);
        emailEditText = findViewById(R.id.etRegEmail);
        passwordEditText = findViewById(R.id.etRegPassword);
        confirmPasswordEditText = findViewById(R.id.etConfirmPassword);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);
        //initializing the db helper
        dbHelper = new DatabaseHelper(this);

        registerButton.setOnClickListener(v -> {
            if (validateAndRegister()) {
                finish();
            }
        });
        //go back to logiun
        tvGoToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }
    private boolean validateAndRegister() {
        // 1. Check if all fields are filled
        if (!ValidationUtils.isNotEmpty(this, nomEditText, prenomEditText, emailEditText, passwordEditText, confirmPasswordEditText)) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!ValidationUtils.isValidName(this, nomEditText) ||
                !ValidationUtils.isValidName(this, prenomEditText)) {
            return false;
        }

        if (!ValidationUtils.isValidEmail(this, emailEditText)) {
            return false;
        }

        if (!ValidationUtils.isValidPassword(this, passwordEditText)) {
            return false;
        }

        if (!ValidationUtils.doPasswordsMatch(this, passwordEditText, confirmPasswordEditText)) {
            return false;
        }

        String email = emailEditText.getText().toString().trim();
        if (dbHelper.checkEmailExists(email)) {
            emailEditText.setError("Cet email est déjà utilisé");
            emailEditText.requestFocus();
            Toast.makeText(this, "Cet email est déjà utilisé", Toast.LENGTH_SHORT).show();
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