package com.example.Wandr.Utils;

public class Validations {
    private boolean validateSignUpFields(String firstName, String lastName, String email, String password) {
        lastName = firstName.trim();
        firstName = firstName.trim();
        email = email.trim();
        password = password.trim();

        // Simple validation
        if (firstName.isEmpty()) {
            return false;
        }

        if (lastName.isEmpty()) {
            return false;
        }

        if (email.isEmpty()) {
            return false;
        }

        if (password.isEmpty()) {
            return false;
        } else if (password.length() < 8) {
            return false;
        }

        return true;
    }
}
