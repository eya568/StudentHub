package com.example.tp4;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "gestion_comptes.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_USERS = "users";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NOM = "nom";
    public static final String COLUMN_PRENOM = "prenom";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PASSWORD = "password";
    //matier
    public static final String TABLE_MATIERES = "matieres";
    public static final String COL_MAT_ID = "id";
    public static final String COL_MAT_USER_ID = "user_id";
    public static final String COL_MAT_NOM = "nom";
    public static final String COL_MAT_CODE = "code";
    public static final String COL_MAT_ENSEIGNANT = "enseignant";
    public static final String COL_MAT_DESC = "description";
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NOM + " TEXT NOT NULL, "
                + COLUMN_PRENOM + " TEXT NOT NULL, "
                + COLUMN_EMAIL + " TEXT UNIQUE NOT NULL, "
                + COLUMN_PASSWORD + " TEXT NOT NULL" + ")";
        //create table matier
        String CREATE_MATIERES_TABLE = "CREATE TABLE " + TABLE_MATIERES + "("
                + COL_MAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MAT_USER_ID + " INTEGER NOT NULL, "
                + COL_MAT_NOM + " TEXT NOT NULL, "
                + COL_MAT_CODE + " TEXT, "
                + COL_MAT_ENSEIGNANT + " TEXT, "
                + COL_MAT_DESC + " TEXT, "
                + "FOREIGN KEY(" + COL_MAT_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + "))";
        db.execSQL(CREATE_MATIERES_TABLE);
        db.execSQL(CREATE_USERS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MATIERES);
        onCreate(db);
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
    //crud matiere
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
}