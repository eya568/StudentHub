package com.example.tp4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class TaskDetailsActivity extends AppCompatActivity {

    TextView tvTitle, tvDescription, tvSubject, tvDueDate, tvPriority, tvStatus;
    Button btnEdit, btnDelete, btnBack;
    DatabaseHelper dbHelper;
    Task task;
    int taskId;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);

        tvTitle = findViewById(R.id.tvDetailTitle);
        tvDescription = findViewById(R.id.tvDetailDescription);
        tvSubject = findViewById(R.id.tvDetailSubject);
        tvDueDate = findViewById(R.id.tvDetailDueDate);
        tvPriority = findViewById(R.id.tvDetailPriority);
        tvStatus = findViewById(R.id.tvDetailStatus);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("USER_ID", -1);
        taskId = getIntent().getIntExtra("TASK_ID", -1);

        loadTaskDetails();

        btnEdit.setOnClickListener(v -> {
            if (task != null) {
                Intent intent = new Intent(TaskDetailsActivity.this, AddTask.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("EDIT_MODE", true);
                intent.putExtra("TASK_ID", task.getId());
                startActivity(intent);
            }
        });

        btnDelete.setOnClickListener(v -> showDeleteDialog());
        tvStatus.setOnClickListener(v -> showStatusChangeDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTaskDetails();
    }

    private void loadTaskDetails() {
        if (taskId != -1) {
            task = dbHelper.getTaskById(taskId);
        } else {
            task = (Task) getIntent().getSerializableExtra("TASK");
            if (task != null) {
                taskId = task.getId();
            }
        }

        if (task != null) {
            tvTitle.setText(task.getTitle());

            String desc = task.getDescription();
            tvDescription.setText(desc != null && !desc.isEmpty() ? desc : getString(R.string.aucune_description));

            tvSubject.setText(task.getSubjectName() != null ? task.getSubjectName() : getString(R.string.non_renseign));

            String date = task.getDueDate();
            tvDueDate.setText(date != null ? date : getString(R.string.non_d_finie));

            String prio = task.getPriority();
            updatePriorityChip(prio != null ? prio : getString(R.string.normale));

            String status = task.getStatus();
            updateStatusChip(status != null ? status : getString(R.string.en_cours));
        } else {
            Toast.makeText(this, R.string.t_che_introuvable, Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void updateStatusChip(String status) {
        tvStatus.setText(status);

        if (status.equalsIgnoreCase(getString(R.string.status_done))
                || status.equalsIgnoreCase(getString(R.string.termine))) {
            tvStatus.setBackgroundResource(R.drawable.bg_motivation_green);
        } else if (status.equalsIgnoreCase(getString(R.string.status_in_progress))
                || status.equalsIgnoreCase(getString(R.string.en_cours))) {
            tvStatus.setBackgroundResource(R.drawable.bg_progress_blue);
        } else {
            tvStatus.setBackgroundResource(R.drawable.bg_filter_pill_inactive);
        }
    }

    private void updatePriorityChip(String priority) {
        tvPriority.setText(priority);
        if (priority.equalsIgnoreCase("Élevée") || priority.equalsIgnoreCase("High")) {
            tvPriority.setBackgroundResource(R.drawable.bg_priority_high);
        } else {
            tvPriority.setBackgroundResource(R.drawable.bg_motivation_green);
        }
    }

    private void showDeleteDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.supprimer_la_t_che)
                .setMessage(getString(R.string.voulez_vous_vraiment_supprimer) + task.getTitle() + "\" ?")
                .setPositiveButton(R.string.supprimer, (dialog, which) -> {
                    if (dbHelper.deleteTask(task.getId())) {
                        Toast.makeText(this, R.string.t_che_supprim_e_avec_succ_s, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, R.string.erreur_lors_de_la_suppression, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }

    private void showStatusChangeDialog() {
        if (task == null) return;
        String[] statuses = new String[]{getString(R.string.status_todo), getString(R.string.status_in_progress), getString(R.string.status_done)};

        new AlertDialog.Builder(this)
                .setTitle(R.string.modifier_le_statut)
                .setItems(statuses, (dialog, which) -> {
                    String newStatus = statuses[which];
                    task.setStatus(newStatus);
                    if (dbHelper.updateTask(task)) {
                        updateStatusChip(newStatus);
                        Toast.makeText(this, R.string.statut_mis_a_jour, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, R.string.erreur_lors_de_la_modification, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }
}