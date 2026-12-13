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
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tp4.R;
import com.example.tp4.auth.LoginActivity;
import com.example.tp4.data.DatabaseHelper;
import com.example.tp4.data.SessionManager;
import com.example.tp4.home.HomeActivity;
import com.example.tp4.model.Matiere;
import com.example.tp4.util.BottomNavHelper;
import com.example.tp4.util.ToastUtils;
import com.google.android.material.button.MaterialButton;

import java.util.Collections;
import java.util.List;

public class SubjectsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvEmptyMessage, tvSubjectCount;
    private Button btnGoToAddSubject, btnBack;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private int userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subjects);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        recyclerView      = findViewById(R.id.recyclerViewSubjects);
        tvEmptyMessage    = findViewById(R.id.tvEmptyMessage);
        tvSubjectCount    = findViewById(R.id.tvSubjectCount);
        btnGoToAddSubject = findViewById(R.id.btnGoToAddSubject);
        btnBack           = findViewById(R.id.btnBack);

        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            userId = sessionManager.getUserId();
        }
        if (userId == -1) {
            goToLogin();
            return;
        }
        BottomNavHelper.setup(this, userId, R.id.nav_home);
        checkToastIntent();
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                Intent intent = new Intent(SubjectsActivity.this, HomeActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        if (btnGoToAddSubject != null) {
            btnGoToAddSubject.setOnClickListener(v -> {
                Intent intent = new Intent(SubjectsActivity.this, AddSubjectActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            });
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        checkToastIntent();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSubjects();
        checkToastIntent();
    }

    private void checkToastIntent() {
        if (getIntent() != null && getIntent().hasExtra("TOAST_MESSAGE")) {
            String msg = getIntent().getStringExtra("TOAST_MESSAGE");
            getIntent().removeExtra("TOAST_MESSAGE");
            ToastUtils.showToast(this, msg);
        }
    }

    private void loadSubjects() {
        List<Matiere> subjectsList = dbHelper.getAllMatieresByUser(userId);
        if (subjectsList == null) {
            subjectsList = Collections.emptyList();
        }

        if (tvSubjectCount != null) {
            String countText = getResources().getQuantityString(
                    R.plurals.matiere_count_format,
                    subjectsList.size(),
                    subjectsList.size()
            );
            tvSubjectCount.setText(countText);
        }

        if (tvEmptyMessage != null) {
            tvEmptyMessage.setVisibility(subjectsList.isEmpty() ? View.VISIBLE : View.GONE);
        }
        if (recyclerView != null) {
            recyclerView.setVisibility(subjectsList.isEmpty() ? View.GONE : View.VISIBLE);

            SubjectAdapter adapter = new SubjectAdapter(subjectsList, matiere -> {
                Intent intent = new Intent(SubjectsActivity.this, SubjectDetailsActivity.class);
                intent.putExtra("MATIERE", matiere);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            });
            adapter.setOnItemLongClickListener(this::showDeleteSubjectDialog);
            recyclerView.setAdapter(adapter);
        }
    }

    private void showDeleteSubjectDialog(Matiere matiere) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_confirm_action, null);
        TextView tvKicker = dialogView.findViewById(R.id.tvDialogKicker);
        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btnDialogConfirm);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnDialogCancel);

        tvKicker.setText(R.string.dialog_kicker);
        tvTitle.setText(R.string.dialog_title_delete);
        tvMessage.setText(getString(R.string.voulez_vous_vraiment_supprimer_matiere, matiere.getNom()) + "\n\n" + getString(R.string.action_irreversible));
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
                ToastUtils.showToast(this, R.string.matiere_supprimee_avec_succes);
                loadSubjects();
            } else {
                ToastUtils.showToast(this, R.string.erreur_lors_de_la_suppression);
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        if (dialog.getWindow() != null) {
            int widthPx = (int) (getResources().getDisplayMetrics().density * 300);
            dialog.getWindow().setLayout(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void goToLogin() {
        Intent intent = new Intent(SubjectsActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
