package com.example.tp4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class AddSubjectActivity extends AppCompatActivity {

    TextInputEditText etName, etTeacher, etDesc, etCode;
    Button btnAdd;
    DatabaseHelper dbHelper;
    int userId;
    boolean isEditMode = false;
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

        isEditMode = getIntent().getBooleanExtra("EDIT_MODE", false);

        if (isEditMode) {
            matiereId = getIntent().getIntExtra(getString(R.string.matiere_id), -1);
            etName.setText(getIntent().getStringExtra(getString(R.string.matiere_nom)));
            etCode.setText(getIntent().getStringExtra(getString(R.string.matiere_code)));
            etTeacher.setText(getIntent().getStringExtra(getString(R.string.matiere_enseignant)));
            etDesc.setText(getIntent().getStringExtra(getString(R.string.matiere_desc)));
            btnAdd.setText(R.string.modifier);
        } else {
            btnAdd.setText(R.string.ajouter_la_matiere);
        }

        btnAdd.setOnClickListener(v -> {
            if (validerEtEnregistrer()) {
                finish();
            }
        });
    }

    private boolean validerEtEnregistrer() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String code = etCode.getText() != null ? etCode.getText().toString().trim() : "";
        String teacher = etTeacher.getText() != null ? etTeacher.getText().toString().trim() : "";
        String desc = etDesc.getText() != null ? etDesc.getText().toString().trim() : "";

        if (ValidationUtils.checkRequiredField(etName, getString(R.string.veuillez_saisir_le_nom_de_la_mati_re), this)) return false;
        if (ValidationUtils.checkRequiredField(etCode, getString(R.string.veuillez_saisir_le_code_de_la_mati_re), this)) return false;

        boolean success;

        if (isEditMode) {
            Matiere updatedMatiere = new Matiere(matiereId, userId, name, code, teacher, desc);
            success = dbHelper.updateMatiere(updatedMatiere);

            if (success) {
                Toast.makeText(this, R.string.matiere_modifiee_avec_succes, Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(AddSubjectActivity.this, SubjectsActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else {
                Toast.makeText(this, R.string.erreur_lors_de_la_modification, Toast.LENGTH_SHORT).show();
                return false;
            }

        } else {
            Matiere newMatiere = new Matiere(userId, name, code, teacher, desc);
            success = dbHelper.addMatiere(newMatiere);

            if (success) {
                Toast.makeText(this, R.string.mati_re_ajout_e_avec_succ_s, Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(AddSubjectActivity.this, SubjectsActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else {
                Toast.makeText(this, R.string.erreur_lors_de_l_ajout, Toast.LENGTH_SHORT).show();
                return false;
            }
        }
    }
}