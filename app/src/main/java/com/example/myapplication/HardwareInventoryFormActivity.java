
package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class HardwareInventoryFormActivity extends AppCompatActivity {

    FirebaseFirestore db;

    EditText HardwareName, Model, Protocol;
    EditText SerialNumber, TotalQuantity, AvailableQuantity;
    EditText AssignedDeveloper;

    Spinner BoardFamily, AvailabilityStatus, MaintenanceStatus;

    Button SaveButton;
    ProgressBar LoadingBar;

    ArrayList<String> boardFamilyList = new ArrayList<>();

    ArrayAdapter<String> boardFamilyAdapter;

    String documentId = null;
    boolean isEditing = false;
    boolean isSaving = false;
    boolean familiesLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hardware_inventory_form);

        db = FirebaseFirestore.getInstance();

        HardwareName = findViewById(R.id.HardwareName);
        Model = findViewById(R.id.Model);
        Protocol = findViewById(R.id.Protocol);
        SerialNumber = findViewById(R.id.SerialNumber);

        TotalQuantity = findViewById(R.id.TotalQuantity);
        AvailableQuantity = findViewById(R.id.AvailableQuantity);

        AssignedDeveloper = findViewById(R.id.AssignedDeveloper);

        BoardFamily = findViewById(R.id.BoardFamily);
        AvailabilityStatus = findViewById(R.id.AvailabilityStatus);
        MaintenanceStatus = findViewById(R.id.MaintenanceStatus);

        SaveButton = findViewById(R.id.SaveButton);
        LoadingBar = findViewById(R.id.LoadingBar);

        setupStatusSpinners();
        setupBoardFamilySpinner();

        documentId = getIntent().getStringExtra("documentId");

        if (documentId != null && !documentId.isEmpty()) {
            isEditing = true;
            SaveButton.setText("Update Hardware");
        }

        loadBoardFamilies();

        SaveButton.setOnClickListener(v -> saveHardware());
    }

    private void setupStatusSpinners() {

        String[] availability = {
                "Available",
                "Unavailable"
        };

        ArrayAdapter<String> availabilityAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        availability
                );

        availabilityAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        AvailabilityStatus.setAdapter(availabilityAdapter);

        String[] maintenance = {
                "Good",
                "Under Maintenance",
                "Damaged"
        };

        ArrayAdapter<String> maintenanceAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        maintenance
                );

        maintenanceAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        MaintenanceStatus.setAdapter(maintenanceAdapter);
    }

    private void setupBoardFamilySpinner() {

        boardFamilyAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                boardFamilyList
        );

        boardFamilyAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        BoardFamily.setAdapter(boardFamilyAdapter);
    }

    private void loadBoardFamilies() {

        LoadingBar.setVisibility(View.VISIBLE);
        SaveButton.setEnabled(false);

        db.collection("boardFamilies")
                .whereEqualTo("status", "Active")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    boardFamilyList.clear();

                    for (DocumentSnapshot document : querySnapshot) {

                        String familyName =
                                document.getString("familyName");

                        if (familyName != null &&
                                !familyName.trim().isEmpty()) {

                            boardFamilyList.add(familyName);
                        }
                    }

                    boardFamilyAdapter.notifyDataSetChanged();

                    familiesLoaded = true;

                    if (boardFamilyList.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Please add an active Board Family first.",
                                Toast.LENGTH_LONG
                        ).show();

                    } else if (isEditing) {

                        loadHardwareForEdit();

                    } else {

                        LoadingBar.setVisibility(View.GONE);
                        SaveButton.setEnabled(true);
                    }
                })
                .addOnFailureListener(e -> {

                    LoadingBar.setVisibility(View.GONE);

                    Toast.makeText(
                            this,
                            "Unable to load Board Families: " +
                                    e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void loadHardwareForEdit() {

        db.collection("hardwareInventory")
                .document(documentId)
                .get()
                .addOnSuccessListener(document -> {

                    LoadingBar.setVisibility(View.GONE);

                    if (!document.exists()) {

                        Toast.makeText(
                                this,
                                "Hardware record not found.",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();
                        return;
                    }

                    HardwareName.setText(
                            document.getString("hardwareName")
                    );

                    Model.setText(
                            document.getString("model")
                    );

                    Protocol.setText(
                            document.getString("protocol")
                    );

                    SerialNumber.setText(
                            document.getString("serialNumber")
                    );

                    AssignedDeveloper.setText(
                            document.getString("assignedDeveloper")
                    );

                    Long total = document.getLong("totalQuantity");
                    Long available = document.getLong("availableQuantity");

                    TotalQuantity.setText(
                            total != null ? String.valueOf(total) : ""
                    );

                    AvailableQuantity.setText(
                            available != null ? String.valueOf(available) : ""
                    );

                    selectSpinnerValue(
                            BoardFamily,
                            document.getString("boardFamily")
                    );

                    selectSpinnerValue(
                            AvailabilityStatus,
                            document.getString("availabilityStatus")
                    );

                    selectSpinnerValue(
                            MaintenanceStatus,
                            document.getString("maintenanceStatus")
                    );

                    SaveButton.setEnabled(true);
                })
                .addOnFailureListener(e -> {

                    LoadingBar.setVisibility(View.GONE);

                    Toast.makeText(
                            this,
                            "Unable to load hardware.",
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void selectSpinnerValue(Spinner spinner, String value) {

        if (value == null) {
            return;
        }

        for (int i = 0; i < spinner.getCount(); i++) {

            if (value.equalsIgnoreCase(
                    spinner.getItemAtPosition(i).toString())) {

                spinner.setSelection(i);
                return;
            }
        }
    }

    private void saveHardware() {

        if (isSaving) {
            return;
        }

        if (!familiesLoaded || boardFamilyList.isEmpty()) {
            Toast.makeText(this,
                    "No active Board Family available.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Get input values
        String hardwareName = HardwareName.getText().toString().trim();
        String model = Model.getText().toString().trim();
        String protocol = Protocol.getText().toString().trim();
        String serialNumber = SerialNumber.getText().toString().trim();
        String totalText = TotalQuantity.getText().toString().trim();
        String availableText = AvailableQuantity.getText().toString().trim();
        String assignedDeveloper = AssignedDeveloper.getText().toString().trim();

        // Required field validation
        if (hardwareName.isEmpty()) {
            HardwareName.setError("Enter hardware name");
            HardwareName.requestFocus();
            return;
        }

        if (model.isEmpty()) {
            Model.setError("Enter model");
            Model.requestFocus();
            return;
        }

        if (protocol.isEmpty()) {
            Protocol.setError("Enter protocol");
            Protocol.requestFocus();
            return;
        }

        if (totalText.isEmpty()) {
            TotalQuantity.setError("Enter total quantity");
            TotalQuantity.requestFocus();
            return;
        }

        if (availableText.isEmpty()) {
            AvailableQuantity.setError("Enter available quantity");
            AvailableQuantity.requestFocus();
            return;
        }

        // Validate quantity format
        int total;
        int available;

        try {
            total = Integer.parseInt(totalText);
        } catch (NumberFormatException e) {
            TotalQuantity.setError("Enter a valid whole number");
            TotalQuantity.requestFocus();
            return;
        }

        try {
            available = Integer.parseInt(availableText);
        } catch (NumberFormatException e) {
            AvailableQuantity.setError("Enter a valid whole number");
            AvailableQuantity.requestFocus();
            return;
        }

        // Validate quantity values
        if (total <= 0) {
            TotalQuantity.setError("Total quantity must be greater than 0");
            TotalQuantity.requestFocus();
            return;
        }

        if (available < 0) {
            AvailableQuantity.setError("Quantity cannot be negative");
            AvailableQuantity.requestFocus();
            return;
        }

        if (available > total) {
            AvailableQuantity.setError(
                    "Available quantity cannot exceed total quantity");
            AvailableQuantity.requestFocus();
            return;
        }

        // Validate spinner selections
        if (BoardFamily.getSelectedItem() == null ||
                AvailabilityStatus.getSelectedItem() == null ||
                MaintenanceStatus.getSelectedItem() == null) {

            Toast.makeText(this,
                    "Please select all dropdown values.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String boardFamily = BoardFamily.getSelectedItem().toString();
        String availabilityStatus =
                AvailabilityStatus.getSelectedItem().toString();
        String maintenanceStatus =
                MaintenanceStatus.getSelectedItem().toString();

        // Maintenance status validation
        if (!maintenanceStatus.equals("Good") &&
                availabilityStatus.equals("Available")) {

            Toast.makeText(this,
                    "Hardware under maintenance or damaged cannot be available.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String userId = FirebaseAuth.getInstance().getUid();

        if (userId == null) {
            Toast.makeText(this,
                    "Please login again.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Prepare Firestore data
        Map<String, Object> hardwareData = new HashMap<>();

        hardwareData.put("hardwareName", hardwareName);
        hardwareData.put("model", model);
        hardwareData.put("protocol", protocol);
        hardwareData.put("serialNumber", serialNumber);
        hardwareData.put("assignedDeveloper", assignedDeveloper);

        hardwareData.put("boardFamily", boardFamily);
        hardwareData.put("totalQuantity", total);
        hardwareData.put("availableQuantity", available);

        hardwareData.put("availabilityStatus", availabilityStatus);
        hardwareData.put("maintenanceStatus", maintenanceStatus);

        hardwareData.put("status", "Active");
        hardwareData.put("updatedAt", FieldValue.serverTimestamp());

        isSaving = true;
        SaveButton.setEnabled(false);
        LoadingBar.setVisibility(View.VISIBLE);

        if (isEditing) {

            updateHardware(hardwareData);

        } else {

            hardwareData.put("createdBy", userId);
            hardwareData.put("createdAt", FieldValue.serverTimestamp());

            addHardware(hardwareData);
        }
    }

    private void addHardware(Map<String, Object> hardwareData) {

        db.collection("hardwareInventory")
                .add(hardwareData)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(
                            this,
                            "Hardware added successfully.",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                })
                .addOnFailureListener(e -> showSaveError(e));
    }

    private void updateHardware(Map<String, Object> hardwareData) {

        db.collection("hardwareInventory")
                .document(documentId)
                .update(hardwareData)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            "Hardware updated successfully.",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                })
                .addOnFailureListener(e -> showSaveError(e));
    }

    private void showSaveError(Exception e) {

        isSaving = false;

        SaveButton.setEnabled(true);
        LoadingBar.setVisibility(View.GONE);

        Toast.makeText(
                this,
                "Save failed: " + e.getMessage(),
                Toast.LENGTH_LONG
        ).show();
    }
}
