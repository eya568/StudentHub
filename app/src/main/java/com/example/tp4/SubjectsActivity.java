package com.example.tp4;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Collections;
import java.util.List;

public class SubjectsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvEmptyMessage, tvSubjectCount;
    private Button btnGoToAddSubject, btnBack;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private int userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subjects);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        recyclerView      = findViewById(R.id.recyclerViewSubjects);
        tvEmptyMessage    = findViewById(R.id.tvEmptyMessage);
        tvSubjectCount    = findViewById(R.id.tvSubjectCount);
        btnGoToAddSubject = findViewById(R.id.btnGoToAddSubject);
        btnBack           = findViewById(R.id.btnBack);

        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            userId = sessionManager.getUserId();
        }
        if (userId == -1) {
            goToLogin();
            return;
        }

        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                Intent intent = new Intent(SubjectsActivity.this, HomeActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        if (btnGoToAddSubject != null) {
            btnGoToAddSubject.setOnClickListener(v -> {
                Intent intent = new Intent(SubjectsActivity.this, AddSubjectActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSubjects();
    }

    private void loadSubjects() {
        List<Matiere> subjectsList = dbHelper.getAllMatieresByUser(userId);
        if (subjectsList == null) {
            subjectsList = Collections.emptyList();
        }

        if (tvSubjectCount != null) {
            String countText = getResources().getQuantityString(
                    R.plurals.matiere_count_format,
                    subjectsList.size(),
                    subjectsList.size()
            );
            tvSubjectCount.setText(countText);
        }

        if (tvEmptyMessage != null) {
            tvEmptyMessage.setVisibility(subjectsList.isEmpty() ? View.VISIBLE : View.GONE);
        }
        if (recyclerView != null) {
            recyclerView.setVisibility(subjectsList.isEmpty() ? View.GONE : View.VISIBLE);

            SubjectAdapter adapter = new SubjectAdapter(subjectsList, matiere -> {
                Intent intent = new Intent(SubjectsActivity.this, SubjectDetailsActivity.class);
                // Pass only the id — safer than passing the whole object
                intent.putExtra("MATIERE_ID", matiere.getId());
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            });
            recyclerView.setAdapter(adapter);
        }
    }

    private void goToLogin() {
        Intent intent = new Intent(SubjectsActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}