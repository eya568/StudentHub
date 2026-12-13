package com.example.tp4.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tp4.R;
import com.example.tp4.model.User;
import com.example.tp4.model.Task;
import com.example.tp4.model.Matiere;
import com.example.tp4.data.DatabaseHelper;
import com.example.tp4.data.SessionManager;
import com.example.tp4.util.BottomNavHelper;
import com.example.tp4.util.ToastUtils;
import com.example.tp4.util.ValidationUtils;
import com.example.tp4.auth.LoginActivity;
import com.example.tp4.subjects.SubjectsActivity;
import com.example.tp4.tasks.TaskDetailsActivity;
import com.example.tp4.tasks.TasksActivity;
import com.example.tp4.tasks.UpcomingEventsAdapter;
import com.google.android.material.button.MaterialButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private TextView tvCurrentDate, tvWelcome, tvSubjectsCount, tvTasksCount;
    private RecyclerView recyclerViewUpcomingEvents;
    private View layoutEmptyUpcoming;

    private View btnMySubjects, btnMyTasks, btnLogout;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private int userId = -1;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );
                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );
                    return insets;
                }
        );

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        tvCurrentDate  = findViewById(R.id.tvCurrentDate);
        tvWelcome      = findViewById(R.id.tvWelcome);
        tvSubjectsCount = findViewById(R.id.tvSubjectsCount);
        tvTasksCount   = findViewById(R.id.tvTasksCount);
        btnMySubjects  = findViewById(R.id.btnMySubjects);
        btnMyTasks     = findViewById(R.id.btnMyTasks);
        btnLogout      = findViewById(R.id.btnLogout);
        recyclerViewUpcomingEvents = findViewById(R.id.recyclerViewUpcomingEvents);
        layoutEmptyUpcoming = findViewById(R.id.layoutEmptyUpcoming);

        if (tvCurrentDate != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE d MMMM", Locale.getDefault());
            String formattedDate = dateFormat.format(new Date());
            if (!formattedDate.isEmpty()) {
                formattedDate = Character.toUpperCase(formattedDate.charAt(0)) + formattedDate.substring(1);
            }
            tvCurrentDate.setText(formattedDate);
        }

        // ---- Resolve user id: intent first, then session, else bounce to login ----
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

        String userPrenom = getIntent().getStringExtra("USER_PRENOM");
        if (userPrenom == null || userPrenom.isEmpty()) {
            userPrenom = sessionManager.getUserPrenom();
        }
        if (tvWelcome != null && userPrenom != null && !userPrenom.isEmpty()) {
            tvWelcome.setText(getString(R.string.salut_user, userPrenom));
        }

        if (btnMySubjects != null) {
            btnMySubjects.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, SubjectsActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            });
        }

        if (btnMyTasks != null) {
            btnMyTasks.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, TasksActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            });
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> showLogoutDialog());
        }

        loadUpcomingEvents();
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
        loadCounts();
        loadUpcomingEvents();
        BottomNavHelper.setup(this, userId, R.id.nav_home);
        checkToastIntent();
    }

    private void checkToastIntent() {
        if (getIntent() != null && getIntent().hasExtra("TOAST_MESSAGE")) {
            String msg = getIntent().getStringExtra("TOAST_MESSAGE");
            getIntent().removeExtra("TOAST_MESSAGE");
            ToastUtils.showToast(this, msg);
        }
    }

    private void loadCounts() {
        if (userId == -1 || dbHelper == null) return;

        List<Matiere> matieres = dbHelper.getAllMatieresByUser(userId);
        int subjectCount = matieres != null ? matieres.size() : 0;
        if (tvSubjectsCount != null) {
            tvSubjectsCount.setText(getResources().getQuantityString(
                    R.plurals.matiere_count_format,
                    subjectCount,
                    subjectCount
            ));
        }

        List<Task> tasks = dbHelper.getAllTasksByUser(userId);
        int taskCount = tasks != null ? tasks.size() : 0;
        if (tvTasksCount != null) {
            tvTasksCount.setText(getString(R.string.task_count_format, taskCount));
        }
    }

    private void loadUpcomingEvents() {
        if (userId == -1 || dbHelper == null) return;

        List<Task> allTasks = dbHelper.getTasksWithSubjectByUser(userId);
        if (allTasks == null) {
            allTasks = new ArrayList<>();
        }

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date startOfDay = cal.getTime();

        cal.add(Calendar.DAY_OF_YEAR, 7);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        Date endOf7Days = cal.getTime();

        List<Task> upcomingTasks = new ArrayList<>();
        for (Task task : allTasks) {
            if (task.getDueDate() != null && isDateInNext7Days(task.getDueDate(), startOfDay, endOf7Days)) {
                upcomingTasks.add(task);
            }
        }

        if (upcomingTasks.isEmpty()) {
            if (recyclerViewUpcomingEvents != null) recyclerViewUpcomingEvents.setVisibility(View.GONE);
            if (layoutEmptyUpcoming != null) layoutEmptyUpcoming.setVisibility(View.VISIBLE);
        } else {
            if (layoutEmptyUpcoming != null) layoutEmptyUpcoming.setVisibility(View.GONE);
            if (recyclerViewUpcomingEvents != null) {
                recyclerViewUpcomingEvents.setVisibility(View.VISIBLE);
                recyclerViewUpcomingEvents.setLayoutManager(new LinearLayoutManager(this));
                UpcomingEventsAdapter adapter = new UpcomingEventsAdapter(upcomingTasks, task -> {
                    Intent intent = new Intent(HomeActivity.this, TaskDetailsActivity.class);
                    intent.putExtra("USER_ID", userId);
                    intent.putExtra("TASK_ID", task.getId());
                    startActivity(intent);
                });
                adapter.setOnEventLongClickListener(this::showDeleteTaskDialog);
                recyclerViewUpcomingEvents.setAdapter(adapter);
            }
        }
    }

    private boolean isDateInNext7Days(String dueDateStr, Date startDate, Date endDate) {
        if (dueDateStr == null || dueDateStr.trim().isEmpty()) {
            return false;
        }
        String[] dateFormats = new String[]{"yyyy-MM-dd", "dd/MM/yyyy", "yyyy/MM/dd"};
        for (String format : dateFormats) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.getDefault());
                sdf.setLenient(false);
                Date date = sdf.parse(dueDateStr.trim());
                if (date != null) {
                    return !date.before(startDate) && !date.after(endDate);
                }
            } catch (ParseException ignored) {
            }
        }
        return false;
    }

    private void showDeleteTaskDialog(Task task) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_confirm_action, null);
        TextView tvKicker = dialogView.findViewById(R.id.tvDialogKicker);
        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btnDialogConfirm);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnDialogCancel);

        tvKicker.setText(R.string.dialog_kicker);
        tvTitle.setText(R.string.dialog_title_delete);
        tvMessage.setText(getString(R.string.voulez_vous_vraiment_supprimer_tache, task.getTitle()) + "\n\n" + getString(R.string.action_irreversible));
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
            if (dbHelper.deleteTask(task.getId())) {
                ToastUtils.showToast(this, R.string.t_che_supprim_e_avec_succ_s);
                loadCounts();
                loadUpcomingEvents();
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

    private void showLogoutDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_confirm_action, null);
        TextView tvKicker = dialogView.findViewById(R.id.tvDialogKicker);
        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btnDialogConfirm);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnDialogCancel);

        tvKicker.setText(R.string.dialog_kicker);
        tvTitle.setText(R.string.dialog_title_logout);
        tvMessage.setText(R.string.dialog_message_logout);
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
            sessionManager.logout();
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.putExtra("TOAST_MESSAGE", getString(R.string.deconnexion_reussie));
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        if (dialog.getWindow() != null) {
            int widthPx = (int) (getResources().getDisplayMetrics().density * 300);
            dialog.getWindow().setLayout(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    /** Clears the back stack and returns the user to the login screen. */
    private void goToLogin() {
        Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
