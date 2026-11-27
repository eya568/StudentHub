package com.example.tp4;


import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Context;

public class ValidationUtils {

    public static boolean isNotEmpty(Context context, EditText... fields) {
        for (EditText field : fields) {
            if (TextUtils.isEmpty(field.getText().toString().trim())) {
                field.setError("Ce champ est obligatoire");
                field.requestFocus();
                return false;
            }
        }
        return true;
    }

    public static boolean isValidEmail(Context context, EditText emailField) {
        String email = emailField.getText().toString().trim();
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailField.setError("Format d'e-mail invalide");
            emailField.requestFocus();
            return false;
        }
        return true;
    }

    public static boolean isValidPassword(Context context, EditText passwordField) {
        String password = passwordField.getText().toString().trim();
        if (password.length() < 6) {
            passwordField.setError("Le mot de passe doit contenir au moins 6 caractères");
            passwordField.requestFocus();
            return false;
        }
        return true;
    }

    public static boolean doPasswordsMatch(Context context, EditText passField, EditText confirmPassField) {
        String pass = passField.getText().toString().trim();
        String confirmPass = confirmPassField.getText().toString().trim();

        if (!pass.equals(confirmPass)) {
            confirmPassField.setError("Les mots de passe ne correspondent pas");
            confirmPassField.requestFocus();
            return false;
        }
        return true;
    }

    public static boolean isValidName(Context context, EditText nameField) {
        String name = nameField.getText().toString().trim();
        if (name.length() < 2) {
            nameField.setError("Doit contenir au moins 2 caractères");
            nameField.requestFocus();
            return false;
        }
        return true;
    }
}