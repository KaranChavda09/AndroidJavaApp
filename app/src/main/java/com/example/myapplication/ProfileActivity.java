package com.example.myapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    EditText name, email;
    Button updateButton, backButton;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        name = findViewById(R.id.Name);
        email = findViewById(R.id.Email);
        updateButton = findViewById(R.id.UpdateProfileButton);
        backButton = findViewById(R.id.BackButton);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        loadProfile();

        updateButton.setOnClickListener(v -> updateProfile());

        backButton.setOnClickListener(v -> finish());
    }

    private void loadProfile() {

        if (auth.getCurrentUser() == null) {
            finish();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        db.collection("users").document(uid)
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {
                        name.setText(document.getString("name"));
                        email.setText(document.getString("email"));
                    } else {
                        Toast.makeText(this,
                                "Profile not found",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Error: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void updateProfile() {

        String newName = name.getText().toString().trim();

        if (newName.isEmpty()) {
            name.setError("Enter your name");
            return;
        }

        if (auth.getCurrentUser() == null) {
            finish();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        Map<String, Object> updates = new HashMap<>();
        updates.put("name", newName);

        updateButton.setEnabled(false);

        db.collection("users").document(uid)
                .update(updates)
                .addOnSuccessListener(unused -> {
                    updateButton.setEnabled(true);

                    Toast.makeText(this,
                            "Profile updated successfully",
                            Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    updateButton.setEnabled(true);

                    Toast.makeText(this,
                            "Update failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
