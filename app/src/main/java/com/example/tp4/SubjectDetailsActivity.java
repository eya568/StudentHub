
package com.example.tp4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class SubjectDetailsActivity extends AppCompatActivity {

    TextView tvName, tvCode, tvTeacher, tvDescription;
    Button btnEdit, btnDelete;
    DatabaseHelper dbHelper;
    Matiere matiere;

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
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);

        matiere = (Matiere) getIntent().getSerializableExtra("MATIERE");

        if (matiere != null) {
            tvName.setText(matiere.getNom());
            tvCode.setText(matiere.getCode());
            tvTeacher.setText(matiere.getEnseignant() != null ? matiere.getEnseignant() : getString(R.string.non_renseign));
            tvDescription.setText(matiere.getDescription() != null && !matiere.getDescription().isEmpty()
                    ? matiere.getDescription() : getString(R.string.aucune_description));
        }

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(SubjectDetailsActivity.this, AddSubjectActivity.class);
            intent.putExtra("USER_ID", getIntent().getIntExtra("USER_ID", -1));
            // On envoie les infos de la matière pour remplir le formulaire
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
    }

    private void showDeleteDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.supprimer_la_matiere)
                .setMessage(getString(R.string.voulez_vous_vraiment_supprimer_matiere, matiere.getNom()))
                .setPositiveButton(R.string.supprimer, (dialog, which) -> {
                    if (dbHelper.deleteMatiere(matiere.getId())) {
                        Toast.makeText(this, R.string.matiere_supprimee_avec_succes, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, R.string.erreur_lors_de_la_suppression, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }
}