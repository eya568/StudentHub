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

public class TasksActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvEmptyMessage;
    private Button btnGoToAddTask, btnBack;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private int userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        recyclerView    = findViewById(R.id.recyclerViewTasks);
        tvEmptyMessage  = findViewById(R.id.tvEmptyMessage);
        btnGoToAddTask  = findViewById(R.id.btnGoToAddTask);
        btnBack         = findViewById(R.id.btnBack);

        // ---- Resolve user id: intent, then session, else bounce to login ----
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
                Intent intent = new Intent(TasksActivity.this, HomeActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        if (btnGoToAddTask != null) {
            btnGoToAddTask.setOnClickListener(v -> {
                Intent intent = new Intent(TasksActivity.this, AddTask.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        // Defensive: DB may return null if the query fails / no cursor
        List<Task> tasksList = dbHelper.getAllTasksByUser(userId);
        if (tasksList == null) {
            tasksList = Collections.emptyList();
        }

        if (tvEmptyMessage != null) {
            tvEmptyMessage.setVisibility(tasksList.isEmpty() ? View.VISIBLE : View.GONE);
        }
        if (recyclerView != null) {
            recyclerView.setVisibility(tasksList.isEmpty() ? View.GONE : View.VISIBLE);

            TaskAdapter adapter = new TaskAdapter(tasksList, task -> {
                Intent intent = new Intent(TasksActivity.this, TaskDetailsActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("TASK_ID", task.getId());
                startActivity(intent);
            });
            recyclerView.setAdapter(adapter);
        }
    }

    private void goToLogin() {
        Intent intent = new Intent(TasksActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}