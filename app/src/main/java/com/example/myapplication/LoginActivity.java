package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    EditText email, password;
    Button loginButton;
    TextView forgotPassword, registerRedirect;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        email = findViewById(R.id.Email);
        password = findViewById(R.id.Password);
        loginButton = findViewById(R.id.LoginButton);
        forgotPassword = findViewById(R.id.ForgotPassword);
        registerRedirect = findViewById(R.id.RegisterRedirect);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        loginButton.setOnClickListener(v -> loginUser());

        forgotPassword.setOnClickListener(v -> resetPassword());

        registerRedirect.setOnClickListener(v -> {
            startActivity(new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            ));
        });
    }

    private void loginUser() {

        String userEmail = email.getText().toString().trim();
        String userPassword = password.getText().toString().trim();

        if (userEmail.isEmpty()) {
            email.setError("Enter email");
            return;
        }

        if (userPassword.isEmpty()) {
            password.setError("Enter password");
            return;
        }

        loginButton.setEnabled(false);

        auth.signInWithEmailAndPassword(userEmail, userPassword)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        if (auth.getCurrentUser() == null) {
                            loginFailed("Authentication failed");
                            return;
                        }

                        String uid = auth.getCurrentUser().getUid();

                        db.collection("users")
                                .document(uid)
                                .get()
                                .addOnSuccessListener(document -> {

                                    if (!document.exists()) {
                                        auth.signOut();
                                        loginFailed("User profile not found");
                                        return;
                                    }

                                    String role = document.getString("role");
                                    String status = document.getString("status");

                                    if (!"active".equalsIgnoreCase(
                                            status == null ? "" : status.trim())) {

                                        auth.signOut();
                                        loginFailed("Your account is inactive");
                                        return;
                                    }

                                    if ("developer".equalsIgnoreCase(role)) {

                                        openDashboard(
                                                DeveloperDashboardActivity.class
                                        );

                                    } else if ("admin".equalsIgnoreCase(role)) {

                                        openDashboard(
                                                AdminDashboardActivity.class
                                        );

                                    } else if ("lab_staff".equalsIgnoreCase(role)) {

                                        openDashboard(
                                                LabStaffDashboardActivity.class
                                        );

                                    } else {

                                        auth.signOut();
                                        loginFailed("Invalid user role");
                                    }

                                })
                                .addOnFailureListener(e -> {

                                    auth.signOut();
                                    loginFailed("Database error: " +
                                            e.getMessage());
                                });

                    } else {

                        String message = task.getException() != null
                                ? task.getException().getMessage()
                                : "Please try again";

                        loginFailed("Login failed: " + message);
                    }
                });
    }

    private void openDashboard(Class<?> dashboardClass) {

        Intent intent = new Intent(
                LoginActivity.this,
                dashboardClass
        );

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }

    private void loginFailed(String message) {

        loginButton.setEnabled(true);

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    private void resetPassword() {

        String userEmail = email.getText().toString().trim();

        if (userEmail.isEmpty()) {
            email.setError("Enter your email first");
            return;
        }

        auth.sendPasswordResetEmail(userEmail)
                .addOnSuccessListener(unused ->
                        Toast.makeText(this,
                                "Password reset email sent",
                                Toast.LENGTH_LONG).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }
}