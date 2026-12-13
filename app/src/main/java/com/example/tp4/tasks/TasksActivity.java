package com.example.tp4.tasks;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tp4.R;
import com.example.tp4.data.DatabaseHelper;
import com.example.tp4.data.SessionManager;
import com.example.tp4.model.Task;
import com.example.tp4.util.BottomNavHelper;
import com.example.tp4.util.ToastUtils;
import com.example.tp4.auth.LoginActivity;
import com.example.tp4.home.HomeActivity;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TasksActivity extends AppCompatActivity {

    private static final String FILTER_ALL = "ALL";
    private static final String FILTER_TODO = "TODO";
    private static final String FILTER_IN_PROGRESS = "IN_PROGRESS";
    private static final String FILTER_DONE = "DONE";

    private RecyclerView recyclerView;
    private TextView tvEmptyMessage, tvSubtitle, filterToutes, filterAFaire, filterEnCours, filterTerminees;
    private Button btnGoToAddTask, btnBack;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private int userId = -1;
    private String currentFilter = FILTER_ALL;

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
                currentFilter = FILTER_ALL;
                updateFilterPillUi();
                loadTasks();
            });
        }
        if (filterAFaire != null) {
            filterAFaire.setOnClickListener(v -> {
                currentFilter = FILTER_TODO;
                updateFilterPillUi();
                loadTasks();
            });
        }
        if (filterEnCours != null) {
            filterEnCours.setOnClickListener(v -> {
                currentFilter = FILTER_IN_PROGRESS;
                updateFilterPillUi();
                loadTasks();
            });
        }
        if (filterTerminees != null) {
            filterTerminees.setOnClickListener(v -> {
                currentFilter = FILTER_DONE;
                updateFilterPillUi();
                loadTasks();
            });
        }
    }

    private void updateFilterPillUi() {
        int primaryBrown = ContextCompat.getColor(this, R.color.primary_brown);
        int white = ContextCompat.getColor(this, R.color.white);

        if (filterToutes != null) {
            boolean active = FILTER_ALL.equals(currentFilter);
            filterToutes.setBackgroundResource(active ? R.drawable.bg_filter_pill_active : R.drawable.bg_filter_pill_inactive);
            filterToutes.setTextColor(active ? white : primaryBrown);
        }
        if (filterAFaire != null) {
            boolean active = FILTER_TODO.equals(currentFilter);
            filterAFaire.setBackgroundResource(active ? R.drawable.bg_filter_pill_active : R.drawable.bg_filter_pill_inactive);
            filterAFaire.setTextColor(active ? white : primaryBrown);
        }
        if (filterEnCours != null) {
            boolean active = FILTER_IN_PROGRESS.equals(currentFilter);
            filterEnCours.setBackgroundResource(active ? R.drawable.bg_filter_pill_active : R.drawable.bg_filter_pill_inactive);
            filterEnCours.setTextColor(active ? white : primaryBrown);
        }
        if (filterTerminees != null) {
            boolean active = FILTER_DONE.equals(currentFilter);
            filterTerminees.setBackgroundResource(active ? R.drawable.bg_filter_pill_active : R.drawable.bg_filter_pill_inactive);
            filterTerminees.setTextColor(active ? white : primaryBrown);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
        checkToastIntent();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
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
        List<Task> allTasks = dbHelper.getTasksWithSubjectByUser(userId);
        if (allTasks == null) {
            allTasks = Collections.emptyList();
        }

        List<Task> filteredTasks = new ArrayList<>();
        int todoCount = 0;
        int inProgressCount = 0;
        int doneCount = 0;

        for (Task t : allTasks) {
            if (t.isCompleted()) {
                doneCount++;
            } else if (t.isInProgress()) {
                inProgressCount++;
            } else {
                todoCount++;
            }

            if (FILTER_TODO.equals(currentFilter)) {
                if (!t.isCompleted() && !t.isInProgress()) filteredTasks.add(t);
            } else if (FILTER_IN_PROGRESS.equals(currentFilter)) {
                if (t.isInProgress()) filteredTasks.add(t);
            } else if (FILTER_DONE.equals(currentFilter)) {
                if (t.isCompleted()) filteredTasks.add(t);
            } else {
                filteredTasks.add(t);
            }
        }

        updatePillCounts(allTasks.size(), todoCount, inProgressCount, doneCount);

        if (tvSubtitle != null) {
            tvSubtitle.setText(getString(R.string.tasks_subtitle_format, allTasks.size()));
        }

        if (tvEmptyMessage != null) {
            tvEmptyMessage.setVisibility(filteredTasks.isEmpty() ? View.VISIBLE : View.GONE);
        }

        if (recyclerView != null) {
            recyclerView.setVisibility(filteredTasks.isEmpty() ? View.GONE : View.VISIBLE);
            TaskAdapter adapter = new TaskAdapter(filteredTasks, task -> {
                Intent intent = new Intent(TasksActivity.this, TaskDetailsActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("TASK_ID", task.getId());
                startActivity(intent);
            });
            adapter.setOnTaskLongClickListener(this::showDeleteTaskDialog);
            adapter.setOnTaskStatusChangedListener((task, isCompleted) -> {
                dbHelper.updateTask(task);
                ToastUtils.showToast(TasksActivity.this,
                        isCompleted ? getString(R.string.status_done) : getString(R.string.status_todo));
                loadTasks();
            });
            recyclerView.setAdapter(adapter);
        }
    }

    private void showDeleteTaskDialog(Task task) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_confirm_action, null);
        TextView tvKicker = dialogView.findViewById(R.id.tvDialogKicker);
        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btnDialogConfirm);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnDialogCancel);

        tvKicker.setText(R.string.dialog_kicker);
        tvTitle.setText(R.string.dialog_title_delete);
        tvMessage.setText(getString(R.string.voulez_vous_vraiment_supprimer_tache, task.getTitle()) + "\n\n" + getString(R.string.action_irreversible));
        btnConfirm.setText(R.string.btn_oui);
        btnConfirm.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.color_delete));
        btnCancel.setText(R.string.btn_non);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnConfirm.setOnClickListener(v -> {
            dialog.dismiss();
            if (dbHelper.deleteTask(task.getId())) {
                ToastUtils.showToast(this, R.string.t_che_supprim_e_avec_succ_s);
                loadTasks();
            } else {
                ToastUtils.showToast(this, R.string.erreur_lors_de_la_suppression);
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        if (dialog.getWindow() != null) {
            int widthPx = (int) (getResources().getDisplayMetrics().density * 300);
            dialog.getWindow().setLayout(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void updatePillCounts(int total, int todo, int inProgress, int done) {
        if (filterToutes != null) filterToutes.setText(getString(R.string.toutes_count_format, total));
        if (filterAFaire != null) filterAFaire.setText(getString(R.string.faire) + " · " + todo);
        if (filterEnCours != null) filterEnCours.setText(getString(R.string.en_cours) + " · " + inProgress);
        if (filterTerminees != null) filterTerminees.setText(getString(R.string.termine) + " · " + done);
    }

    private void goToLogin() {
        Intent intent = new Intent(TasksActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
