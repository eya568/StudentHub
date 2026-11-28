package com.example.tp4;

import android.content.Context;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;

import java.security.MessageDigest;

public class ValidationUtils {

    public static boolean checkRequiredField(TextInputEditText field, String errorMessage, Context context) {
        String value = field.getText() != null ? field.getText().toString().trim() : "";

        if (value.isEmpty()) {
            field.setError(errorMessage);
            field.requestFocus();
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show();
            return true;
        }

        field.setError(null);
        return false;
    }

    public static boolean isValidEmail(TextInputEditText emailField, Context context) {
        String email = emailField.getText() != null ? emailField.getText().toString().trim() : "";
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            String msg = "Format d'e-mail invalide";
            emailField.setError(msg);
            emailField.requestFocus();
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    public static boolean isValidPassword(TextInputEditText passwordField, Context context) {
        String password = passwordField.getText() != null ? passwordField.getText().toString().trim() : "";
        if (password.length() < 1) {
            String msg = "Le mot de passe doit contenir au moins 6 caractères";
            passwordField.setError(msg);
            passwordField.requestFocus();
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    public static boolean doPasswordsMatch(TextInputEditText passField, TextInputEditText confirmPassField, Context context) {
        String pass = passField.getText() != null ? passField.getText().toString().trim() : "";
        String confirmPass = confirmPassField.getText() != null ? confirmPassField.getText().toString().trim() : "";

        if (!pass.equals(confirmPass)) {
            String msg = "Les mots de passe ne correspondent pas";
            confirmPassField.setError(msg);
            confirmPassField.requestFocus();
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    public static boolean isValidName(TextInputEditText nameField, Context context) {
        String name = nameField.getText() != null ? nameField.getText().toString().trim() : "";
        if (name.length() < 2) {
            String msg = "Doit contenir au moins 2 caractères";
            nameField.setError(msg);
            nameField.requestFocus();
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            return false;
        }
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
}