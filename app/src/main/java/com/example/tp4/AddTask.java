package com.example.tp4;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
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
    private MaterialAutoCompleteTextView spinnerMatiere, spinnerPriority;
    private MaterialButton btnSaveTask;

    private DatabaseHelper dbHelper;
    private List<Matiere> matieres = new ArrayList<>();
    private int userId;
    private int selectedSubjectId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        dbHelper = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "Utilisateur non identifié", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etDueDate = findViewById(R.id.etDueDate);
        spinnerMatiere = findViewById(R.id.spinnerMatiere);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        btnSaveTask = findViewById(R.id.btnSaveTask);

        loadMatieres();

        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                new String[]{"Basse", "Moyenne", "Haute"});
        spinnerPriority.setAdapter(priorityAdapter);

        etDueDate.setOnClickListener(v -> showDatePicker());

        btnSaveTask.setOnClickListener(v -> saveTask());
    }

    private void loadMatieres() {
        matieres = dbHelper.getAllMatieresByUser(userId);

        if (matieres.isEmpty()) {
            Toast.makeText(this, "Aucune matière. Ajoutez-en d'abord.", Toast.LENGTH_LONG).show();
            btnSaveTask.setEnabled(false);
            return;
        }

        List<String> noms = new ArrayList<>();
        for (Matiere m : matieres) {
            noms.add(m.getNom());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                noms);
        spinnerMatiere.setAdapter(adapter);

        spinnerMatiere.setOnItemClickListener((parent, view, position, id) -> {
            selectedSubjectId = matieres.get(position).getId();
        });
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String date = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    etDueDate.setText(date);
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String dueDate = etDueDate.getText().toString().trim();
        String priority = spinnerPriority.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Le titre est obligatoire");
            return;
        }
        if (TextUtils.isEmpty(dueDate)) {
            etDueDate.setError("La date limite est obligatoire");
            return;
        }
        if (selectedSubjectId == -1) {
            Toast.makeText(this, "Choisissez une matière", Toast.LENGTH_SHORT).show();
            return;
        }

        Task task = new Task(
                0,
                title,
                description,
                dueDate,
                priority,
                "En cours",
                selectedSubjectId,
                userId

        );

        boolean ok = dbHelper.addTask(task);
        if (ok) {
            Toast.makeText(this, "Tâche enregistrée", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show();
        }
    }
}