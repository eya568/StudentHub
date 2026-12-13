package com.example.tp4;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AddTask extends AppCompatActivity {

    private TextInputEditText etTitle, etDescription, etDueDate;
    private MaterialAutoCompleteTextView spinnerMatiere, spinnerPriority, spinnerStatus;
    private MaterialButton btnSaveTask;

    private DatabaseHelper dbHelper;
    private List<Matiere> matieres = new ArrayList<>();
    private int userId;
    private int selectedSubjectId = -1;
    private boolean isEditMode = false;
    private int taskId = -1;
    private Task existingTask = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        dbHelper = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, R.string.utilisateur_non_identifi, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        isEditMode = getIntent().getBooleanExtra("EDIT_MODE", false);
        taskId = getIntent().getIntExtra("TASK_ID", -1);

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etDueDate = findViewById(R.id.etDueDate);
        spinnerMatiere = findViewById(R.id.spinnerMatiere);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnSaveTask = findViewById(R.id.btnSaveTask);
        Button btnBack = findViewById(R.id.btnBack);
        TextView tvTitleHeader = findViewById(R.id.tvAddTaskTitle);
        btnBack.setOnClickListener(v -> finish());

        loadMatieres();

        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(
                this,
                R.layout.item_dropdown,
                new String[]{
                        getString(R.string.priority_low),
                        getString(R.string.priority_medium),
                        getString(R.string.priority_high)
                });
        spinnerPriority.setAdapter(priorityAdapter);
        spinnerPriority.setOnItemClickListener((parent, view, position, id) -> {
            ValidationUtils.clearErrorOnField(spinnerPriority);
        });

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                R.layout.item_dropdown,
                new String[]{getString(R.string.a_faire), getString(R.string.en_cours), getString(R.string.termine)});
        spinnerStatus.setAdapter(statusAdapter);
        spinnerStatus.setOnItemClickListener((parent, view, position, id) -> {
            ValidationUtils.clearErrorOnField(spinnerStatus);
        });

        if (isEditMode && taskId != -1) {
            existingTask = dbHelper.getTaskById(taskId);
            if (existingTask != null) {
                if (tvTitleHeader != null) tvTitleHeader.setText(R.string.modifier_la_t_che);
                etTitle.setText(existingTask.getTitle());
                etDescription.setText(existingTask.getDescription());
                etDueDate.setText(existingTask.getDueDate());
                spinnerPriority.setText(existingTask.getPriority() != null ? ValidationUtils.getLocalizedPriority(this, existingTask.getPriority()) : getString(R.string.priority_medium), false);
                spinnerStatus.setText(existingTask.getStatus() != null ? ValidationUtils.getLocalizedStatus(this, existingTask.getStatus()) : getString(R.string.en_cours), false);
                selectedSubjectId = existingTask.getSubjectId();
                for (Matiere m : matieres) {
                    if (m.getId() == selectedSubjectId) {
                        spinnerMatiere.setText(m.getNom(), false);
                        break;
                    }
                }
                btnSaveTask.setText(R.string.modifier);
            }
        } else {
            if (tvTitleHeader != null) tvTitleHeader.setText(R.string.nouvelle_t_che);
            spinnerStatus.setText(getString(R.string.a_faire), false);
            btnSaveTask.setText(R.string.enregistrer);
        }

        etDueDate.setOnClickListener(v -> showDatePicker());

        btnSaveTask.setOnClickListener(v -> saveTask());
    }

    private void loadMatieres() {
        matieres = dbHelper.getAllMatieresByUser(userId);

        if (matieres.isEmpty()) {
            Toast.makeText(this, R.string.aucune_matiere_ajoutez_en_d_abord, Toast.LENGTH_LONG).show();
            btnSaveTask.setEnabled(false);
            return;
        }

        List<String> noms = new ArrayList<>();
        for (Matiere m : matieres) {
            noms.add(m.getNom());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.item_dropdown,
                noms);
        spinnerMatiere.setAdapter(adapter);

        spinnerMatiere.setOnItemClickListener((parent, view, position, id) -> {
            selectedSubjectId = matieres.get(position).getId();
            ValidationUtils.clearErrorOnField(spinnerMatiere);
        });
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String date = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    etDueDate.setText(date);
                    ValidationUtils.clearErrorOnField(etDueDate);
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void saveTask() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        String dueDate = etDueDate.getText() != null ? etDueDate.getText().toString().trim() : "";
        String priority = spinnerPriority.getText() != null ? spinnerPriority.getText().toString().trim() : "";

        if (TextUtils.isEmpty(title)) {
            ValidationUtils.setErrorOnField(etTitle, getString(R.string.le_titre_est_obligatoire));
            etTitle.requestFocus();
            return;
        } else {
            ValidationUtils.clearErrorOnField(etTitle);
        }

        if (selectedSubjectId == -1) {
            ValidationUtils.setErrorOnField(spinnerMatiere, getString(R.string.choisissez_une_mati_re));
            spinnerMatiere.requestFocus();
            Toast.makeText(this, R.string.choisissez_une_mati_re, Toast.LENGTH_SHORT).show();
            return;
        } else {
            ValidationUtils.clearErrorOnField(spinnerMatiere);
        }

        if (TextUtils.isEmpty(dueDate)) {
            ValidationUtils.setErrorOnField(etDueDate, getString(R.string.la_date_limite_est_obligatoire));
            etDueDate.requestFocus();
            return;
        } else {
            ValidationUtils.clearErrorOnField(etDueDate);
        }

        if (TextUtils.isEmpty(priority)) {
            ValidationUtils.setErrorOnField(spinnerPriority, getString(R.string.la_priorite_est_obligatoire));
            spinnerPriority.requestFocus();
            Toast.makeText(this, R.string.la_priorite_est_obligatoire, Toast.LENGTH_SHORT).show();
            return;
        } else {
            ValidationUtils.clearErrorOnField(spinnerPriority);
        }

        String status = spinnerStatus.getText() != null ? spinnerStatus.getText().toString().trim() : "";
        if (TextUtils.isEmpty(status)) {
            status = getString(R.string.a_faire);
        }

        Task task = new Task(
                isEditMode ? taskId : 0,
                title,
                description,
                dueDate,
                priority,
                status,
                selectedSubjectId,
                userId
        );

        boolean ok;
        if (isEditMode) {
            ok = dbHelper.updateTask(task);
            if (ok) {
                Toast.makeText(this, R.string.la_t_che_a_t_modifi_e_avec_succ_s, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, R.string.erreur_lors_de_la_modification, Toast.LENGTH_SHORT).show();
            }
        } else {
            ok = dbHelper.addTask(task);
            if (ok) {
                Toast.makeText(this, R.string.t_che_enregistr_e, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, R.string.erreur_lors_de_l_enregistrement, Toast.LENGTH_SHORT).show();
            }
        }
    }
}