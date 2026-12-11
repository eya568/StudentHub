package com.example.tp4;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private TextView tvWelcome, tvSubjectsCount, tvTasksCount;

    private View btnMySubjects, btnMyTasks, btnLogout;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private int userId = -1;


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

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        tvWelcome      = findViewById(R.id.tvWelcome);
        tvSubjectsCount = findViewById(R.id.tvSubjectsCount);
        tvTasksCount   = findViewById(R.id.tvTasksCount);
        btnMySubjects  = findViewById(R.id.btnMySubjects);
        btnMyTasks     = findViewById(R.id.btnMyTasks);
        btnLogout      = findViewById(R.id.btnLogout);

        // ---- Resolve user id: intent first, then session, else bounce to login ----
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            userId = sessionManager.getUserId();
        }
        if (userId == -1) {
            goToLogin();
            return;
        }
        BottomNavHelper.setup(this, userId, R.id.nav_home);
        checkToastIntent();

        String userPrenom = getIntent().getStringExtra("USER_PRENOM");
        if (userPrenom == null || userPrenom.isEmpty()) {
            userPrenom = sessionManager.getUserPrenom();
        }
        if (tvWelcome != null && userPrenom != null && !userPrenom.isEmpty()) {
            tvWelcome.setText(getString(R.string.salut_user, userPrenom));
        }

        if (btnMySubjects != null) {
            btnMySubjects.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, SubjectsActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            });
        }

        if (btnMyTasks != null) {
            btnMyTasks.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, TasksActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            });
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                sessionManager.logout();
                goToLogin();
            });
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        checkToastIntent();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCounts();
        checkToastIntent();
    }

    private void checkToastIntent() {
        if (getIntent() != null && getIntent().hasExtra("TOAST_MESSAGE")) {
            String msg = getIntent().getStringExtra("TOAST_MESSAGE");
            getIntent().removeExtra("TOAST_MESSAGE");
            ToastUtils.showToast(this, msg);
        }
    }

    private void loadCounts() {
        if (userId == -1 || dbHelper == null) return;

        List<Matiere> matieres = dbHelper.getAllMatieresByUser(userId);
        int subjectCount = matieres != null ? matieres.size() : 0;
        if (tvSubjectsCount != null) {
            tvSubjectsCount.setText(getResources().getQuantityString(
                    R.plurals.matiere_count_format,
                    subjectCount,
                    subjectCount
            ));
        }

        List<Task> tasks = dbHelper.getAllTasksByUser(userId);
        int taskCount = tasks != null ? tasks.size() : 0;
        if (tvTasksCount != null) {
            tvTasksCount.setText(getString(R.string.task_count_format, taskCount));
        }
    }

    /** Clears the back stack and returns the user to the login screen. */
    private void goToLogin() {
        Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}