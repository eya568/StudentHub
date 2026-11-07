
package com.example.tp4;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class HomeActivity extends AppCompatActivity {

    TextView tvWelcome;
    // Button btnLogout;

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

        // btnLogout = findViewById(R.id.btnLogout);

        String userPrenom = getIntent().getStringExtra("USER_PRENOM");

        if (userPrenom != null && !userPrenom.isEmpty()) {

                    tvWelcome.setText(super.getString(R.string.welcome_user, userPrenom));
        } else {
            tvWelcome.setText(R.string.home_page_title);
        }

        /*
        btnLogout.setOnClickListener(v -> {
            Toast.makeText(this, "Déconnexion réussie",
                    Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(
                    HomeActivity.this, LoginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
        */
    }
}
