
package com.example.myapplication;

import android.os.Bundle;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import java.util.Map;

public class BoardFamilyFormActivity extends AppCompatActivity {

    EditText FamilyName, Model, Protocol;
    Spinner Status;
    Button SaveButton;
    ProgressBar LoadingBar;

    FirebaseFirestore db;

    String documentId = null;

    boolean isSaving = false;
    boolean isLoading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_board_family_form);

        FamilyName = findViewById(R.id.FamilyName);
        Model = findViewById(R.id.Model);
        Protocol = findViewById(R.id.Protocol);
        Status = findViewById(R.id.Status);
        SaveButton = findViewById(R.id.SaveButton);
        LoadingBar = findViewById(R.id.LoadingBar);

        db = FirebaseFirestore.getInstance();

        String[] statusOptions = {"Active", "Inactive"};

        ArrayAdapter<String> statusAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        statusOptions
                );

        statusAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        Status.setAdapter(statusAdapter);

        documentId = getIntent().getStringExtra("documentId");

        if (documentId != null) {

            SaveButton.setText("Update Board Family");
            loadBoardFamily();

        } else {

            SaveButton.setText("Add Board Family");
        }

        SaveButton.setOnClickListener(v -> saveBoardFamily());
    }

    // Check internet connection
    private boolean isInternetAvailable() {

        ConnectivityManager cm =
                (ConnectivityManager)
                        getSystemService(Context.CONNECTIVITY_SERVICE);

        if (cm == null) {
            return false;
        }

        NetworkInfo networkInfo = cm.getActiveNetworkInfo();

        return networkInfo != null && networkInfo.isConnected();
    }

    // Show loading
    private void showLoading() {

        LoadingBar.setVisibility(View.VISIBLE);
        SaveButton.setEnabled(false);
    }

    // Hide loading
    private void hideLoading() {

        LoadingBar.setVisibility(View.GONE);
        SaveButton.setEnabled(true);
    }

    // Load existing board family
    private void loadBoardFamily() {

        if (isLoading) {
            return;
        }

        isLoading = true;
        showLoading();

        db.collection("boardFamilies")
                .document(documentId)
                .get()
                .addOnSuccessListener(document -> {

                    isLoading = false;
                    hideLoading();

                    if (!document.exists()) {

                        Toast.makeText(
                                this,
                                "Board family not found.",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();
                        return;
                    }

                    FamilyName.setText(
                            document.getString("familyName")
                    );

                    Model.setText(
                            document.getString("model")
                    );

                    Protocol.setText(
                            document.getString("protocol")
                    );

                    String status =
                            document.getString("status");

                    if ("Inactive".equalsIgnoreCase(status)) {
                        Status.setSelection(1);
                    } else {
                        Status.setSelection(0);
                    }

                })
                .addOnFailureListener(e -> {

                    isLoading = false;
                    hideLoading();

                    String message = isInternetAvailable()
                            ? "Unable to load board family. Please try again."
                            : "No internet connection. Please reconnect.";

                    Toast.makeText(
                            this,
                            message,
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // Add or update board family
    private void saveBoardFamily() {

        // Prevent duplicate submissions
        if (isSaving || isLoading) {
            return;
        }

        String familyName =
                FamilyName.getText().toString().trim();

        String model =
                Model.getText().toString().trim();

        String protocol =
                Protocol.getText().toString().trim();

        if (Status.getSelectedItem() == null) {

            Toast.makeText(
                    this,
                    "Please select board status.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String status =
                Status.getSelectedItem().toString();

        // Required field validation
        if (familyName.isEmpty()) {

            FamilyName.setError("Enter board family name");
            FamilyName.requestFocus();
            return;
        }

        if (model.isEmpty()) {

            Model.setError("Enter board model");
            Model.requestFocus();
            return;
        }

        if (protocol.isEmpty()) {

            Protocol.setError("Enter supported protocol");
            Protocol.requestFocus();
            return;
        }

        String userId =
                FirebaseAuth.getInstance().getUid();

        if (userId == null) {

            Toast.makeText(
                    this,
                    "Please login again.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        // Start saving
        isSaving = true;
        showLoading();

        if (!isInternetAvailable()) {

            Toast.makeText(
                    this,
                    "Offline: Save will sync when internet returns.",
                    Toast.LENGTH_LONG
            ).show();
        }

        Map<String, Object> boardData = new HashMap<>();

        boardData.put("familyName", familyName);
        boardData.put("model", model);
        boardData.put("protocol", protocol);
        boardData.put("status", status);
        boardData.put(
                "updatedAt",
                FieldValue.serverTimestamp()
        );

        if (documentId == null) {

            // Add new board family
            boardData.put("createdBy", userId);

            boardData.put(
                    "createdAt",
                    FieldValue.serverTimestamp()
            );

            db.collection("boardFamilies")
                    .add(boardData)
                    .addOnSuccessListener(documentReference -> {

                        isSaving = false;

                        hideLoading();

                        Toast.makeText(
                                this,
                                "Board family added successfully.",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();
                    })
                    .addOnFailureListener(this::handleError);

        } else {

            // Update existing board family
            db.collection("boardFamilies")
                    .document(documentId)
                    .update(boardData)
                    .addOnSuccessListener(unused -> {

                        isSaving = false;

                        hideLoading();

                        Toast.makeText(
                                this,
                                "Board family updated successfully.",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();
                    })
                    .addOnFailureListener(this::handleError);
        }
    }

    // Handle Firestore errors
    private void handleError(Exception e) {

        isSaving = false;

        hideLoading();

        String message;

        if (!isInternetAvailable()) {

            message = "Network unavailable. Please reconnect and retry.";

        } else {

            message = "Unable to save board family. Please try again.";
        }

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }
}
