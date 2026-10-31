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
    //Helper for format validation
    private boolean validateAndRegister() {
        String nom = nomEditText.getText().toString().trim();
        String prenom = prenomEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (nom.length() < 2 || prenom.length() < 2) {
            Toast.makeText(this, "Le nom et le prénom doivent contenir au moins 2 caractères", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Format d'e-mail invalide", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Le mot de passe doit contenir au moins 6 caractères", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Les mots de passe ne correspondent pas", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (dbHelper.checkEmailExists(email)) {
            Toast.makeText(this, "Cet email est déjà utilisé", Toast.LENGTH_SHORT).show();
            return false;
        }

        // If all checks pass, insert into database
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