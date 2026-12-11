package com.example.tp4;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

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
        BottomNavHelper.setup(this, userId, R.id.nav_home);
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
        tvPriority.setOnClickListener(v -> showPriorityChangeDialog());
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

    private void updateStatusChip(String rawStatus) {
        if (rawStatus == null) rawStatus = "";

        if (rawStatus.equalsIgnoreCase("Terminée")
                || rawStatus.equalsIgnoreCase("Done")
                || rawStatus.equalsIgnoreCase("Completed")
                || rawStatus.equalsIgnoreCase(getString(R.string.status_done))) {
            tvStatus.setText(R.string.status_done);
            tvStatus.setBackgroundResource(R.drawable.bg_motivation_green);
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.primary_brown));
        } else if (rawStatus.equalsIgnoreCase("En cours")
                || rawStatus.equalsIgnoreCase("In progress")
                || rawStatus.equalsIgnoreCase(getString(R.string.status_in_progress))) {
            tvStatus.setText(R.string.status_in_progress);
            tvStatus.setBackgroundResource(R.drawable.bg_progress_blue);
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.primary_brown));
        } else {
            tvStatus.setText(R.string.status_todo);
            tvStatus.setBackgroundResource(R.drawable.bg_filter_pill_inactive);
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.primary_brown));
        }
    }

    private void updatePriorityChip(String rawPriority) {
        if (rawPriority == null) rawPriority = "";

        if (rawPriority.equalsIgnoreCase("Élevée")
                || rawPriority.equalsIgnoreCase("High")
                || rawPriority.equalsIgnoreCase(getString(R.string.priority_high))) {
            tvPriority.setText(R.string.priority_high);
            tvPriority.setBackgroundResource(R.drawable.bg_priority_high);
            tvPriority.setTextColor(ContextCompat.getColor(this, R.color.primary_brown));
        } else if (rawPriority.equalsIgnoreCase("Moyenne")
                || rawPriority.equalsIgnoreCase("Medium")
                || rawPriority.equalsIgnoreCase(getString(R.string.priority_medium))) {
            tvPriority.setText(R.string.priority_medium);
            tvPriority.setBackgroundResource(R.drawable.bg_priority_medium);
            tvPriority.setTextColor(ContextCompat.getColor(this, R.color.primary_brown));
        } else {
            tvPriority.setText(R.string.priority_normal);
            tvPriority.setBackgroundResource(R.drawable.bg_priority_normal);
            tvPriority.setTextColor(ContextCompat.getColor(this, R.color.primary_brown));
        }
    }

    private void showPriorityChangeDialog() {
        if (task == null) return;

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_select_priority, null);
        MaterialButton btnNormal = dialogView.findViewById(R.id.btnPrioNormal);
        MaterialButton btnMedium = dialogView.findViewById(R.id.btnPrioMedium);
        MaterialButton btnHigh = dialogView.findViewById(R.id.btnPrioHigh);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnPrioCancel);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        View.OnClickListener listener = v -> {
            String newPriority;
            int id = v.getId();
            if (id == R.id.btnPrioNormal) {
                newPriority = "Normale";
            } else if (id == R.id.btnPrioMedium) {
                newPriority = "Moyenne";
            } else {
                newPriority = "Élevée";
            }

            task.setPriority(newPriority);
            if (dbHelper.updateTask(task)) {
                updatePriorityChip(newPriority);
                Toast.makeText(this, R.string.statut_mis_a_jour, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, R.string.erreur_lors_de_la_modification, Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
        };

        btnNormal.setOnClickListener(listener);
        btnMedium.setOnClickListener(listener);
        btnHigh.setOnClickListener(listener);
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        if (dialog.getWindow() != null) {
            int widthPx = (int) (getResources().getDisplayMetrics().density * 300);
            dialog.getWindow().setLayout(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void showDeleteDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_confirm_action, null);
        TextView tvKicker = dialogView.findViewById(R.id.tvDialogKicker);
        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btnDialogConfirm);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnDialogCancel);

        tvKicker.setText(R.string.dialog_kicker);
        tvTitle.setText(R.string.dialog_title_delete);
        tvMessage.setText("Voulez-vous vraiment supprimer « " + task.getTitle() + " » ?\n\nCette action est irréversible.");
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
                Toast.makeText(this, R.string.t_che_supprim_e_avec_succ_s, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, R.string.erreur_lors_de_la_suppression, Toast.LENGTH_SHORT).show();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        if (dialog.getWindow() != null) {
            int widthPx = (int) (getResources().getDisplayMetrics().density * 300);
            dialog.getWindow().setLayout(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void showStatusChangeDialog() {
        if (task == null) return;

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_select_status, null);
        MaterialButton btnTodo = dialogView.findViewById(R.id.btnStatusTodo);
        MaterialButton btnInProgress = dialogView.findViewById(R.id.btnStatusInProgress);
        MaterialButton btnDone = dialogView.findViewById(R.id.btnStatusDone);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnStatusCancel);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        View.OnClickListener listener = v -> {
            String newStatus;
            int id = v.getId();
            if (id == R.id.btnStatusTodo) {
                newStatus = "À faire";
            } else if (id == R.id.btnStatusInProgress) {
                newStatus = "En cours";
            } else {
                newStatus = "Terminée";
            }

            task.setStatus(newStatus);
            if (dbHelper.updateTask(task)) {
                updateStatusChip(newStatus);
                Toast.makeText(this, R.string.statut_mis_a_jour, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, R.string.erreur_lors_de_la_modification, Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
        };

        btnTodo.setOnClickListener(listener);
        btnInProgress.setOnClickListener(listener);
        btnDone.setOnClickListener(listener);
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        if (dialog.getWindow() != null) {
            int widthPx = (int) (getResources().getDisplayMetrics().density * 300);
            dialog.getWindow().setLayout(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}