package com.example.tp4;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

public class AddSubjectActivity extends AppCompatActivity {

    TextInputEditText etName, etTeacher, etDesc, etCode;
    Button btnAdd;
    DatabaseHelper dbHelper;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_subject);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etName = findViewById(R.id.etSubjectName);
        etCode = findViewById(R.id.etSubjectCode);
        etTeacher = findViewById(R.id.etSubjectTeacher);
        etDesc = findViewById(R.id.etSubjectDesc);
        btnAdd = findViewById(R.id.btnAddSubject);

        dbHelper = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("USER_ID", -1);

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

        if (ValidationUtils.checkRequiredField(etName, "Veuillez saisir le nom de la matière.", this)) {
            return false;
        }

        if (ValidationUtils.checkRequiredField(etCode, "Veuillez saisir le code de la matière.", this)) {
            return false;
        }

        Matiere newMatiere = new Matiere(userId, name, code, teacher, desc);
        boolean success = dbHelper.addMatiere(newMatiere);

        if (success) {
            Toast.makeText(this, "Matière ajoutée avec succès.", Toast.LENGTH_SHORT).show();
            return true;
        } else {
            Toast.makeText(this, "Erreur lors de l'ajout.", Toast.LENGTH_SHORT).show();
            return false;
        }
    }
}