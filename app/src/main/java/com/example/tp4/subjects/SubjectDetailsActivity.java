package com.example.tp4.subjects;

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
import com.example.tp4.model.Matiere;
import com.example.tp4.model.Task;
import com.example.tp4.tasks.AddTask;
import com.example.tp4.tasks.TaskAdapter;
import com.example.tp4.tasks.TaskDetailsActivity;
import com.example.tp4.util.BottomNavHelper;
import com.example.tp4.util.ToastUtils;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class SubjectDetailsActivity extends AppCompatActivity {

    TextView tvName, tvCode, tvTeacher, tvDescription;
    Button btnEdit, btnDelete;
    RecyclerView recyclerViewTasks;
    DatabaseHelper dbHelper;
    Matiere matiere;
    TaskAdapter taskAdapter;
    int userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_details);

        tvName = findViewById(R.id.tvDetailName);
        tvCode = findViewById(R.id.tvDetailCode);
        tvTeacher = findViewById(R.id.tvDetailTeacher);
        tvDescription = findViewById(R.id.tvDetailDescription);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        recyclerViewTasks = findViewById(R.id.recyclerViewLinkedTasks);
        Button btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);

        matiere = (Matiere) getIntent().getSerializableExtra("MATIERE");
        int extraMatId = getIntent().getIntExtra("MATIERE_ID", -1);

        if (matiere == null && extraMatId != -1) {
            matiere = dbHelper.getMatiereById(extraMatId);
        }

        if (matiere == null) {
            ToastUtils.showToast(this, R.string.erreur_matiere_introuvable);
            finish();
            return;
        }

        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            userId = matiere.getUserId();
        }
        if (userId == -1) {
            SessionManager sessionManager = new SessionManager(this);
            userId = sessionManager.getUserId();
        }

        BottomNavHelper.setup(this, userId, R.id.nav_home);

        tvName.setText(matiere.getNom());
        tvCode.setText(matiere.getCode());
        tvTeacher.setText(matiere.getEnseignant() != null ? matiere.getEnseignant() : getString(R.string.non_renseign));
        tvDescription.setText(matiere.getDescription() != null && !matiere.getDescription().isEmpty()
                ? matiere.getDescription() : getString(R.string.aucune_description));

        loadLinkedTasks();
        checkToastIntent();

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(SubjectDetailsActivity.this, AddSubjectActivity.class);
            intent.putExtra("USER_ID", userId);
            intent.putExtra("EDIT_MODE", true);
            intent.putExtra("MATIERE_ID", matiere.getId());
            intent.putExtra("MATIERE_NOM", matiere.getNom());
            intent.putExtra("MATIERE_CODE", matiere.getCode());
            intent.putExtra("MATIERE_ENSEIGNANT", matiere.getEnseignant());
            intent.putExtra("MATIERE_DESC", matiere.getDescription());
            intent.putExtra("ORIGIN", "SUBJECT_DETAILS");
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> showDeleteDialog());

        Button btnAddLinkedTask = findViewById(R.id.btnAddLinkedTask);
        if (btnAddLinkedTask != null) {
            btnAddLinkedTask.setOnClickListener(v -> {
                Intent intent = new Intent(SubjectDetailsActivity.this, AddTask.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("SUBJECT_ID", matiere.getId());
                intent.putExtra("MATIERE_ID", matiere.getId());
                intent.putExtra("ORIGIN", "SUBJECT_DETAILS");
                startActivity(intent);
            });
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        checkToastIntent();
        if (matiere != null) {
            loadLinkedTasks();
        }
    }

    private void checkToastIntent() {
        if (getIntent() != null && getIntent().hasExtra("TOAST_MESSAGE")) {
            String msg = getIntent().getStringExtra("TOAST_MESSAGE");
            getIntent().removeExtra("TOAST_MESSAGE");
            ToastUtils.showToast(this, msg);
        }
    }

    private void loadLinkedTasks() {
        List<Task> linkedTasks = dbHelper.getTasksBySubject(matiere.getId());

        if (linkedTasks != null && !linkedTasks.isEmpty()) {
            recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
            taskAdapter = new TaskAdapter(linkedTasks, task -> {
                Intent intent = new Intent(SubjectDetailsActivity.this, TaskDetailsActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("TASK_ID", task.getId());
                intent.putExtra("ORIGIN", "SUBJECT_DETAILS");
                startActivity(intent);
            });
            taskAdapter.setOnTaskLongClickListener(this::showDeleteTaskDialog);
            taskAdapter.setOnTaskStatusChangedListener((task, isCompleted) -> {
                dbHelper.updateTask(task);
                ToastUtils.showToast(SubjectDetailsActivity.this, isCompleted ? getString(R.string.status_done) : getString(R.string.status_todo));
            });
            recyclerViewTasks.setAdapter(taskAdapter);
            recyclerViewTasks.setVisibility(View.VISIBLE);
        } else {
            recyclerViewTasks.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (matiere != null) {
            Matiere refreshed = dbHelper.getMatiereById(matiere.getId());
            if (refreshed != null) {
                matiere = refreshed;
                tvName.setText(matiere.getNom());
                tvCode.setText(matiere.getCode());
                tvTeacher.setText(matiere.getEnseignant() != null ? matiere.getEnseignant() : getString(R.string.non_renseign));
                tvDescription.setText(matiere.getDescription() != null && !matiere.getDescription().isEmpty()
                        ? matiere.getDescription() : getString(R.string.aucune_description));
            }
            loadLinkedTasks();
        }
        checkToastIntent();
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
                loadLinkedTasks();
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

    private void showDeleteDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_confirm_action, null);
        TextView tvKicker = dialogView.findViewById(R.id.tvDialogKicker);
        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btnDialogConfirm);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnDialogCancel);

        tvKicker.setText(R.string.dialog_kicker);
        tvTitle.setText(R.string.dialog_title_delete);
        tvMessage.setText(getString(R.string.voulez_vous_vraiment_supprimer_matiere, matiere.getNom()) + "\n\n" + getString(R.string.action_irreversible));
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
            if (dbHelper.deleteMatiere(matiere.getId())) {
                ToastUtils.showToast(this, R.string.matiere_supprimee_avec_succes);
                finish();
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
}
