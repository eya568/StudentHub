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

import com.example.tp4.R;
import com.example.tp4.model.Matiere;
import com.example.tp4.data.DatabaseHelper;
import com.example.tp4.data.SessionManager;
import com.example.tp4.util.BottomNavHelper;
import com.example.tp4.util.ToastUtils;
import com.example.tp4.util.ValidationUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class AddSubjectActivity extends AppCompatActivity {

    TextInputEditText etName, etTeacher, etDesc, etCode;
    Button btnAdd;
    DatabaseHelper dbHelper;
    int userId;
    boolean isEditMode = false;
    boolean isFromSubjectDetails = false;
    int matiereId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_subject);

        etName = findViewById(R.id.etSubjectName);
        etCode = findViewById(R.id.etSubjectCode);
        etTeacher = findViewById(R.id.etSubjectTeacher);
        etDesc = findViewById(R.id.etSubjectDesc);
        btnAdd = findViewById(R.id.btnAddSubject);
        Button btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        Button btnCancel = findViewById(R.id.btnCancel);
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> finish());
        }

        dbHelper = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            SessionManager sessionManager = new SessionManager(this);
            userId = sessionManager.getUserId();
        }
        BottomNavHelper.setup(this, userId, R.id.nav_home);
        isEditMode = getIntent().getBooleanExtra("EDIT_MODE", false);

        if (isEditMode) {
            Matiere passedMatiere = (Matiere) getIntent().getSerializableExtra("MATIERE");
            if (passedMatiere != null) {
                matiereId = passedMatiere.getId();
                etName.setText(passedMatiere.getNom());
                etCode.setText(passedMatiere.getCode());
                etTeacher.setText(passedMatiere.getEnseignant());
                etDesc.setText(passedMatiere.getDescription());
            } else {
                matiereId = getIntent().getIntExtra("MATIERE_ID", -1);
                if (matiereId == -1) {
                    matiereId = getIntent().getIntExtra(getString(R.string.matiere_id), -1);
                }

                String name = getIntent().getStringExtra("MATIERE_NOM");
                if (name == null) name = getIntent().getStringExtra(getString(R.string.matiere_nom));
                etName.setText(name);

                String code = getIntent().getStringExtra("MATIERE_CODE");
                if (code == null) code = getIntent().getStringExtra(getString(R.string.matiere_code));
                etCode.setText(code);

                String teacher = getIntent().getStringExtra("MATIERE_ENSEIGNANT");
                if (teacher == null) teacher = getIntent().getStringExtra(getString(R.string.matiere_enseignant));
                etTeacher.setText(teacher);

                String desc = getIntent().getStringExtra("MATIERE_DESC");
                if (desc == null) desc = getIntent().getStringExtra(getString(R.string.matiere_desc));
                etDesc.setText(desc);
            }
            btnAdd.setText(R.string.modifier);
        } else {
            btnAdd.setText(R.string.ajouter_la_matiere);
        }

        btnAdd.setOnClickListener(v -> {
            validerEtEnregistrer();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (userId != -1) {
            BottomNavHelper.setup(this, userId, R.id.nav_home);
        }
    }

    private void validerEtEnregistrer() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String code = etCode.getText() != null ? etCode.getText().toString().trim().toUpperCase() : "";
        String teacher = etTeacher.getText() != null ? etTeacher.getText().toString().trim() : "";
        String desc = etDesc.getText() != null ? etDesc.getText().toString().trim() : "";

        if (ValidationUtils.checkRequiredField(etName, getString(R.string.veuillez_saisir_le_nom_de_la_mati_re), this)) return;
        if (ValidationUtils.checkRequiredField(etCode, getString(R.string.veuillez_saisir_le_code_de_la_mati_re), this)) return;
        if (!ValidationUtils.isTextLengthValid(etName, 50, this)) return;
        if (!ValidationUtils.isTextLengthValid(etCode, 20, this)) return;
        if (!ValidationUtils.isTextLengthValid(etTeacher, 50, this)) return;
        if (!ValidationUtils.isTextLengthValid(etDesc, 300, this)) return;

        if (isEditMode) {
            Matiere updatedMatiere = new Matiere(matiereId, userId, name, code, teacher, desc);
            showModifyConfirmationDialog(() -> {
                boolean success = dbHelper.updateMatiere(updatedMatiere);

                if (success) {
                    Intent intent;
                    if (isFromSubjectDetails) {
                        intent = new Intent(AddSubjectActivity.this, SubjectDetailsActivity.class);
                        intent.putExtra("MATIERE_ID", matiereId);
                    } else {
                        intent = new Intent(AddSubjectActivity.this, SubjectsActivity.class);
                    }
                    intent.putExtra("USER_ID", userId);
                    intent.putExtra("TOAST_MESSAGE", getString(R.string.matiere_modifiee_avec_succes));
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                } else {
                    ToastUtils.showToast(this, R.string.erreur_lors_de_la_modification);
                }
            });
        } else {
            Matiere newMatiere = new Matiere(userId, name, code, teacher, desc);
            boolean success = dbHelper.addMatiere(newMatiere);

            if (success) {
                Intent intent = new Intent(AddSubjectActivity.this, SubjectsActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("TOAST_MESSAGE", getString(R.string.mati_re_ajout_e_avec_succ_s));
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            } else {
                ToastUtils.showToast(this, R.string.erreur_lors_de_l_ajout);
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
