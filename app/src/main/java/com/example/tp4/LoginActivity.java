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

public class LoginActivity extends AppCompatActivity {
    Button loginButton;
    EditText emailEditText;
    EditText passwordEditText;
    TextView registerTv;
    //the db helper
    DatabaseHelper dbHelper;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        loginButton = findViewById(R.id.btnLogin);
        emailEditText = findViewById(R.id.etEmail);
        passwordEditText = findViewById(R.id.etPassword);
        registerTv = findViewById(R.id.tvGoToRegister);

        //initializing the db helper
        dbHelper = new DatabaseHelper(this);
        loginButton.setOnClickListener(v -> {
            if (!ValidationUtils.isNotEmpty(this, emailEditText, passwordEditText)) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!ValidationUtils.isValidEmail(this, emailEditText)) {
                return;
            }

            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            //check if user exists
            User user = dbHelper.checkUser(email, password);
            if (user != null) {
                Toast.makeText(this, "Connexion réussie", Toast.LENGTH_SHORT).show();
                //start home activity
                Intent intent = new Intent(this, HomeActivity.class);
                intent.putExtra("USER_PRENOM", user.getPrenom());
                intent.putExtra("USER_ID", user.getId());
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Identifiants incorrects", Toast.LENGTH_SHORT).show();
            }
        });

        //the button nav to register
        registerTv.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegisterActivity.class);
            startActivity(intent);
        });

    }




}