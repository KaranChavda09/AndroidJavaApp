
package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class AdminHardwareInventoryActivity extends AppCompatActivity {

    FirebaseAuth auth;
    FirebaseFirestore db;

    EditText SearchHardware;
    Button AddHardwareButton;
    ListView HardwareList;
    TextView EmptyMessage, HardwareCount;
    ProgressBar LoadingBar;

    ArrayList<HardwareRecord> hardwareList;
    ArrayList<HardwareRecord> filteredList;

    ArrayAdapter<HardwareRecord> adapter;

    String currentRole = "";
    boolean isSaving = false;
    boolean isArchiving = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_hardware_inventory);

        SearchHardware = findViewById(R.id.SearchHardware);
        AddHardwareButton = findViewById(R.id.AddHardwareButton);
        HardwareList = findViewById(R.id.HardwareList);
        EmptyMessage = findViewById(R.id.EmptyMessage);
        HardwareCount = findViewById(R.id.HardwareCount);
        LoadingBar = findViewById(R.id.LoadingBar);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        hardwareList = new ArrayList<>();
        filteredList = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                filteredList
        );

        HardwareList.setAdapter(adapter);

        AddHardwareButton.setVisibility(View.GONE);

        checkUserRole();

        AddHardwareButton.setOnClickListener(v -> {

            if (currentRole.equals("admin")) {
                showHardwareDialog(null);
            }
        });

        SearchHardware.addTextChangedListener(
                new android.text.TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s, int start,
                            int count, int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s, int start,
                            int before, int count) {

                        filterHardware(s.toString());
                    }

                    @Override
                    public void afterTextChanged(
                            android.text.Editable s) {
                    }
                });

        HardwareList.setOnItemClickListener(
                (parent, view, position, id) -> {

                    HardwareRecord record = filteredList.get(position);

                    showHardwareDetails(record);
                });

        HardwareList.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    HardwareRecord record = filteredList.get(position);

                    if (currentRole.equals("admin")) {

                        showAdminOptions(record);

                    } else {

                        Toast.makeText(
                                this,
                                "You have view-only access.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    return true;
                });
    }

    // CHECK USER ROLE

    private void checkUserRole() {

        if (auth.getCurrentUser() == null) {
            finish();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        LoadingBar.setVisibility(View.VISIBLE);

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(document -> {

                    LoadingBar.setVisibility(View.GONE);

                    if (!document.exists()) {

                        Toast.makeText(
                                this,
                                "User record not found.",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();
                        return;
                    }

                    String role = document.getString("role");
                    String status = document.getString("status");

                    if (role == null || status == null
                            || !status.equalsIgnoreCase("active")) {

                        Toast.makeText(
                                this,
                                "Account is inactive or role is missing.",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();
                        return;
                    }

                    currentRole = role.toLowerCase(Locale.ROOT);

                    if (!currentRole.equals("admin")
                            && !currentRole.equals("developer")
                            && !currentRole.equals("lab_staff")) {

                        Toast.makeText(
                                this,
                                "Access denied.",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();
                        return;
                    }

                    AddHardwareButton.setVisibility(
                            currentRole.equals("admin")
                                    ? View.VISIBLE : View.GONE
                    );

                    fetchHardware();
                })
                .addOnFailureListener(e -> {

                    LoadingBar.setVisibility(View.GONE);

                    Toast.makeText(
                            this,
                            "Unable to verify role: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                    finish();
                });
    }

    // FETCH HARDWARE RECORDS

    private void fetchHardware() {

        LoadingBar.setVisibility(View.VISIBLE);
        HardwareList.setVisibility(View.GONE);
        EmptyMessage.setVisibility(View.GONE);

        db.collection("hardwareInventory")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    hardwareList.clear();

                    for (DocumentSnapshot document : querySnapshot) {

                        HardwareRecord record = new HardwareRecord();

                        record.id = document.getId();

                        record.hardwareName =
                                document.getString("hardwareName");

                        record.model =
                                document.getString("model");

                        record.boardFamily =
                                document.getString("boardFamily");

                        Long total =
                                document.getLong("totalQuantity");

                        Long available =
                                document.getLong("availableQuantity");

                        record.totalQuantity =
                                total == null ? 0 : total.intValue();

                        record.availableQuantity =
                                available == null ? 0 : available.intValue();

                        record.availabilityStatus =
                                document.getString("availabilityStatus");

                        record.maintenanceStatus =
                                document.getString("maintenanceStatus");

                        record.status =
                                document.getString("status");

                        if (record.availabilityStatus == null) {
                            record.availabilityStatus = "Unavailable";
                        }

                        if (record.maintenanceStatus == null) {
                            record.maintenanceStatus = "Not specified";
                        }

                        if (record.status == null) {
                            record.status = "Active";
                        }

                        if (record.hardwareName != null
                                && record.model != null
                                && record.boardFamily != null
                                && !record.status.equalsIgnoreCase(
                                "Archived")) {

                            hardwareList.add(record);
                        }
                    }

                    LoadingBar.setVisibility(View.GONE);

                    filterHardware(
                            SearchHardware.getText().toString()
                    );

                    HardwareCount.setText(
                            "Total Hardware Records: "
                                    + hardwareList.size()
                    );
                })
                .addOnFailureListener(e -> {

                    LoadingBar.setVisibility(View.GONE);

                    HardwareList.setVisibility(View.GONE);
                    EmptyMessage.setVisibility(View.VISIBLE);

                    EmptyMessage.setText(
                            "Unable to load hardware inventory."
                    );

                    Toast.makeText(
                            this,
                            "Firestore error: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // SEARCH HARDWARE

    private void filterHardware(String keyword) {

        filteredList.clear();

        for (HardwareRecord record : hardwareList) {

            String searchText =
                    (record.hardwareName + " "
                            + record.boardFamily + " "
                            + record.model + " "
                            + record.availabilityStatus + " "
                            + record.maintenanceStatus)
                            .toLowerCase(Locale.ROOT);

            if (searchText.contains(
                    keyword.toLowerCase(Locale.ROOT))) {

                filteredList.add(record);
            }
        }

        adapter.notifyDataSetChanged();

        if (filteredList.isEmpty()) {

            HardwareList.setVisibility(View.GONE);
            EmptyMessage.setVisibility(View.VISIBLE);

            EmptyMessage.setText(
                    hardwareList.isEmpty()
                            ? "No hardware available."
                            : "No matching hardware found."
            );

        } else {

            HardwareList.setVisibility(View.VISIBLE);
            EmptyMessage.setVisibility(View.GONE);
        }
    }

    // SHOW HARDWARE DETAILS

    private void showHardwareDetails(HardwareRecord record) {

        new AlertDialog.Builder(this)
                .setTitle(record.hardwareName)
                .setMessage(
                        "Hardware: " + record.hardwareName
                                + "\nBoard Family: " + record.boardFamily
                                + "\nModel: " + record.model
                                + "\nTotal Quantity: " + record.totalQuantity
                                + "\nAvailable Quantity: "
                                + record.availableQuantity
                                + "\nAvailability: "
                                + record.availabilityStatus
                                + "\nMaintenance: "
                                + record.maintenanceStatus
                                + "\nStatus: " + record.status
                                + "\nDocument ID: " + record.id
                )
                .setPositiveButton("OK", null)
                .show();
    }

    // ADMIN OPTIONS

    private void showAdminOptions(HardwareRecord record) {

        if (!currentRole.equals("admin")) {
            return;
        }

        String[] options = {"Edit", "Archive"};

        new AlertDialog.Builder(this)
                .setTitle("Manage Hardware")
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {

                        showHardwareDialog(record);

                    } else {

                        confirmArchive(record);
                    }
                })
                .show();
    }

    // ADD OR EDIT HARDWARE

    private void showHardwareDialog(HardwareRecord record) {

        if (!currentRole.equals("admin")) {
            return;
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText nameInput = new EditText(this);
        nameInput.setHint("Hardware Name");
        nameInput.setSingleLine(true);

        EditText familyInput = new EditText(this);
        familyInput.setHint("Board Family");
        familyInput.setSingleLine(true);

        EditText modelInput = new EditText(this);
        modelInput.setHint("Hardware Model");
        modelInput.setSingleLine(true);

        EditText totalInput = new EditText(this);
        totalInput.setHint("Total Quantity");
        totalInput.setInputType(2);

        EditText availableInput = new EditText(this);
        availableInput.setHint("Available Quantity");
        availableInput.setInputType(2);

        EditText availabilityInput = new EditText(this);
        availabilityInput.setHint("Available / Unavailable");
        availabilityInput.setSingleLine(true);

        EditText maintenanceInput = new EditText(this);
        maintenanceInput.setHint(
                "Good / Under Maintenance / Damaged"
        );

        layout.addView(nameInput);
        layout.addView(familyInput);
        layout.addView(modelInput);
        layout.addView(totalInput);
        layout.addView(availableInput);
        layout.addView(availabilityInput);
        layout.addView(maintenanceInput);

        boolean isEdit = record != null;

        if (isEdit) {

            nameInput.setText(record.hardwareName);
            familyInput.setText(record.boardFamily);
            modelInput.setText(record.model);

            totalInput.setText(
                    String.valueOf(record.totalQuantity)
            );

            availableInput.setText(
                    String.valueOf(record.availableQuantity)
            );

            availabilityInput.setText(record.availabilityStatus);
            maintenanceInput.setText(record.maintenanceStatus);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Edit Hardware" : "Add Hardware")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(
                        isEdit ? "Update" : "Save",
                        null
                )
                .create();

        dialog.setOnShowListener(unused -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String name =
                                nameInput.getText().toString().trim();

                        String family =
                                familyInput.getText().toString().trim();

                        String model =
                                modelInput.getText().toString().trim();

                        String totalText =
                                totalInput.getText().toString().trim();

                        String availableText =
                                availableInput.getText().toString().trim();

                        String availability =
                                availabilityInput.getText().toString().trim();

                        String maintenance =
                                maintenanceInput.getText().toString().trim();

                        // REQUIRED FIELD VALIDATION

                        if (name.isEmpty()
                                || family.isEmpty()
                                || model.isEmpty()
                                || totalText.isEmpty()
                                || availableText.isEmpty()
                                || availability.isEmpty()
                                || maintenance.isEmpty()) {

                            Toast.makeText(
                                    this,
                                    "All fields are required.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        int total;
                        int available;

                        try {

                            total = Integer.parseInt(totalText);
                            available = Integer.parseInt(availableText);

                        } catch (NumberFormatException e) {

                            Toast.makeText(
                                    this,
                                    "Enter valid quantity numbers.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        // QUANTITY VALIDATION

                        if (total <= 0
                                || available < 0
                                || available > total) {

                            Toast.makeText(
                                    this,
                                    "Available quantity must be between 0 and total quantity.",
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        // AVAILABILITY VALIDATION

                        if (!availability.equalsIgnoreCase("Available")
                                && !availability.equalsIgnoreCase(
                                "Unavailable")) {

                            Toast.makeText(
                                    this,
                                    "Enter Available or Unavailable.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        // MAINTENANCE VALIDATION

                        if (!maintenance.equalsIgnoreCase("Good")
                                && !maintenance.equalsIgnoreCase(
                                "Under Maintenance")
                                && !maintenance.equalsIgnoreCase("Damaged")) {

                            Toast.makeText(
                                    this,
                                    "Enter Good, Under Maintenance or Damaged.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        saveHardware(
                                record,
                                name,
                                family,
                                model,
                                total,
                                available,
                                availability,
                                maintenance,
                                dialog
                        );
                    });
        });

        dialog.show();
    }

    // SAVE HARDWARE

    private void saveHardware(
            HardwareRecord record,
            String name,
            String family,
            String model,
            int total,
            int available,
            String availability,
            String maintenance,
            AlertDialog dialog) {

        if (auth.getCurrentUser() == null
                || !currentRole.equals("admin")) {

            Toast.makeText(
                    this,
                    "Admin permission required.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (isSaving) {
            return;
        }

        isSaving = true;

        HashMap<String, Object> data = new HashMap<>();

        data.put("hardwareName", name);
        data.put("boardFamily", family);
        data.put("model", model);
        data.put("totalQuantity", total);
        data.put("availableQuantity", available);
        data.put("availabilityStatus", availability);
        data.put("maintenanceStatus", maintenance);

        data.put(
                "updatedAt",
                FieldValue.serverTimestamp()
        );

        if (record == null) {

            data.put("status", "Active");

            data.put(
                    "createdBy",
                    auth.getCurrentUser().getUid()
            );

            data.put(
                    "createdAt",
                    FieldValue.serverTimestamp()
            );

            db.collection("hardwareInventory")
                    .add(data)
                    .addOnSuccessListener(reference -> {

                        isSaving = false;
                        dialog.dismiss();

                        Toast.makeText(
                                this,
                                "Hardware added successfully.",
                                Toast.LENGTH_SHORT
                        ).show();

                        fetchHardware();
                    })
                    .addOnFailureListener(e -> {

                        isSaving = false;

                        Toast.makeText(
                                this,
                                "Save failed: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    });

        } else {

            db.collection("hardwareInventory")
                    .document(record.id)
                    .update(data)
                    .addOnSuccessListener(unused -> {

                        isSaving = false;
                        dialog.dismiss();

                        Toast.makeText(
                                this,
                                "Hardware updated successfully.",
                                Toast.LENGTH_SHORT
                        ).show();

                        fetchHardware();
                    })
                    .addOnFailureListener(e -> {

                        isSaving = false;

                        Toast.makeText(
                                this,
                                "Update failed: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    });
        }
    }

    // CONFIRM ARCHIVE

    private void confirmArchive(HardwareRecord record) {

        if (!currentRole.equals("admin")) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Archive Hardware")
                .setMessage(
                        "Are you sure you want to archive "
                                + record.hardwareName + "?"
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Archive", (dialog, which) -> {

                    if (!currentRole.equals("admin")
                            || auth.getCurrentUser() == null) {
                        return;
                    }

                    if (isArchiving) {
                        return;
                    }

                    isArchiving = true;

                    db.collection("hardwareInventory")
                            .document(record.id)
                            .update(
                                    "status", "Archived",
                                    "updatedAt",
                                    FieldValue.serverTimestamp()
                            )
                            .addOnSuccessListener(unused -> {

                                isArchiving = false;

                                Toast.makeText(
                                        this,
                                        "Hardware archived successfully.",
                                        Toast.LENGTH_SHORT
                                ).show();

                                fetchHardware();
                            })
                            .addOnFailureListener(e -> {

                                isArchiving = false;

                                Toast.makeText(
                                        this,
                                        "Archive failed: " + e.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            });
                })
                .show();
    }

    // HARDWARE RECORD MODEL

    private static class HardwareRecord {

        String id;
        String hardwareName;
        String model;
        String boardFamily;

        int totalQuantity;
        int availableQuantity;

        String availabilityStatus;
        String maintenanceStatus;
        String status;

        @Override
        public String toString() {

            return "Hardware: " + hardwareName
                    + "\nBoard Family: " + boardFamily
                    + "\nModel: " + model
                    + "\nTotal Quantity: " + totalQuantity
                    + "\nAvailable Quantity: " + availableQuantity
                    + "\nAvailability: " + availabilityStatus
                    + "\nMaintenance: " + maintenanceStatus;
        }
    }
}
