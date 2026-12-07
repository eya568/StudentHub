package com.example.tp4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {
    Button loginButton;
    TextInputEditText emailEditText;
    TextInputEditText passwordEditText;
    TextView registerTv;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        SessionManager sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.putExtra("USER_PRENOM", sessionManager.getUserPrenom());
            intent.putExtra("USER_ID", sessionManager.getUserId());
            startActivity(intent);
            finish();
            return;
        }

        loginButton = findViewById(R.id.btnLogin);
        emailEditText = findViewById(R.id.etEmail);
        passwordEditText = findViewById(R.id.etPassword);
        registerTv = findViewById(R.id.tvGoToRegister);

        dbHelper = new DatabaseHelper(this);

        loginButton.setOnClickListener(v -> {
            if (ValidationUtils.checkRequiredField(emailEditText, getString(R.string.veuillez_saisir_votre_e_mail), this)) return;
            if (ValidationUtils.checkRequiredField(passwordEditText, getString(R.string.veuillez_saisir_votre_mot_de_passe), this)) return;
            if (!ValidationUtils.isValidEmail(emailEditText, this)) return;

            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            User user = dbHelper.checkUser(email, password);
            if (user != null) {
                sessionManager.createLoginSession(user.getId(), user.getPrenom());
                Toast.makeText(this, R.string.connexion_r_ussie, Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, HomeActivity.class);
                intent.putExtra(getString(R.string.user_prenom), user.getPrenom());
                intent.putExtra(getString(R.string.user_id), user.getId());
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, R.string.identifiants_incorrects, Toast.LENGTH_SHORT).show();
            }
        });

        registerTv.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegisterActivity.class);
            startActivity(intent);
        });
    }
}