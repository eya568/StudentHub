package com.example.tp4;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SubjectsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    TextView tvEmptyMessage;
    Button btnGoToAddSubject;
    DatabaseHelper dbHelper;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subjects);

        recyclerView = findViewById(R.id.recyclerViewSubjects);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        btnGoToAddSubject = findViewById(R.id.btnGoToAddSubject);

        dbHelper = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("USER_ID", -1);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        //clear the stack
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(SubjectsActivity.this, HomeActivity.class);
            intent.putExtra("USER_ID", userId);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });


        btnGoToAddSubject.setOnClickListener(v -> {
            Intent intent = new Intent(SubjectsActivity.this, AddSubjectActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSubjects();
    }

    private void loadSubjects() {
        List<Matiere> subjectsList = dbHelper.getAllMatieresByUser(userId);

        if (subjectsList.isEmpty()) {
            tvEmptyMessage.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyMessage.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            SubjectAdapter adapter = new SubjectAdapter(subjectsList, matiere -> {
                Intent intent = new Intent(SubjectsActivity.this, SubjectDetailsActivity.class);
                intent.putExtra("MATIERE", matiere);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            });
            recyclerView.setAdapter(adapter);
        }
    }
}