package com.example.tp4.tasks;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.tp4.R;
import com.example.tp4.model.User;
import com.example.tp4.model.Task;
import com.example.tp4.model.Matiere;
import com.example.tp4.data.DatabaseHelper;
import com.example.tp4.data.SessionManager;
import com.example.tp4.util.BottomNavHelper;
import com.example.tp4.util.ToastUtils;
import com.example.tp4.util.ValidationUtils;
import com.example.tp4.subjects.SubjectDetailsActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddTask extends AppCompatActivity {

    private TextInputEditText etTitle, etDescription, etDueDate;
    private MaterialAutoCompleteTextView spinnerMatiere;
    private TextInputLayout tilMatiere;

    // Segmented Controls
    private TextView btnPrioNormale, btnPrioMoyenne, btnPrioElevee;
    private TextView btnStatutAFaire, btnStatutEnCours, btnStatutTerminee;

    private MaterialButton btnSaveTask;

    private DatabaseHelper dbHelper;
    private List<Matiere> matieres = new ArrayList<>();
    private int userId;
    private int selectedSubjectId = -1;
    private int lockedSubjectId = -1;
    private boolean isFromSubjectDetails = false;
    private boolean isEditMode = false;
    private int taskId = -1;
    private Task existingTask = null;

    // State variables Default
    private String selectedPriority = "Normale"; 
    private String selectedStatus = "À faire";    

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        dbHelper = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            ToastUtils.showToast(this, R.string.utilisateur_non_identifi);
            finish();
            return;
        }

        isEditMode = getIntent().getBooleanExtra("EDIT_MODE", false);
        taskId = getIntent().getIntExtra("TASK_ID", -1);

        int subjectIdFromIntent = getIntent().getIntExtra("SUBJECT_ID", -1);
        if (subjectIdFromIntent == -1) {
            subjectIdFromIntent = getIntent().getIntExtra("MATIERE_ID", -1);
        }
        String origin = getIntent().getStringExtra("ORIGIN");
        isFromSubjectDetails = "SUBJECT_DETAILS".equals(origin) || (subjectIdFromIntent != -1 && !isEditMode);
        if (isFromSubjectDetails) {
            lockedSubjectId = subjectIdFromIntent;
        }

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etDueDate = findViewById(R.id.etDueDate);
        spinnerMatiere = findViewById(R.id.spinnerMatiere);
        tilMatiere = findViewById(R.id.tilMatiere);
        btnSaveTask = findViewById(R.id.btnSaveTask);
        Button btnBack = findViewById(R.id.btnBack);
        TextView tvTitleHeader = findViewById(R.id.tvAddTaskTitle);

        btnPrioNormale = findViewById(R.id.btnPrioNormale);
        btnPrioMoyenne = findViewById(R.id.btnPrioMoyenne);
        btnPrioElevee = findViewById(R.id.btnPrioElevee);
        btnStatutAFaire = findViewById(R.id.btnStatutAFaire);
        btnStatutEnCours = findViewById(R.id.btnStatutEnCours);
        btnStatutTerminee = findViewById(R.id.btnStatutTerminee);

        btnBack.setOnClickListener(v -> finish());

        loadMatieres();
        setupSegmentedControls();

        if (isEditMode && taskId != -1) {
            existingTask = dbHelper.getTaskById(taskId);
            if (existingTask != null) {
                if (tvTitleHeader != null) tvTitleHeader.setText(R.string.modifier_la_t_che);
                etTitle.setText(existingTask.getTitle());
                etDescription.setText(existingTask.getDescription());
                etDueDate.setText(existingTask.getDueDate());

                selectedPriority = existingTask.getPriority();
                updatePriorityUI();

                selectedStatus = existingTask.getStatus();
                updateStatusUI();

                selectedSubjectId = existingTask.getSubjectId();
                for (Matiere m : matieres) {
                    if (m.getId() == selectedSubjectId) {
                        spinnerMatiere.setText(m.getNom(), false);
                        break;
                    }
                }
                btnSaveTask.setText(R.string.modifier);
            }
        } else if (isFromSubjectDetails && lockedSubjectId != -1) {
            selectedSubjectId = lockedSubjectId;
            for (Matiere m : matieres) {
                if (m.getId() == lockedSubjectId) {
                    spinnerMatiere.setText(m.getNom(), false);
                    break;
                }
            }
            if (tilMatiere != null) {
                tilMatiere.setVisibility(View.VISIBLE);
            }
            if (spinnerMatiere != null) {
                spinnerMatiere.setEnabled(false);
                spinnerMatiere.setFocusable(false);
                spinnerMatiere.setClickable(false);
            }
        }

        if (etDueDate != null) {
            etDueDate.setOnClickListener(v -> showDatePicker());
        }

        if (btnSaveTask != null) {
            btnSaveTask.setOnClickListener(v -> saveTask());
        }

        BottomNavHelper.setup(this, userId, R.id.nav_home);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (userId != -1) {
            BottomNavHelper.setup(this, userId, R.id.nav_home);
        }
    }

    private void loadMatieres() {
        matieres = dbHelper.getAllMatieresByUser(userId);
        if (matieres == null) matieres = new ArrayList<>();

        List<String> names = new ArrayList<>();
        for (Matiere m : matieres) {
            names.add(m.getNom());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names);
        if (spinnerMatiere != null) {
            spinnerMatiere.setAdapter(adapter);
            spinnerMatiere.setOnItemClickListener((parent, view, position, id) -> {
                String selectedName = (String) parent.getItemAtPosition(position);
                for (Matiere m : matieres) {
                    if (m.getNom().equals(selectedName)) {
                        selectedSubjectId = m.getId();
                        break;
                    }
                }
                ValidationUtils.clearErrorOnField(spinnerMatiere);
            });
        }
    }

    private void setupSegmentedControls() {
        if (btnPrioNormale != null) {
            btnPrioNormale.setOnClickListener(v -> {
                selectedPriority = getString(R.string.normale);
                updatePriorityUI();
            });
        }
        if (btnPrioMoyenne != null) {
            btnPrioMoyenne.setOnClickListener(v -> {
                selectedPriority = getString(R.string.priority_medium);
                updatePriorityUI();
            });
        }
        if (btnPrioElevee != null) {
            btnPrioElevee.setOnClickListener(v -> {
                selectedPriority = getString(R.string.priority_high);
                updatePriorityUI();
            });
        }

        if (btnStatutAFaire != null) {
            btnStatutAFaire.setOnClickListener(v -> {
                selectedStatus = getString(R.string.status_todo);
                updateStatusUI();
            });
        }
        if (btnStatutEnCours != null) {
            btnStatutEnCours.setOnClickListener(v -> {
                selectedStatus = getString(R.string.status_in_progress);
                updateStatusUI();
            });
        }
        if (btnStatutTerminee != null) {
            btnStatutTerminee.setOnClickListener(v -> {
                selectedStatus = getString(R.string.status_done);
                updateStatusUI();
            });
        }
    }

    private void updatePriorityUI() {
        setSegmentActive(btnPrioNormale, selectedPriority.equals(getString(R.string.normale)));
        setSegmentActive(btnPrioMoyenne, selectedPriority.equals(getString(R.string.priority_medium)));
        setSegmentActive(btnPrioElevee, selectedPriority.equals(getString(R.string.priority_high)));
    }

    private void updateStatusUI() {
        setSegmentActive(btnStatutAFaire, selectedStatus.equals(getString(R.string.status_todo)));
        setSegmentActive(btnStatutEnCours, selectedStatus.equals(getString(R.string.status_in_progress)));
        setSegmentActive(btnStatutTerminee, selectedStatus.equals(getString(R.string.status_done)));
    }

    private void setSegmentActive(TextView view, boolean active) {
        if (view == null) return;
        if (active) {
            view.setBackgroundResource(R.drawable.bg_segment_active);
            view.setTextColor(ContextCompat.getColor(this, R.color.segment_text_active));
        } else {
            view.setBackgroundColor(Color.TRANSPARENT);
            view.setTextColor(ContextCompat.getColor(this, R.color.segment_text_inactive));
        }
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String date = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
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

        if (TextUtils.isEmpty(title)) {
            ValidationUtils.setErrorOnField(etTitle, getString(R.string.le_titre_est_obligatoire));
            etTitle.requestFocus();
            return;
        } else {
            ValidationUtils.clearErrorOnField(etTitle);
        }

        if (isFromSubjectDetails && lockedSubjectId != -1) {
            selectedSubjectId = lockedSubjectId;
        }

        if (selectedSubjectId == -1) {
            ValidationUtils.setErrorOnField(spinnerMatiere, getString(R.string.choisissez_une_mati_re));
            spinnerMatiere.requestFocus();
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

        if (!ValidationUtils.isTextLengthValid(etTitle, 50, this)) return;
        if (!ValidationUtils.isTextLengthValid(etDescription, 300, this)) return;

        if (isEditMode && existingTask != null) {
            existingTask.setTitle(title);
            existingTask.setDescription(description);
            existingTask.setDueDate(dueDate);
            existingTask.setPriority(selectedPriority);
            existingTask.setStatus(selectedStatus);
            existingTask.setSubjectId(selectedSubjectId);

            showModifyConfirmationDialog(() -> {
                boolean ok = dbHelper.updateTask(existingTask);
                if (ok) {
                    Intent intent;
                    if (isFromSubjectDetails) {
                        intent = new Intent(AddTask.this, SubjectDetailsActivity.class);
                        intent.putExtra("MATIERE_ID", selectedSubjectId);
                    } else {
                        intent = new Intent(AddTask.this, TasksActivity.class);
                    }
                    intent.putExtra("USER_ID", userId);
                    intent.putExtra("TOAST_MESSAGE", getString(R.string.la_t_che_a_t_modifi_e_avec_succ_s));
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                } else {
                    ToastUtils.showToast(AddTask.this, R.string.erreur_lors_de_la_modification);
                }
            });
        } else {
            Task newTask = new Task(0, title, description, dueDate, selectedPriority, selectedStatus, selectedSubjectId, userId);
            boolean ok = dbHelper.addTask(newTask);
            if (ok) {
                Intent intent;
                if (isFromSubjectDetails) {
                    intent = new Intent(AddTask.this, SubjectDetailsActivity.class);
                    intent.putExtra("MATIERE_ID", selectedSubjectId);
                } else {
                    intent = new Intent(AddTask.this, TasksActivity.class);
                }
                intent.putExtra("USER_ID", userId);
                intent.putExtra("TOAST_MESSAGE", getString(R.string.t_che_enregistr_e));
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            } else {
                ToastUtils.showToast(AddTask.this, R.string.erreur_lors_de_l_enregistrement);
            }
        }
    }

    private void showModifyConfirmationDialog(Runnable onConfirm) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_confirm_action, null);
        TextView tvKicker = dialogView.findViewById(R.id.tvDialogKicker);
        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btnDialogConfirm);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnDialogCancel);

        tvKicker.setText(R.string.dialog_kicker);
        tvTitle.setText(R.string.dialog_title_modify);
        tvMessage.setText(R.string.dialog_message_modify);
        btnConfirm.setText(R.string.btn_oui);
        btnCancel.setText(R.string.btn_non);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnConfirm.setOnClickListener(v -> {
            dialog.dismiss();
            onConfirm.run();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        if (dialog.getWindow() != null) {
            int widthPx = (int) (getResources().getDisplayMetrics().density * 300);
            dialog.getWindow().setLayout(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}
