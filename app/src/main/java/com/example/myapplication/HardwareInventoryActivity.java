
package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Collections;

public class HardwareInventoryActivity extends AppCompatActivity {

    FirebaseFirestore db;

    ListView hardwareList;
    TextView emptyMessage;
    TextView TotalHardwareCount, AvailableHardwareCount;
    ProgressBar loadingBar;
    Button AddHardwareButton;

    EditText SearchHardware;
    Spinner AvailabilityFilter, MaintenanceFilter;

    ArrayList<String> hardwareItems = new ArrayList<>();
    ArrayList<String> allHardwareItems = new ArrayList<>();

    ArrayList<String> availabilityList = new ArrayList<>();
    ArrayList<String> maintenanceList = new ArrayList<>();

    ArrayList<String> hardwareIds = new ArrayList<>();
    ArrayList<String> allHardwareIds = new ArrayList<>();

    ArrayAdapter<String> adapter;
    ArrayAdapter<String> availabilityAdapter;
    ArrayAdapter<String> maintenanceAdapter;

    boolean isAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hardware_inventory);

        db = FirebaseFirestore.getInstance();

        hardwareList = findViewById(R.id.HardwareList);
        emptyMessage = findViewById(R.id.EmptyMessage);
        loadingBar = findViewById(R.id.LoadingBar);
        AddHardwareButton = findViewById(R.id.AddHardwareButton);

        TotalHardwareCount = findViewById(R.id.TotalHardwareCount);
        AvailableHardwareCount = findViewById(R.id.AvailableHardwareCount);

        SearchHardware = findViewById(R.id.SearchHardware);
        AvailabilityFilter = findViewById(R.id.AvailabilityFilter);
        MaintenanceFilter = findViewById(R.id.MaintenanceFilter);
        AddHardwareButton.setVisibility(View.GONE);

        AddHardwareButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HardwareInventoryActivity.this,
                    HardwareInventoryFormActivity.class
            );

            startActivity(intent);
        });

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                hardwareItems
        );

        hardwareList.setAdapter(adapter);

        availabilityList.add("All Availability");
        availabilityAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                availabilityList
        );

        availabilityAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        AvailabilityFilter.setAdapter(availabilityAdapter);

        maintenanceList.add("All Maintenance");
        maintenanceAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                maintenanceList
        );

        maintenanceAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        MaintenanceFilter.setAdapter(maintenanceAdapter);

        checkAdminRole();

        SearchHardware.addTextChangedListener(new android.text.TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                filterHardware();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        AvailabilityFilter.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {
                        filterHardware();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );

        MaintenanceFilter.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {
                        filterHardware();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );

        // Open hardware details
        hardwareList.setOnItemClickListener((parent, view, position, id) -> {

            if (position < 0 || position >= hardwareIds.size()) {
                return;
            }

            Intent intent = new Intent(
                    HardwareInventoryActivity.this,
                    HardwareDetailsActivity.class
            );

            intent.putExtra("documentId", hardwareIds.get(position));

            startActivity(intent);
        });

        // Admin-only archive
        hardwareList.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    if (!isAdmin) {
                        Toast.makeText(
                                this,
                                "Only Admin can archive hardware",
                                Toast.LENGTH_SHORT
                        ).show();

                        return true;
                    }

                    if (position >= 0 && position < hardwareIds.size()) {
                        confirmArchive(hardwareIds.get(position));
                    }

                    return true;
                }
        );

        fetchHardwareInventory();
    }

    private void checkAdminRole() {

        String userId = FirebaseAuth.getInstance().getUid();

        if (userId == null) {
            isAdmin = false;
            return;
        }

        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(document -> {

                    String role = document.getString("role");
                    String status = document.getString("status");

                    isAdmin = document.exists()
                            && "admin".equalsIgnoreCase(role)
                            && "active".equalsIgnoreCase(status);
                    AddHardwareButton.setVisibility(
                            isAdmin ? View.VISIBLE : View.GONE
                    );
                })
                .addOnFailureListener(e -> {
                    isAdmin = false;
                    AddHardwareButton.setVisibility(View.GONE);

                    Toast.makeText(
                            this,
                            "Unable to verify Admin permission",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }


    private void fetchHardwareInventory() {

        loadingBar.setVisibility(View.VISIBLE);
        hardwareList.setVisibility(View.GONE);
        emptyMessage.setVisibility(View.GONE);

        db.collection("hardwareInventory")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    allHardwareItems.clear();
                    allHardwareIds.clear();

                    HashSet<String> availabilitySet = new HashSet<>();
                    HashSet<String> maintenanceSet = new HashSet<>();

                    int total = 0;
                    int available = 0;

                    for (DocumentSnapshot document : querySnapshot) {

                        String hardwareName =
                                document.getString("hardwareName");

                        String model =
                                document.getString("model");

                        String boardFamily =
                                document.getString("boardFamily");

                        String status =
                                document.getString("status");

                        Long totalQuantity =
                                document.getLong("totalQuantity");

                        Long availableQuantity =
                                document.getLong("availableQuantity");

                        String availabilityStatus =
                                document.getString("availabilityStatus");

                        String maintenanceStatus =
                                document.getString("maintenanceStatus");

                        // Provide fallback values instead of hiding records.
                        if (hardwareName == null || hardwareName.trim().isEmpty()) {
                            hardwareName = "Not specified";
                        }

                        if (model == null || model.trim().isEmpty()) {
                            model = "Not specified";
                        }

                        if (boardFamily == null || boardFamily.trim().isEmpty()) {
                            boardFamily = "Not specified";
                        }

                        if (status == null || status.trim().isEmpty()) {
                            status = "Unknown";
                        }

                        if (availabilityStatus == null) {
                            availabilityStatus = "Not specified";
                        }

                        if (maintenanceStatus == null) {
                            maintenanceStatus = "Not specified";
                        }

                        total++;

                        if ("Available".equalsIgnoreCase(availabilityStatus)) {
                            available++;
                        }

                        String item =
                                "Hardware: " + hardwareName +
                                        "\nModel: " + model +
                                        "\nBoard Family: " + boardFamily +
                                        "\nTotal Quantity: " +
                                        (totalQuantity != null ? totalQuantity : 0) +
                                        "\nAvailable Quantity: " +
                                        (availableQuantity != null ? availableQuantity : 0) +
                                        "\nAvailability: " + availabilityStatus +
                                        "\nMaintenance Status: " + maintenanceStatus +
                                        "\nRecord Status: " + status;

                        allHardwareItems.add(item);
                        allHardwareIds.add(document.getId());

                        availabilitySet.add(availabilityStatus);
                        maintenanceSet.add(maintenanceStatus);
                    }

                    TotalHardwareCount.setText(String.valueOf(total));

                    AvailableHardwareCount.setText(
                            String.valueOf(available)
                    );

                    availabilityList.clear();
                    availabilityList.add("All Availability");

                    ArrayList<String> sortedAvailability =
                            new ArrayList<>(availabilitySet);

                    Collections.sort(sortedAvailability);
                    availabilityList.addAll(sortedAvailability);

                    maintenanceList.clear();
                    maintenanceList.add("All Maintenance");

                    ArrayList<String> sortedMaintenance =
                            new ArrayList<>(maintenanceSet);

                    Collections.sort(sortedMaintenance);
                    maintenanceList.addAll(sortedMaintenance);

                    availabilityAdapter.notifyDataSetChanged();
                    maintenanceAdapter.notifyDataSetChanged();

                    loadingBar.setVisibility(View.GONE);

                    filterHardware();

                    Toast.makeText(
                            this,
                            "Hardware records loaded: " + total,
                            Toast.LENGTH_SHORT
                    ).show();

                })
                .addOnFailureListener(e -> {

                    loadingBar.setVisibility(View.GONE);
                    hardwareList.setVisibility(View.GONE);

                    emptyMessage.setVisibility(View.VISIBLE);

                    emptyMessage.setText(
                            "Unable to load hardware inventory."
                    );

                    Toast.makeText(
                            this,
                            "Firestore Error: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }


    private void filterHardware() {

        String searchText = SearchHardware.getText()
                .toString().trim().toLowerCase();

        String selectedAvailability =
                AvailabilityFilter.getSelectedItem() != null
                        ? AvailabilityFilter.getSelectedItem().toString()
                        : "All Availability";

        String selectedMaintenance =
                MaintenanceFilter.getSelectedItem() != null
                        ? MaintenanceFilter.getSelectedItem().toString()
                        : "All Maintenance";

        hardwareItems.clear();
        hardwareIds.clear();

        for (int i = 0; i < allHardwareItems.size(); i++) {

            String item = allHardwareItems.get(i);
            String lowerItem = item.toLowerCase();

            boolean matchesSearch =
                    lowerItem.contains(searchText);

            boolean matchesAvailability =
                    selectedAvailability.equals("All Availability") ||
                            lowerItem.contains(
                                    "availability: " +
                                            selectedAvailability.toLowerCase()
                            );

            boolean matchesMaintenance =
                    selectedMaintenance.equals("All Maintenance") ||
                            lowerItem.contains(
                                    "maintenance status: " +
                                            selectedMaintenance.toLowerCase()
                            );

            if (matchesSearch &&
                    matchesAvailability &&
                    matchesMaintenance) {

                hardwareItems.add(item);
                hardwareIds.add(allHardwareIds.get(i));
            }
        }

        adapter.notifyDataSetChanged();

        if (hardwareItems.isEmpty()) {

            hardwareList.setVisibility(View.GONE);
            emptyMessage.setVisibility(View.VISIBLE);

            emptyMessage.setText(
                    allHardwareItems.isEmpty()
                            ? "No hardware inventory found."
                            : "No matching hardware records found."
            );

        } else {

            hardwareList.setVisibility(View.VISIBLE);
            emptyMessage.setVisibility(View.GONE);
        }
    }

    private void confirmArchive(String documentId) {

        new AlertDialog.Builder(this)
                .setTitle("Archive Hardware")
                .setMessage(
                        "Are you sure you want to archive this hardware?"
                )
                .setPositiveButton(
                        "Yes, Archive",
                        (dialog, which) -> archiveHardware(documentId)
                )
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void archiveHardware(String documentId) {

        db.collection("hardwareInventory")
                .document(documentId)
                .update(
                        "status", "Archived",
                        "updatedAt", FieldValue.serverTimestamp()
                )
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            "Hardware archived successfully",
                            Toast.LENGTH_SHORT
                    ).show();

                    fetchHardwareInventory();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Archive failed: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (db != null) {
            fetchHardwareInventory();
        }
    }
}
