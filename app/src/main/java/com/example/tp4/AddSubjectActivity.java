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
        btnBack.setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("USER_ID", -1);

        isEditMode = getIntent().getBooleanExtra("EDIT_MODE", false);

        if (isEditMode) {
            matiereId = getIntent().getIntExtra("MATIERE_ID", -1);
            etName.setText(getIntent().getStringExtra("MATIERE_NOM"));
            etCode.setText(getIntent().getStringExtra("MATIERE_CODE"));
            etTeacher.setText(getIntent().getStringExtra("MATIERE_ENSEIGNANT"));
            etDesc.setText(getIntent().getStringExtra("MATIERE_DESC"));
            btnAdd.setText("MODIFIER");
        } else {
            btnAdd.setText("AJOUTER");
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

        if (ValidationUtils.checkRequiredField(etName, "Veuillez saisir le nom de la matière.", this)) return false;
        if (ValidationUtils.checkRequiredField(etCode, "Veuillez saisir le code de la matière.", this)) return false;

        boolean success;

        if (isEditMode) {
            Matiere updatedMatiere = new Matiere(matiereId, userId, name, code, teacher, desc);
            success = dbHelper.updateMatiere(updatedMatiere);

            if (success) {
                Toast.makeText(this, "Matière modifiée avec succès.", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(AddSubjectActivity.this, SubjectsActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else {
                Toast.makeText(this, "Erreur lors de la modification.", Toast.LENGTH_SHORT).show();
                return false;
            }

        } else {
            Matiere newMatiere = new Matiere(userId, name, code, teacher, desc);
            success = dbHelper.addMatiere(newMatiere);

            if (success) {
                Toast.makeText(this, "Matière ajoutée avec succès.", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(AddSubjectActivity.this, SubjectsActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
                return true;
            } else {
                Toast.makeText(this, "Erreur lors de l'ajout.", Toast.LENGTH_SHORT).show();
                return false;
            }
        }
    }
}