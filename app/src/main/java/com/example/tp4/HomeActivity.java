package com.example.tp4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class HomeActivity extends AppCompatActivity {

    TextView tvWelcome;
    Button btnMySubjects;
    int userId;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );
                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );
                    return insets;
                }
        );

        tvWelcome = findViewById(R.id.tvWelcome);
        btnMySubjects = findViewById(R.id.btnMySubjects);

        String userPrenom = getIntent().getStringExtra("USER_PRENOM");
        userId = getIntent().getIntExtra("USER_ID", -1);

        btnMySubjects.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SubjectsActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        Button btnMyTasks = findViewById(R.id.btnMyTasks);
        btnMyTasks.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, TasksActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        if (userPrenom != null && !userPrenom.isEmpty()) {
            tvWelcome.setText(getString(R.string.welcome_user, userPrenom));
        } else {
            tvWelcome.setText(R.string.home_page_title);
        }
        Button btnLogout = findViewById(R.id.btnLogout);

        btnLogout.setOnClickListener(v -> {
            SessionManager sessionManager = new SessionManager(this);
            sessionManager.logout();

            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnLogout.setOnClickListener(v -> {
            SessionManager sessionManager = new SessionManager(this);
            sessionManager.logout();

            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}