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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class SubjectDetailsActivity extends AppCompatActivity {

    TextView tvName, tvCode, tvTeacher, tvDescription;
    Button btnEdit, btnDelete;
    RecyclerView recyclerViewTasks;
    DatabaseHelper dbHelper;
    Matiere matiere;
    TaskAdapter taskAdapter;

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

        if (matiere != null) {
            tvName.setText(matiere.getNom());
            tvCode.setText(matiere.getCode() + "  ·  Semestre 1");
            tvTeacher.setText(matiere.getEnseignant() != null ? matiere.getEnseignant() : getString(R.string.non_renseign));
            tvDescription.setText(matiere.getDescription() != null && !matiere.getDescription().isEmpty()
                    ? matiere.getDescription() : getString(R.string.aucune_description));

            loadLinkedTasks();
        } else {
            Toast.makeText(this, "Erreur: Matière introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        int extraUserId = getIntent().getIntExtra("USER_ID", -1);
        if (extraUserId == -1 && matiere != null) {
            extraUserId = matiere.getUserId();
        }
        if (extraUserId == -1) {
            SessionManager sessionManager = new SessionManager(this);
            extraUserId = sessionManager.getUserId();
        }
        final int currentUserId = extraUserId;

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(SubjectDetailsActivity.this, AddSubjectActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            intent.putExtra("EDIT_MODE", true);
            intent.putExtra("MATIERE_ID", matiere.getId());
            intent.putExtra("MATIERE_NOM", matiere.getNom());
            intent.putExtra("MATIERE_CODE", matiere.getCode());
            intent.putExtra("MATIERE_ENSEIGNANT", matiere.getEnseignant());
            intent.putExtra("MATIERE_DESC", matiere.getDescription());
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> {
            showDeleteDialog();
        });

        Button btnAddLinkedTask = findViewById(R.id.btnAddLinkedTask);
        if (btnAddLinkedTask != null) {
            btnAddLinkedTask.setOnClickListener(v -> {
                Intent intent = new Intent(SubjectDetailsActivity.this, AddTask.class);
                intent.putExtra("USER_ID", currentUserId);
                intent.putExtra("SUBJECT_ID", matiere.getId());
                startActivity(intent);
            });
        }
    }

    private void loadLinkedTasks() {
        int userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1 && matiere != null) {
            userId = matiere.getUserId();
        }
        final int targetUserId = userId;

        // Fetch tasks specifically for this subject
        List<Task> linkedTasks = dbHelper.getTasksBySubject(matiere.getId());

        if (linkedTasks != null && !linkedTasks.isEmpty()) {
            recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
            taskAdapter = new TaskAdapter(linkedTasks, task -> {
                Intent intent = new Intent(SubjectDetailsActivity.this, TaskDetailsActivity.class);
                intent.putExtra("USER_ID", targetUserId);
                intent.putExtra("TASK_ID", task.getId());
                startActivity(intent);
            });
            taskAdapter.setOnTaskStatusChangedListener((task, isCompleted) -> {
                dbHelper.updateTask(task);
                Toast.makeText(SubjectDetailsActivity.this, isCompleted ? "Tâche marquée comme terminée" : "Tâche marquée comme à faire", Toast.LENGTH_SHORT).show();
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
        // Reload tasks in case they were added or edited
        if (matiere != null) {
            Matiere refreshed = dbHelper.getMatiereById(matiere.getId());
            if (refreshed != null) {
                matiere = refreshed;
                tvName.setText(matiere.getNom());
                tvCode.setText(matiere.getCode() + "  ·  Semestre 1");
                tvTeacher.setText(matiere.getEnseignant() != null ? matiere.getEnseignant() : getString(R.string.non_renseign));
                tvDescription.setText(matiere.getDescription() != null && !matiere.getDescription().isEmpty()
                        ? matiere.getDescription() : getString(R.string.aucune_description));
            }
            loadLinkedTasks();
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
        tvMessage.setText(getString(R.string.voulez_vous_vraiment_supprimer_matiere, matiere.getNom()) + "\n\nCette action est irréversible.");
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
                Toast.makeText(this, R.string.matiere_supprimee_avec_succes, Toast.LENGTH_SHORT).show();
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
}