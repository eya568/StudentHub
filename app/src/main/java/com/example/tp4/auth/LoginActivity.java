package com.example.tp4.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tp4.R;
import com.example.tp4.home.HomeActivity;
import com.example.tp4.model.User;
import com.example.tp4.model.Task;
import com.example.tp4.model.Matiere;
import com.example.tp4.data.DatabaseHelper;
import com.example.tp4.data.SessionManager;
import com.example.tp4.util.BottomNavHelper;
import com.example.tp4.util.ToastUtils;
import com.example.tp4.util.ValidationUtils;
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

            String email = emailEditText.getText() != null ? emailEditText.getText().toString().trim() : "";
            String password = passwordEditText.getText() != null ? passwordEditText.getText().toString().trim() : "";

            User user = dbHelper.checkUser(email, password);
            if (user != null) {
                sessionManager.createLoginSession(user.getId(), user.getPrenom());
                Intent intent = new Intent(this, HomeActivity.class);
                intent.putExtra("USER_PRENOM", user.getPrenom());
                intent.putExtra("USER_ID", user.getId());
                intent.putExtra("TOAST_MESSAGE", getString(R.string.connexion_r_ussie));
                startActivity(intent);
                finish();
            } else {
                ToastUtils.showToast(this, R.string.identifiants_incorrects);
            }
        });

        registerTv.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegisterActivity.class);
            startActivity(intent);
        });

        checkToastIntent();
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkToastIntent();
    }

    private void checkToastIntent() {
        if (getIntent() != null && getIntent().hasExtra("TOAST_MESSAGE")) {
            String msg = getIntent().getStringExtra("TOAST_MESSAGE");
            getIntent().removeExtra("TOAST_MESSAGE");
            ToastUtils.showToast(this, msg);
        }
    }
}
