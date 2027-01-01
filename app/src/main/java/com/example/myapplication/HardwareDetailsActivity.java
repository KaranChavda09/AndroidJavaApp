
package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class HardwareDetailsActivity extends AppCompatActivity {

    FirebaseFirestore db;

    TextView HardwareName, Model, BoardFamily;
    TextView TotalQuantity, AvailableQuantity;
    TextView AvailabilityStatus, MaintenanceStatus;
    TextView SerialNumber, AssignedDeveloper;
    TextView CreatedAt, UpdatedAt, EmptyMessage;

    ProgressBar LoadingBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hardware_details);

        db = FirebaseFirestore.getInstance();

        HardwareName = findViewById(R.id.HardwareName);
        Model = findViewById(R.id.Model);
        BoardFamily = findViewById(R.id.BoardFamily);

        TotalQuantity = findViewById(R.id.TotalQuantity);
        AvailableQuantity = findViewById(R.id.AvailableQuantity);

        AvailabilityStatus = findViewById(R.id.AvailabilityStatus);
        MaintenanceStatus = findViewById(R.id.MaintenanceStatus);

        SerialNumber = findViewById(R.id.SerialNumber);
        AssignedDeveloper = findViewById(R.id.AssignedDeveloper);

        CreatedAt = findViewById(R.id.CreatedAt);
        UpdatedAt = findViewById(R.id.UpdatedAt);

        LoadingBar = findViewById(R.id.LoadingBar);
        EmptyMessage = findViewById(R.id.EmptyMessage);

        String documentId = getIntent().getStringExtra("documentId");

        if (documentId == null || documentId.isEmpty()) {
            showError("Invalid hardware ID.");
            return;
        }

        loadHardwareDetails(documentId);
    }

    private void loadHardwareDetails(String documentId) {

        LoadingBar.setVisibility(View.VISIBLE);

        db.collection("hardwareInventory")
                .document(documentId)
                .get()
                .addOnSuccessListener(document -> {

                    LoadingBar.setVisibility(View.GONE);

                    if (!document.exists()) {
                        showError("Hardware record not found.");
                        return;
                    }

                    HardwareName.setText(
                            "Hardware: " +
                                    getValue(document, "hardwareName")
                    );

                    Model.setText(
                            "Model: " + getValue(document, "model")
                    );

                    BoardFamily.setText(
                            "Board Family: " +
                                    getValue(document, "boardFamily")
                    );

                    TotalQuantity.setText(
                            "Total Quantity: " +
                                    getNumber(document, "totalQuantity")
                    );

                    AvailableQuantity.setText(
                            "Available Quantity: " +
                                    getNumber(document, "availableQuantity")
                    );

                    AvailabilityStatus.setText(
                            "Availability: " +
                                    getValue(document, "availabilityStatus")
                    );

                    MaintenanceStatus.setText(
                            "Maintenance: " +
                                    getValue(document, "maintenanceStatus")
                    );

                    SerialNumber.setText(
                            "Serial Number: " +
                                    getValue(document, "serialNumber")
                    );

                    AssignedDeveloper.setText(
                            "Assigned Developer: " +
                                    getValue(document, "assignedDeveloper")
                    );

                    CreatedAt.setText(
                            "Created: " +
                                    formatDate(document.getTimestamp("createdAt"))
                    );

                    UpdatedAt.setText(
                            "Updated: " +
                                    formatDate(document.getTimestamp("updatedAt"))
                    );

                    findViewById(R.id.DetailsLayout)
                            .setVisibility(View.VISIBLE);
                })
                .addOnFailureListener(e -> {
                    LoadingBar.setVisibility(View.GONE);
                    showError("Unable to load hardware details.");
                });
    }

    private String getValue(DocumentSnapshot document, String field) {

        String value = document.getString(field);

        return value != null && !value.trim().isEmpty()
                ? value
                : "Not specified";
    }

    private String getNumber(DocumentSnapshot document, String field) {

        Long value = document.getLong(field);

        return value != null ? String.valueOf(value) : "0";
    }

    private String formatDate(Timestamp timestamp) {

        if (timestamp == null) {
            return "Not available";
        }

        SimpleDateFormat sdf = new SimpleDateFormat(
                "dd-MM-yyyy HH:mm",
                Locale.getDefault()
        );

        return sdf.format(timestamp.toDate());
    }

    private void showError(String message) {

        EmptyMessage.setText(message);
        EmptyMessage.setVisibility(View.VISIBLE);
    }
}
