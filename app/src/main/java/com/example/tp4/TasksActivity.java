package com.example.tp4;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TasksActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    TextView tvEmptyMessage;
    Button btnGoToAddTask, btnBack;
    DatabaseHelper dbHelper;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        recyclerView = findViewById(R.id.recyclerViewTasks);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        btnGoToAddTask = findViewById(R.id.btnGoToAddTask);
        btnBack = findViewById(R.id.btnBack);

        dbHelper = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("USER_ID", -1);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(TasksActivity.this, HomeActivity.class);
            intent.putExtra("USER_ID", userId);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        btnGoToAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(TasksActivity.this, AddTask.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        List<Task> tasksList = dbHelper.getAllTasksByUser(userId);

        if (tasksList.isEmpty()) {
            tvEmptyMessage.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyMessage.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            TaskAdapter adapter = new TaskAdapter(tasksList, task -> {
                Intent intent = new Intent(TasksActivity.this, TaskDetailsActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("TASK_ID", task.getId());
                startActivity(intent);
            });
            recyclerView.setAdapter(adapter);
        }
    }
}
