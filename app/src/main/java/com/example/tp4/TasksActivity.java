package com.example.tp4;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TasksActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvEmptyMessage, tvSubtitle, filterToutes, filterAFaire, filterEnCours, filterTerminees;
    private Button btnGoToAddTask, btnBack;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private int userId = -1;
    private String currentFilter = "ALL"; // ALL, TODO, IN_PROGRESS, DONE

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        recyclerView    = findViewById(R.id.recyclerViewTasks);
        tvEmptyMessage  = findViewById(R.id.tvEmptyMessage);
        tvSubtitle      = findViewById(R.id.tvSubtitle);
        filterToutes    = findViewById(R.id.filterToutes);
        filterAFaire    = findViewById(R.id.filterAFaire);
        filterEnCours   = findViewById(R.id.filterEnCours);
        filterTerminees = findViewById(R.id.filterTerminees);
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
        BottomNavHelper.setup(this, userId, R.id.nav_home);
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

        setupFilterListeners();
    }

    private void setupFilterListeners() {
        if (filterToutes != null) {
            filterToutes.setOnClickListener(v -> {
                currentFilter = "ALL";
                updateFilterPillUi();
                loadTasks();
            });
        }
        if (filterAFaire != null) {
            filterAFaire.setOnClickListener(v -> {
                currentFilter = "TODO";
                updateFilterPillUi();
                loadTasks();
            });
        }
        if (filterEnCours != null) {
            filterEnCours.setOnClickListener(v -> {
                currentFilter = "IN_PROGRESS";
                updateFilterPillUi();
                loadTasks();
            });
        }
        if (filterTerminees != null) {
            filterTerminees.setOnClickListener(v -> {
                currentFilter = "DONE";
                updateFilterPillUi();
                loadTasks();
            });
        }
    }

    private void updateFilterPillUi() {
        int primaryBrown = ContextCompat.getColor(this, R.color.primary_brown);
        int white = ContextCompat.getColor(this, R.color.white);

        if (filterToutes != null) {
            boolean isSel = "ALL".equals(currentFilter);
            filterToutes.setBackgroundResource(isSel ? R.drawable.bg_filter_pill_active : R.drawable.bg_filter_pill_inactive);
            filterToutes.setTextColor(isSel ? white : primaryBrown);
        }

        if (filterAFaire != null) {
            boolean isSel = "TODO".equals(currentFilter);
            filterAFaire.setBackgroundResource(isSel ? R.drawable.bg_filter_pill_active : R.drawable.bg_filter_pill_inactive);
            filterAFaire.setTextColor(isSel ? white : primaryBrown);
        }

        if (filterEnCours != null) {
            boolean isSel = "IN_PROGRESS".equals(currentFilter);
            filterEnCours.setBackgroundResource(isSel ? R.drawable.bg_filter_pill_active : R.drawable.bg_filter_pill_inactive);
            filterEnCours.setTextColor(isSel ? white : primaryBrown);
        }

        if (filterTerminees != null) {
            boolean isSel = "DONE".equals(currentFilter);
            filterTerminees.setBackgroundResource(isSel ? R.drawable.bg_filter_pill_active : R.drawable.bg_filter_pill_inactive);
            filterTerminees.setTextColor(isSel ? white : primaryBrown);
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
        loadTasks();
        checkToastIntent();
    }

    private void checkToastIntent() {
        if (getIntent() != null && getIntent().hasExtra("TOAST_MESSAGE")) {
            String msg = getIntent().getStringExtra("TOAST_MESSAGE");
            getIntent().removeExtra("TOAST_MESSAGE");
            ToastUtils.showToast(this, msg);
        }
    }

    private void loadTasks() {
        List<Task> allTasks = dbHelper.getAllTasksByUser(userId);
        if (allTasks == null) {
            allTasks = Collections.emptyList();
        }

        int totalCount = allTasks.size();
        if (tvSubtitle != null) {
            tvSubtitle.setText(getString(R.string.tasks_subtitle_format, totalCount));
        }
        if (filterToutes != null) {
            filterToutes.setText(getString(R.string.toutes_count_format, totalCount));
        }

        List<Task> filteredList = new ArrayList<>();
        for (Task t : allTasks) {
            boolean isDone = "Terminée".equalsIgnoreCase(t.getStatus()) || "Completed".equalsIgnoreCase(t.getStatus()) || "Done".equalsIgnoreCase(t.getStatus());
            boolean isInProgress = "En cours".equalsIgnoreCase(t.getStatus()) || "In progress".equalsIgnoreCase(t.getStatus());

            if ("ALL".equals(currentFilter)) {
                filteredList.add(t);
            } else if ("TODO".equals(currentFilter) && !isDone && !isInProgress) {
                filteredList.add(t);
            } else if ("IN_PROGRESS".equals(currentFilter) && isInProgress) {
                filteredList.add(t);
            } else if ("DONE".equals(currentFilter) && isDone) {
                filteredList.add(t);
            }
        }

        if (tvEmptyMessage != null) {
            tvEmptyMessage.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
        }
        if (recyclerView != null) {
            recyclerView.setVisibility(filteredList.isEmpty() ? View.GONE : View.VISIBLE);

            TaskAdapter adapter = new TaskAdapter(filteredList, task -> {
                Intent intent = new Intent(TasksActivity.this, TaskDetailsActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("TASK_ID", task.getId());
                startActivity(intent);
            });
            adapter.setOnTaskStatusChangedListener((task, isCompleted) -> {
                dbHelper.updateTask(task);
                ToastUtils.showToast(TasksActivity.this, isCompleted ? "Tâche marquée comme terminée" : "Tâche marquée comme à faire");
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