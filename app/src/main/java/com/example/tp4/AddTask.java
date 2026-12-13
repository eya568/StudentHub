package com.example.tp4;

import android.content.Intent;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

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
        } else {
            if (tvTitleHeader != null) tvTitleHeader.setText(R.string.nouvelle_t_che);
            btnSaveTask.setText(R.string.enregistrer);
        }

        etDueDate.setOnClickListener(v -> showDatePicker());

        btnSaveTask.setOnClickListener(v -> saveTask());
        BottomNavHelper.setup(this, userId, R.id.nav_home);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        int subjectIdFromIntent = getIntent().getIntExtra("SUBJECT_ID", -1);
        if (subjectIdFromIntent == -1) {
            subjectIdFromIntent = getIntent().getIntExtra("MATIERE_ID", -1);
        }
        String origin = getIntent().getStringExtra("ORIGIN");
        isFromSubjectDetails = "SUBJECT_DETAILS".equals(origin) || (subjectIdFromIntent != -1 && !isEditMode);
        if (isFromSubjectDetails) {
            lockedSubjectId = subjectIdFromIntent;
        }
        userId = getIntent().getIntExtra("USER_ID", userId);
        loadMatieres();
    }

    private void setupSegmentedControls() {
        btnPrioNormale.setOnClickListener(v -> {
            selectedPriority = "Normale";
            updatePriorityUI();
        });
        if (btnPrioMoyenne != null) {
            btnPrioMoyenne.setOnClickListener(v -> {
                selectedPriority = "Moyenne";
                updatePriorityUI();
            });
        }
        btnPrioElevee.setOnClickListener(v -> {
            selectedPriority = "Élevée";
            updatePriorityUI();
        });

        btnStatutAFaire.setOnClickListener(v -> {
            selectedStatus = "À faire";
            updateStatusUI();
        });
        btnStatutEnCours.setOnClickListener(v -> {
            selectedStatus = "En cours";
            updateStatusUI();
        });
        btnStatutTerminee.setOnClickListener(v -> {
            selectedStatus = "Terminée";
            updateStatusUI();
        });
    }

    private void updatePriorityUI() {
        int activeColor = ContextCompat.getColor(this, R.color.segment_text_active);
        int inactiveColor = ContextCompat.getColor(this, R.color.segment_text_inactive);
        int activeBg = R.drawable.bg_segment_active;

        btnPrioNormale.setBackground(null);
        btnPrioNormale.setTextColor(inactiveColor);
        if (btnPrioMoyenne != null) {
            btnPrioMoyenne.setBackground(null);
            btnPrioMoyenne.setTextColor(inactiveColor);
        }
        btnPrioElevee.setBackground(null);
        btnPrioElevee.setTextColor(inactiveColor);

        if ("Moyenne".equalsIgnoreCase(selectedPriority) || "Medium".equalsIgnoreCase(selectedPriority)) {
            if (btnPrioMoyenne != null) {
                btnPrioMoyenne.setBackgroundResource(activeBg);
                btnPrioMoyenne.setTextColor(activeColor);
            }
        } else if ("Élevée".equalsIgnoreCase(selectedPriority) || "High".equalsIgnoreCase(selectedPriority)) {
            btnPrioElevee.setBackgroundResource(activeBg);
            btnPrioElevee.setTextColor(activeColor);
        } else {
            btnPrioNormale.setBackgroundResource(activeBg);
            btnPrioNormale.setTextColor(activeColor);
        }
    }

    private void updateStatusUI() {
        int activeColor = ContextCompat.getColor(this, R.color.segment_text_active);
        int inactiveColor = ContextCompat.getColor(this, R.color.segment_text_inactive);
        int activeBg = R.drawable.bg_segment_active;

        btnStatutAFaire.setBackground(null);
        btnStatutAFaire.setTextColor(inactiveColor);
        btnStatutEnCours.setBackground(null);
        btnStatutEnCours.setTextColor(inactiveColor);
        btnStatutTerminee.setBackground(null);
        btnStatutTerminee.setTextColor(inactiveColor);

        if ("À faire".equals(selectedStatus)) {
            btnStatutAFaire.setBackgroundResource(activeBg);
            btnStatutAFaire.setTextColor(activeColor);
        } else if ("En cours".equals(selectedStatus)) {
            btnStatutEnCours.setBackgroundResource(activeBg);
            btnStatutEnCours.setTextColor(activeColor);
        } else if ("Terminée".equals(selectedStatus)) {
            btnStatutTerminee.setBackgroundResource(activeBg);
            btnStatutTerminee.setTextColor(activeColor);
        }
    }

    private void loadMatieres() {
        matieres = dbHelper.getAllMatieresByUser(userId);

        if (matieres.isEmpty()) {
            Toast.makeText(this, R.string.aucune_matiere_ajoutez_en_d_abord, Toast.LENGTH_LONG).show();
            btnSaveTask.setEnabled(false);
            return;
        }

        if (isFromSubjectDetails && lockedSubjectId != -1) {
            selectedSubjectId = lockedSubjectId;
            String lockedName = "";
            for (Matiere m : matieres) {
                if (m.getId() == lockedSubjectId) {
                    lockedName = m.getNom();
                    break;
                }
            }
            spinnerMatiere.setAdapter(null);
            spinnerMatiere.setText(lockedName, false);
            spinnerMatiere.setEnabled(true);
            spinnerMatiere.setInputType(0);
            spinnerMatiere.setFocusable(false);
            spinnerMatiere.setFocusableInTouchMode(false);
            spinnerMatiere.setClickable(false);
            spinnerMatiere.setLongClickable(false);
            spinnerMatiere.setKeyListener(null);
            spinnerMatiere.setTextColor(ContextCompat.getColor(this, R.color.primary_brown));
            if (tilMatiere != null) {
                tilMatiere.setEnabled(true);
                tilMatiere.setEndIconMode(TextInputLayout.END_ICON_NONE);
            }
        } else {
            List<String> noms = new ArrayList<>();
            for (Matiere m : matieres) {
                noms.add(m.getNom());
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.item_dropdown, noms);
            spinnerMatiere.setAdapter(adapter);
            spinnerMatiere.setEnabled(true);

            spinnerMatiere.setOnItemClickListener((parent, view, position, id) -> {
                selectedSubjectId = matieres.get(position).getId();
                ValidationUtils.clearErrorOnField(spinnerMatiere);
            });

            int preselectedSubjectId = getIntent().getIntExtra("SUBJECT_ID", -1);
            if (preselectedSubjectId == -1) {
                preselectedSubjectId = getIntent().getIntExtra("MATIERE_ID", -1);
            }

            if (preselectedSubjectId != -1) {
                for (Matiere m : matieres) {
                    if (m.getId() == preselectedSubjectId) {
                        selectedSubjectId = m.getId();
                        spinnerMatiere.setText(m.getNom(), false);
                        break;
                    }
                }
            }
        }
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
            ToastUtils.showToast(this, R.string.choisissez_une_mati_re);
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

        Task task = new Task(
                isEditMode ? taskId : 0,
                title,
                description,
                dueDate,
                selectedPriority,
                selectedStatus, 
                selectedSubjectId,
                userId
        );

        if (isEditMode) {
            showModifyConfirmationDialog(() -> {
                boolean ok = dbHelper.updateTask(task);
                if (ok) {
                    redirectAfterSave(getString(R.string.la_t_che_a_t_modifi_e_avec_succ_s));
                } else {
                    ToastUtils.showToast(this, R.string.erreur_lors_de_la_modification);
                }
            });
        } else {
            boolean ok = dbHelper.addTask(task);
            if (ok) {
                redirectAfterSave(getString(R.string.t_che_enregistr_e));
            } else {
                ToastUtils.showToast(this, R.string.erreur_lors_de_l_enregistrement);
            }
        }
    }

    private void redirectAfterSave(String toastMsg) {
        Intent intent;
        if (isFromSubjectDetails && lockedSubjectId != -1) {
            Matiere subject = dbHelper.getMatiereById(lockedSubjectId);
            intent = new Intent(AddTask.this, SubjectDetailsActivity.class);
            if (subject != null) {
                intent.putExtra("MATIERE", subject);
            }
            intent.putExtra("MATIERE_ID", lockedSubjectId);
            intent.putExtra("USER_ID", userId);
        } else {
            intent = new Intent(AddTask.this, TasksActivity.class);
            intent.putExtra("USER_ID", userId);
        }
        intent.putExtra("TOAST_MESSAGE", toastMsg);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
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
