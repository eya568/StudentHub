package com.example.tp4.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.tp4.model.Matiere;
import com.example.tp4.model.Task;
import com.example.tp4.model.User;
import com.example.tp4.util.ValidationUtils;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "gestion_comptes.db";
    private static final int DATABASE_VERSION = 3;

    public static final String TABLE_USERS = "users";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NOM = "nom";
    public static final String COLUMN_PRENOM = "prenom";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PASSWORD = "password";

    // Matières
    public static final String TABLE_MATIERES = "matieres";
    public static final String COL_MAT_ID = "id";
    public static final String COL_MAT_USER_ID = "user_id";
    public static final String COL_MAT_NOM = "nom";
    public static final String COL_MAT_CODE = "code";
    public static final String COL_MAT_ENSEIGNANT = "enseignant";
    public static final String COL_MAT_DESC = "description";

    // Colonnes de la table tasks
    public static final String TABLE_TASKS = "tasks";
    public static final String COL_TASK_ID = "id";
    public static final String COL_TASK_TITLE = "title";
    public static final String COL_TASK_DESCRIPTION = "description";
    public static final String COL_TASK_DUE_DATE = "due_date";
    public static final String COL_TASK_PRIORITY = "priority";
    public static final String COL_TASK_STATUS = "status";
    public static final String COL_TASK_SUBJECT_ID = "subject_id";
    public static final String COL_TASK_USER_ID = "user_id";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }


    private String getCreateUsersTableSql() {
        return "CREATE TABLE IF NOT EXISTS " + TABLE_USERS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NOM + " TEXT NOT NULL, "
                + COLUMN_PRENOM + " TEXT NOT NULL, "
                + COLUMN_EMAIL + " TEXT UNIQUE NOT NULL, "
                + COLUMN_PASSWORD + " TEXT NOT NULL" + ")";
    }

    private String getCreateMatieresTableSql() {
        return "CREATE TABLE IF NOT EXISTS " + TABLE_MATIERES + "("
                + COL_MAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MAT_USER_ID + " INTEGER NOT NULL, "
                + COL_MAT_NOM + " TEXT NOT NULL, "
                + COL_MAT_CODE + " TEXT, "
                + COL_MAT_ENSEIGNANT + " TEXT, "
                + COL_MAT_DESC + " TEXT, "
                + "FOREIGN KEY(" + COL_MAT_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + "))";
    }

    private String getCreateTasksTableSql() {
        return "CREATE TABLE IF NOT EXISTS " + TABLE_TASKS + "("
                + COL_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TASK_TITLE + " TEXT NOT NULL, "
                + COL_TASK_DESCRIPTION + " TEXT, "
                + COL_TASK_DUE_DATE + " TEXT, "
                + COL_TASK_PRIORITY + " TEXT, "
                + COL_TASK_STATUS + " TEXT, "
                + COL_TASK_SUBJECT_ID + " INTEGER NOT NULL, "
                + COL_TASK_USER_ID + " INTEGER NOT NULL, "
                + "FOREIGN KEY(" + COL_TASK_SUBJECT_ID + ") REFERENCES " + TABLE_MATIERES + "(" + COL_MAT_ID + ") ON DELETE CASCADE)";
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(getCreateUsersTableSql());
        db.execSQL(getCreateMatieresTableSql());
        db.execSQL(getCreateTasksTableSql());
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            db.execSQL(getCreateTasksTableSql());
        }
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        db.execSQL(getCreateUsersTableSql());
        db.execSQL(getCreateMatieresTableSql());
        db.execSQL(getCreateTasksTableSql());
    }


    public boolean addUser(String nom, String prenom, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOM, nom);
        values.put(COLUMN_PRENOM, prenom);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, ValidationUtils.hashPassword(password));
        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    public User checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        User user = null;
        String hashedPassword = ValidationUtils.hashPassword(password);
        String selection = COLUMN_EMAIL + " = ? AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = { email, hashedPassword };
        Cursor cursor = db.query(TABLE_USERS, null, selection, selectionArgs, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
            String nom = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOM));
            String prenom = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRENOM));
            user = new User(id, nom, prenom, email, password);
            cursor.close();
        }
        db.close();
        return user;
    }

    public boolean checkEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID},
                COLUMN_EMAIL + " = ?", new String[]{email}, null, null, null);
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        db.close();
        return exists;
    }

    public User getUserById(int userId) {
        User user = null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, COLUMN_ID + "=?",
                new String[]{String.valueOf(userId)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOM)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRENOM)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD))
            );
            cursor.close();
        }
        db.close();
        return user;
    }

    public User getUserByEmail(String email) {
        User user = null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, COLUMN_EMAIL + "=?",
                new String[]{email}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOM)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRENOM)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD))
            );
            cursor.close();
        }
        db.close();
        return user;
    }

    public boolean updatePassword(int userId, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PASSWORD, ValidationUtils.hashPassword(newPassword));
        int result = db.update(TABLE_USERS, values, COLUMN_ID + "=?",
                new String[]{String.valueOf(userId)});
        db.close();
        return result > 0;
    }


    public boolean addMatiere(Matiere matiere) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MAT_USER_ID, matiere.getUserId());
        values.put(COL_MAT_NOM, matiere.getNom());
        values.put(COL_MAT_CODE, matiere.getCode());
        values.put(COL_MAT_ENSEIGNANT, matiere.getEnseignant());
        values.put(COL_MAT_DESC, matiere.getDescription());
        long result = db.insert(TABLE_MATIERES, null, values);
        db.close();
        return result != -1;
    }

    public List<Matiere> getAllMatieresByUser(int userId) {
        List<Matiere> matieres = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MATIERES, null, COL_MAT_USER_ID + "=?",
                new String[]{String.valueOf(userId)}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                Matiere matiere = new Matiere(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_MAT_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_MAT_USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_MAT_NOM)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_MAT_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_MAT_ENSEIGNANT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_MAT_DESC))
                );
                matieres.add(matiere);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return matieres;
    }

    public Matiere getMatiereById(int id) {
        Matiere matiere = null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MATIERES, null, COL_MAT_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            matiere = new Matiere(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_MAT_ID)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_MAT_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_MAT_NOM)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_MAT_CODE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_MAT_ENSEIGNANT)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_MAT_DESC))
            );
            cursor.close();
        }
        db.close();
        return matiere;
    }

    public boolean updateMatiere(Matiere matiere) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MAT_NOM, matiere.getNom());
        values.put(COL_MAT_CODE, matiere.getCode());
        values.put(COL_MAT_ENSEIGNANT, matiere.getEnseignant());
        values.put(COL_MAT_DESC, matiere.getDescription());
        int result = db.update(TABLE_MATIERES, values, COL_MAT_ID + "=?",
                new String[]{String.valueOf(matiere.getId())});
        db.close();
        return result > 0;
    }

    public boolean deleteMatiere(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_MATIERES, COL_MAT_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }




    private Task taskFromCursor(Cursor cursor) {
        return new Task(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_DUE_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_PRIORITY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_STATUS)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_SUBJECT_ID)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_USER_ID))
        );
    }


    private Task taskWithSubjectFromCursor(Cursor cursor) {
        return new Task(
                cursor.getInt(cursor.getColumnIndexOrThrow("task_id")),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_DUE_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_PRIORITY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_STATUS)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_SUBJECT_ID)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_USER_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow("subject_name"))
        );
    }


    private ContentValues taskToContentValues(Task task) {
        ContentValues values = new ContentValues();
        values.put(COL_TASK_TITLE, task.getTitle());
        values.put(COL_TASK_DESCRIPTION, task.getDescription());
        values.put(COL_TASK_DUE_DATE, task.getDueDate());
        values.put(COL_TASK_PRIORITY, task.getPriority());
        values.put(COL_TASK_STATUS, task.getStatus());
        values.put(COL_TASK_SUBJECT_ID, task.getSubjectId());
        values.put(COL_TASK_USER_ID, task.getUserId());

        return values;
    }


    public boolean addTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        long result = db.insert(TABLE_TASKS, null, taskToContentValues(task));
        db.close();
        return result != -1;
    }

    public boolean updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.update(TABLE_TASKS, taskToContentValues(task),
                COL_TASK_ID + "=?", new String[]{String.valueOf(task.getId())});
        db.close();
        return result > 0;
    }

    public boolean deleteTask(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_TASKS, COL_TASK_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public List<Task> getAllTasksByUser(int userId) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT t.*, t." + COL_TASK_ID + " as task_id, m." + COL_MAT_NOM + " as subject_name " +
                       "FROM " + TABLE_TASKS + " t " +
                       "JOIN " + TABLE_MATIERES + " m ON t." + COL_TASK_SUBJECT_ID + " = m." + COL_MAT_ID + " " +
                       "WHERE t." + COL_TASK_USER_ID + " = ?";
                       
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                tasks.add(taskWithSubjectFromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return tasks;
    }

    public List<Task> getTasksBySubject(int subjectId) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT "
                + "t." + COL_TASK_ID + " AS task_id, "
                + "t." + COL_TASK_TITLE + ", "
                + "t." + COL_TASK_DESCRIPTION + ", "
                + "t." + COL_TASK_DUE_DATE + ", "
                + "t." + COL_TASK_PRIORITY + ", "
                + "t." + COL_TASK_STATUS + ", "
                + "t." + COL_TASK_SUBJECT_ID + ", "
                + "t." + COL_TASK_USER_ID + ", "
                + "m." + COL_MAT_NOM + " AS subject_name "
                + "FROM " + TABLE_TASKS + " t "
                + "LEFT JOIN " + TABLE_MATIERES + " m "
                + "ON t." + COL_TASK_SUBJECT_ID + " = m." + COL_MAT_ID + " "
                + "WHERE t." + COL_TASK_SUBJECT_ID + " = ? "
                + "ORDER BY t." + COL_TASK_DUE_DATE + " ASC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(subjectId)});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                tasks.add(taskWithSubjectFromCursor(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return tasks;
    }


    public List<Task> getTasksWithSubjectByUser(int userId) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT "
                + "t." + COL_TASK_ID + " AS task_id, "
                + "t." + COL_TASK_TITLE + ", "
                + "t." + COL_TASK_DESCRIPTION + ", "
                + "t." + COL_TASK_DUE_DATE + ", "
                + "t." + COL_TASK_PRIORITY + ", "
                + "t." + COL_TASK_STATUS + ", "
                + "t." + COL_TASK_SUBJECT_ID + ", "
                + "t." + COL_TASK_USER_ID + ", "
                + "m." + COL_MAT_NOM + " AS subject_name "
                + "FROM " + TABLE_TASKS + " t "
                + "INNER JOIN " + TABLE_MATIERES + " m "
                + "ON t." + COL_TASK_SUBJECT_ID + " = m." + COL_MAT_ID + " "
                + "WHERE t." + COL_TASK_USER_ID + " = ? "
                + "ORDER BY t." + COL_TASK_DUE_DATE + " ASC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                tasks.add(taskWithSubjectFromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return tasks;
    }

    public Task getTaskById(int taskId) {
        Task task = null;
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT t.*, t." + COL_TASK_ID + " as task_id, m." + COL_MAT_NOM + " as subject_name " +
                       "FROM " + TABLE_TASKS + " t " +
                       "LEFT JOIN " + TABLE_MATIERES + " m ON t." + COL_TASK_SUBJECT_ID + " = m." + COL_MAT_ID + " " +
                       "WHERE t." + COL_TASK_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(taskId)});
        if (cursor != null && cursor.moveToFirst()) {
            task = taskWithSubjectFromCursor(cursor);
            cursor.close();
        }
        db.close();
        return task;
    }


}
