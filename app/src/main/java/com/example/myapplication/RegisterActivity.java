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

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    EditText name, email, password, confirmPassword;
    Button registerButton;
    TextView loginRedirect;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        name = findViewById(R.id.Name);
        email = findViewById(R.id.Email);
        password = findViewById(R.id.Password);
        confirmPassword = findViewById(R.id.ConfirmPassword);
        registerButton = findViewById(R.id.RegisterButton);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        registerButton.setOnClickListener(v -> registerUser());
        loginRedirect = findViewById(R.id.LoginRedirect);

        loginRedirect.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {

        String userName = name.getText().toString().trim();
        String userEmail = email.getText().toString().trim();
        String userPassword = password.getText().toString().trim();
        String confirm = confirmPassword.getText().toString().trim();

        if (userName.isEmpty() || userEmail.isEmpty()
                || userPassword.isEmpty() || confirm.isEmpty()) {

            Toast.makeText(this, "Please fill all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!userPassword.equals(confirm)) {
            confirmPassword.setError("Passwords do not match");
            return;
        }

        if (userPassword.length() < 6) {
            password.setError("Password must contain at least 6 characters");
            return;
        }

        registerButton.setEnabled(false);

        auth.createUserWithEmailAndPassword(userEmail, userPassword)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        String uid = auth.getCurrentUser().getUid();

                        Map<String, Object> user = new HashMap<>();
                        user.put("name", userName);
                        user.put("email", userEmail);
                        user.put("role", "developer");
                        user.put("status", "active");

                        db.collection("users")
                                .document(uid)
                                .set(user)
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(this,
                                            "Registration successful!",
                                            Toast.LENGTH_LONG).show();

                                    finish();
                                })
                                .addOnFailureListener(e -> {

                                    registerButton.setEnabled(true);

                                    Toast.makeText(this,
                                            "Database error: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                });

                    } else {

                        registerButton.setEnabled(true);

                        Toast.makeText(this,
                                "Registration failed: "
                                        + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
