package com.example.tp4;

import android.content.Context;
import android.util.Patterns;
import android.view.ViewParent;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.security.MessageDigest;

public class ValidationUtils {

    public static void setErrorOnField(EditText field, String errorMessage) {
        if (field == null) return;
        ViewParent parent = field.getParent();
        while (parent != null && !(parent instanceof TextInputLayout)) {
            parent = parent.getParent();
        }
        if (parent instanceof TextInputLayout) {
            TextInputLayout til = (TextInputLayout) parent;
            til.setError(errorMessage);
        } else {
            field.setError(errorMessage);
        }
    }

    public static void clearErrorOnField(EditText field) {
        setErrorOnField(field, null);
    }

    public static boolean checkRequiredField(TextInputEditText field, String errorMessage, Context context) {
        String value = field.getText() != null ? field.getText().toString().trim() : "";

        if (value.isEmpty()) {
            setErrorOnField(field, errorMessage);
            field.requestFocus();
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show();
            return true;
        }

        clearErrorOnField(field);
        return false;
    }

    public static boolean isValidEmail(TextInputEditText emailField, Context context) {
        String email = emailField.getText() != null ? emailField.getText().toString().trim() : "";
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            String msg = context.getString(R.string.format_d_email_invalide);
            setErrorOnField(emailField, msg);
            emailField.requestFocus();
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            return false;
        }
        clearErrorOnField(emailField);
        return true;
    }

    public static boolean isValidPassword(TextInputEditText passwordField, Context context) {
        String password = passwordField.getText() != null ? passwordField.getText().toString().trim() : "";
        if (password.length() < 6) {
            String msg = context.getString(R.string.le_mot_de_passe_doit_contenir_au_moins_6_caract_res);
            setErrorOnField(passwordField, msg);
            passwordField.requestFocus();
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            return false;
        }
        clearErrorOnField(passwordField);
        return true;
    }

    public static boolean doPasswordsMatch(TextInputEditText passField, TextInputEditText confirmPassField, Context context) {
        String pass = passField.getText() != null ? passField.getText().toString().trim() : "";
        String confirmPass = confirmPassField.getText() != null ? confirmPassField.getText().toString().trim() : "";

        if (!pass.equals(confirmPass)) {
            String msg = context.getString(R.string.les_mots_de_passe_ne_correspondent_pas);
            setErrorOnField(confirmPassField, msg);
            confirmPassField.requestFocus();
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            return false;
        }
        clearErrorOnField(confirmPassField);
        return true;
    }

    public static boolean isValidName(TextInputEditText nameField, Context context) {
        String name = nameField.getText() != null ? nameField.getText().toString().trim() : "";
        if (name.length() < 2) {
            String msg = context.getString(R.string.doit_contenir_au_moins_2_caracteres);
            setErrorOnField(nameField, msg);
            nameField.requestFocus();
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            return false;
        }
        clearErrorOnField(nameField);
        return true;
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public static String getLocalizedStatus(Context context, String status) {
        if (status == null || status.isEmpty()) return context.getString(R.string.en_cours);
        String s = status.toLowerCase().trim();
        if (s.equals("à faire") || s.equals("a faire") || s.equals("to do") || s.equals("a_faire") || s.equals("todo")) {
            return context.getString(R.string.a_faire);
        } else if (s.equals("en cours") || s.equals("in progress") || s.equals("en_cours") || s.equals("inprogress")) {
            return context.getString(R.string.en_cours);
        } else if (s.equals("terminée") || s.equals("terminee") || s.equals("done") || s.equals("termine")) {
            return context.getString(R.string.termine);
        }
        return status;
    }

    public static String getLocalizedPriority(Context context, String priority) {
        if (priority == null || priority.isEmpty()) return context.getString(R.string.normale);
        String p = priority.toLowerCase().trim();
        if (p.equals("basse") || p.equals("low")) {
            return context.getString(R.string.priority_low);
        } else if (p.equals("moyenne") || p.equals("medium")) {
            return context.getString(R.string.priority_medium);
        } else if (p.equals("haute") || p.equals("high")) {
            return context.getString(R.string.priority_high);
        } else if (p.equals("normale") || p.equals("normal")) {
            return context.getString(R.string.normale);
        }
        return priority;
    }
}