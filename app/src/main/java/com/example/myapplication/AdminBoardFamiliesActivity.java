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

public class AdminBoardFamiliesActivity extends AppCompatActivity {

    FirebaseAuth auth;
    FirebaseFirestore db;

    EditText SearchBoard;
    Button AddBoardButton;
    ListView BoardList;
    TextView EmptyMessage, BoardCount;
    ProgressBar LoadingBar;

    ArrayList<BoardRecord> boardList;
    ArrayList<BoardRecord> filteredList;

    ArrayAdapter<BoardRecord> adapter;

    String currentRole = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_board_families);

        SearchBoard = findViewById(R.id.SearchBoard);
        AddBoardButton = findViewById(R.id.AddBoardButton);
        BoardList = findViewById(R.id.BoardList);
        EmptyMessage = findViewById(R.id.EmptyMessage);
        BoardCount = findViewById(R.id.BoardCount);
        LoadingBar = findViewById(R.id.LoadingBar);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        boardList = new ArrayList<>();
        filteredList = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                filteredList
        );

        BoardList.setAdapter(adapter);

        checkUserRole();

        AddBoardButton.setOnClickListener(v -> {
            if (currentRole.equals("admin")) {
                showBoardDialog(null);
            }
        });

        SearchBoard.addTextChangedListener(new android.text.TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                filterBoards(s.toString());
            }

            @Override
            public void afterTextChanged(
                    android.text.Editable s) {}
        });

        BoardList.setOnItemClickListener((parent, view, position, id) -> {
            BoardRecord record = filteredList.get(position);
            showBoardDetails(record);
        });

        BoardList.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    BoardRecord record = filteredList.get(position);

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
                }
        );
    }

    // CHECK USER ROLE FROM FIRESTORE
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

                    currentRole = document.getString("role");

                    if (currentRole == null) {
                        finish();
                        return;
                    }

                    currentRole = currentRole.toLowerCase(Locale.ROOT);

                    if (!currentRole.equals("admin")
                            && !currentRole.equals("lab_staff")) {

                        Toast.makeText(
                                this,
                                "Access denied.",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();
                        return;
                    }

                    // Lab Staff has read-only access for now.
                    AddBoardButton.setVisibility(
                            currentRole.equals("admin")
                                    ? View.VISIBLE : View.GONE
                    );

                    fetchBoardFamilies();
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

    // FETCH BOARD FAMILIES
    private void fetchBoardFamilies() {

        LoadingBar.setVisibility(View.VISIBLE);
        BoardList.setVisibility(View.GONE);
        EmptyMessage.setVisibility(View.GONE);

        db.collection("boardFamilies")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    boardList.clear();

                    for (DocumentSnapshot document : querySnapshot) {

                        BoardRecord record = new BoardRecord();

                        record.id = document.getId();
                        record.familyName =
                                document.getString("familyName");
                        record.model =
                                document.getString("model");
                        record.protocol =
                                document.getString("protocol");
                        record.status =
                                document.getString("status");

                        if (record.status == null) {
                            record.status = "Active";
                        }

                        if (record.familyName != null
                                && record.model != null
                                && record.protocol != null) {

                            boardList.add(record);
                        }
                    }

                    LoadingBar.setVisibility(View.GONE);

                    filterBoards(SearchBoard.getText().toString());

                    BoardCount.setText(
                            "Total Board Families: " + boardList.size()
                    );
                })
                .addOnFailureListener(e -> {

                    LoadingBar.setVisibility(View.GONE);
                    BoardList.setVisibility(View.GONE);
                    EmptyMessage.setVisibility(View.VISIBLE);

                    EmptyMessage.setText(
                            "Unable to load board families."
                    );

                    Toast.makeText(
                            this,
                            "Firestore error: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // SEARCH BOARD FAMILIES
    private void filterBoards(String keyword) {

        filteredList.clear();

        for (BoardRecord record : boardList) {

            String searchText =
                    (record.familyName + " "
                            + record.model + " "
                            + record.protocol).toLowerCase(Locale.ROOT);

            if (searchText.contains(
                    keyword.toLowerCase(Locale.ROOT))) {

                filteredList.add(record);
            }
        }

        adapter.notifyDataSetChanged();

        if (filteredList.isEmpty()) {
            BoardList.setVisibility(View.GONE);
            EmptyMessage.setVisibility(View.VISIBLE);
            EmptyMessage.setText(
                    boardList.isEmpty()
                            ? "No board families available."
                            : "No matching board families found."
            );
        } else {
            BoardList.setVisibility(View.VISIBLE);
            EmptyMessage.setVisibility(View.GONE);
        }
    }

    // DISPLAY BOARD DETAILS
    private void showBoardDetails(BoardRecord record) {

        new AlertDialog.Builder(this)
                .setTitle(record.familyName)
                .setMessage(
                        "Family Name: " + record.familyName
                                + "\nModel: " + record.model
                                + "\nProtocol: " + record.protocol
                                + "\nStatus: " + record.status
                                + "\nDocument ID: " + record.id
                )
                .setPositiveButton("OK", null)
                .show();
    }

    // ADMIN OPTIONS
    private void showAdminOptions(BoardRecord record) {

        String[] options = {"Edit", "Archive"};

        new AlertDialog.Builder(this)
                .setTitle("Manage Board Family")
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {
                        showBoardDialog(record);
                    } else {
                        confirmArchive(record);
                    }
                })
                .show();
    }

    // ADD OR EDIT BOARD FAMILY
    private void showBoardDialog(BoardRecord record) {



        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText familyInput = new EditText(this);
        familyInput.setHint("Board family name");

        EditText modelInput = new EditText(this);
        modelInput.setHint("Board model");

        EditText protocolInput = new EditText(this);
        protocolInput.setHint("Communication protocol");

        layout.addView(familyInput);
        layout.addView(modelInput);
        layout.addView(protocolInput);

        boolean isEdit = record != null;

        if (isEdit) {
            familyInput.setText(record.familyName);
            modelInput.setText(record.model);
            protocolInput.setText(record.protocol);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit
                        ? "Edit Board Family"
                        : "Add Board Family")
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

                        String family =
                                familyInput.getText().toString().trim();

                        String model =
                                modelInput.getText().toString().trim();

                        String protocol =
                                protocolInput.getText().toString().trim();

                        if (family.isEmpty()
                                || model.isEmpty()
                                || protocol.isEmpty()) {

                            Toast.makeText(
                                    this,
                                    "All fields are required.",
                                    Toast.LENGTH_SHORT
                            ).show();
                            return;
                        }

                        saveBoardFamily(
                                record,
                                family,
                                model,
                                protocol,
                                dialog
                        );
                    });
        });

        dialog.show();


        String family = familyInput.getText().toString().trim();
        String model = modelInput.getText().toString().trim();
        String protocol = protocolInput.getText().toString().trim();

// 1. Validate Board Family Name
        if (family.isEmpty()) {
            familyInput.setError("Enter board family name.");
            familyInput.requestFocus();
            return;
        }

// 2. Validate Model
        if (model.isEmpty()) {
            modelInput.setError("Enter board model.");
            modelInput.requestFocus();
            return;
        }

// 3. Validate Protocol
        if (protocol.isEmpty()) {
            protocolInput.setError("Enter communication protocol.");
            protocolInput.requestFocus();
            return;
        }

// Clear previous errors
        familyInput.setError(null);
        modelInput.setError(null);
        protocolInput.setError(null);

// Save only after successful validation
        saveBoardFamily(
                record,
                family,
                model,
                protocol,
                dialog
        );

    }

    // SAVE BOARD FAMILY
    private void saveBoardFamily(
            BoardRecord record,
            String family,
            String model,
            String protocol,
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

        HashMap<String, Object> data = new HashMap<>();

        data.put("familyName", family);
        data.put("model", model);
        data.put("protocol", protocol);
        data.put("updatedAt", FieldValue.serverTimestamp());

        if (record == null) {

            data.put("status", "Active");
            data.put("createdBy", auth.getCurrentUser().getUid());
            data.put("createdAt", FieldValue.serverTimestamp());

            db.collection("boardFamilies")
                    .add(data)
                    .addOnSuccessListener(reference -> {
                        dialog.dismiss();
                        Toast.makeText(
                                this,
                                "Board family added successfully.",
                                Toast.LENGTH_SHORT
                        ).show();
                        fetchBoardFamilies();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(
                                    this,
                                    "Save failed: " + e.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show()
                    );

        } else {

            db.collection("boardFamilies")
                    .document(record.id)
                    .update(data)
                    .addOnSuccessListener(unused -> {
                        dialog.dismiss();
                        Toast.makeText(
                                this,
                                "Board family updated.",
                                Toast.LENGTH_SHORT
                        ).show();
                        fetchBoardFamilies();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(
                                    this,
                                    "Update failed: " + e.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show()
                    );
        }
    }

    // CONFIRM BEFORE ARCHIVING
    private void confirmArchive(BoardRecord record) {

        new AlertDialog.Builder(this)
                .setTitle("Archive Board Family")
                .setMessage(
                        "Are you sure you want to archive "
                                + record.familyName + "?"
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Archive", (dialog, which) -> {

                    db.collection("boardFamilies")
                            .document(record.id)
                            .update(
                                    "status", "Archived",
                                    "updatedAt",
                                    FieldValue.serverTimestamp()
                            )
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(
                                        this,
                                        "Board family archived.",
                                        Toast.LENGTH_SHORT
                                ).show();
                                fetchBoardFamilies();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(
                                            this,
                                            "Archive failed: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show()
                            );
                })
                .show();
    }

    // BOARD RECORD MODEL
    private static class BoardRecord {

        String id;
        String familyName;
        String model;
        String protocol;
        String status;

        @Override
        public String toString() {

            return "Family: " + familyName
                    + "\nModel: " + model
                    + "\nProtocol: " + protocol
                    + "\nStatus: " + status;
        }
    }
}
