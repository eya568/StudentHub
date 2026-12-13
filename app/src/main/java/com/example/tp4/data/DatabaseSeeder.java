package com.example.tp4.data;

import android.content.Context;

import com.example.tp4.model.Matiere;
import com.example.tp4.model.Task;
import com.example.tp4.model.User;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class DatabaseSeeder {

    public static final String DEMO_USER_EMAIL = "eya@gmail.com";
    public static final String DEMO_USER_PASSWORD = "testtest";

    /**
     * Seeds the database with a sample user account, short subjects, and tasks across different dates.
     * Only seeds if the demo user does not already exist.
     */
    public static void seedIfEmpty(Context context) {
        DatabaseHelper dbHelper = new DatabaseHelper(context);

        if (!dbHelper.checkEmailExists(DEMO_USER_EMAIL)) {
            seed(context);
        }
    }

    /**
     * Seeds the database with demo user, subjects, and tasks on different dates.
     */
    public static void seed(Context context) {
        DatabaseHelper dbHelper = new DatabaseHelper(context);

        // 1. Create User
        if (!dbHelper.checkEmailExists(DEMO_USER_EMAIL)) {
            dbHelper.addUser("Soyed", "Eya", DEMO_USER_EMAIL, DEMO_USER_PASSWORD);
        }

        User user = dbHelper.getUserByEmail(DEMO_USER_EMAIL);
        if (user == null) return;

        int userId = user.getId();

        // Check if user already has subjects
        List<Matiere> existingMatieres = dbHelper.getAllMatieresByUser(userId);
        if (existingMatieres != null && !existingMatieres.isEmpty()) {
            return;
        }

        // 2. Create Subjects with short titles
        Matiere mMaths = new Matiere(0, userId, "Maths", "MAT101", "Pr. Martin", "Algèbre & Analyse");
        Matiere mPhysique = new Matiere(0, userId, "Physique", "PHY201", "Pr. Curie", "Mécanique & Optique");
        Matiere mInfo = new Matiere(0, userId, "Info", "INF301", "Pr. Turing", "Dev Mobile & Java");
        Matiere mAnglais = new Matiere(0, userId, "Anglais", "ANG102", "Mme. Smith", "Vocabulaire technique");

        dbHelper.addMatiere(mMaths);
        dbHelper.addMatiere(mPhysique);
        dbHelper.addMatiere(mInfo);
        dbHelper.addMatiere(mAnglais);

        // Retrieve created matieres to get generated IDs
        List<Matiere> userMatieres = dbHelper.getAllMatieresByUser(userId);
        int mathsId = -1, physiqueId = -1, infoId = -1, anglaisId = -1;

        for (Matiere m : userMatieres) {
            if ("Maths".equalsIgnoreCase(m.getNom())) mathsId = m.getId();
            else if ("Physique".equalsIgnoreCase(m.getNom())) physiqueId = m.getId();
            else if ("Info".equalsIgnoreCase(m.getNom())) infoId = m.getId();
            else if ("Anglais".equalsIgnoreCase(m.getNom())) anglaisId = m.getId();
        }

        // 3. Create Tasks on different dates (relative to today) with short titles
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        // Today
        Calendar cal = Calendar.getInstance();
        String dateToday = sdf.format(cal.getTime());

        // Tomorrow (+1 day)
        cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, 1);
        String datePlus1 = sdf.format(cal.getTime());

        // +3 days
        cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, 3);
        String datePlus3 = sdf.format(cal.getTime());

        // +5 days
        cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, 5);
        String datePlus5 = sdf.format(cal.getTime());

        // +7 days
        cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, 7);
        String datePlus7 = sdf.format(cal.getTime());

        // +12 days
        cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, 12);
        String datePlus12 = sdf.format(cal.getTime());

        // -2 days (past completed task)
        cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -2);
        String dateMinus2 = sdf.format(cal.getTime());

        // Tasks with short titles and different dates
        if (mathsId != -1) {
            dbHelper.addTask(new Task(0, "Partiel Maths", "Chapitres 1 à 4", datePlus1, "Élevée", "À faire", mathsId, userId));
            dbHelper.addTask(new Task(0, "QCM Maths", "Révision algèbre", datePlus7, "Normale", "À faire", mathsId, userId));
        }

        if (physiqueId != -1) {
            dbHelper.addTask(new Task(0, "TP Physique", "Compte-rendu optique", datePlus3, "Normale", "En cours", physiqueId, userId));
        }

        if (infoId != -1) {
            dbHelper.addTask(new Task(0, "Projet Mobile", "Interface Android", datePlus5, "Élevée", "En cours", infoId, userId));
            dbHelper.addTask(new Task(0, "Examen Info", "Java & SQLite", dateMinus2, "Élevée", "Terminée", infoId, userId));
        }

        if (anglaisId != -1) {
            dbHelper.addTask(new Task(0, "Essai Anglais", "Rédiger 500 mots", dateToday, "Moyenne", "À faire", anglaisId, userId));
            dbHelper.addTask(new Task(0, "Oral Anglais", "Présentation sujet", datePlus12, "Normale", "À faire", anglaisId, userId));
        }
    }
}
