
package com.example.myapplication;

import android.os.Bundle;
import android.content.Intent;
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
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

public class BoardFamiliesActivity extends AppCompatActivity {

    FirebaseFirestore db;

    ListView BoardList;
    TextView EmptyMessage;
    TextView TotalBoardCount, ActiveBoardCount;
    Button AddBoardButton;
    ProgressBar LoadingBar;
    EditText SearchBoard;
    Spinner ProtocolFilter;

    ArrayList<String> boardList = new ArrayList<>();
    ArrayList<String> allBoardList = new ArrayList<>();
    ArrayList<String> boardIds = new ArrayList<>();
    ArrayList<String> allBoardIds = new ArrayList<>();
    ArrayList<String> protocolList = new ArrayList<>();

    ArrayAdapter<String> adapter;
    ArrayAdapter<String> protocolAdapter;

    boolean isAdmin = false;
    boolean isLoading = false;
    boolean isArchiveInProgress = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_board_families);

        db = FirebaseFirestore.getInstance();

        BoardList = findViewById(R.id.BoardList);
        EmptyMessage = findViewById(R.id.EmptyMessage);
        LoadingBar = findViewById(R.id.LoadingBar);

        TotalBoardCount = findViewById(R.id.TotalBoardCount);
        ActiveBoardCount = findViewById(R.id.ActiveBoardCount);

        SearchBoard = findViewById(R.id.SearchBoard);
        ProtocolFilter = findViewById(R.id.ProtocolFilter);
        AddBoardButton = findViewById(R.id.AddBoardButton);

        AddBoardButton.setVisibility(View.GONE);

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                boardList
        );

        BoardList.setAdapter(adapter);

        protocolList.add("All Protocols");

        protocolAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                protocolList
        );

        protocolAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        ProtocolFilter.setAdapter(protocolAdapter);

        checkAdminRole();

        SearchBoard.addTextChangedListener(new android.text.TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                filterBoardFamilies();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        ProtocolFilter.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {
                        filterBoardFamilies();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );

        // Open complete board family details
        BoardList.setOnItemClickListener((parent, view, position, id) -> {

            if (position < 0 || position >= boardIds.size()) {
                return;
            }

            Intent intent = new Intent(
                    BoardFamiliesActivity.this,
                    BoardFamilyDetailsActivity.class
            );

            intent.putExtra("documentId", boardIds.get(position));

            startActivity(intent);
        });

        // Admin-only archive
        BoardList.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    if (!isAdmin) {
                        Toast.makeText(
                                this,
                                "Only Admin can archive board families",
                                Toast.LENGTH_SHORT
                        ).show();

                        return true;
                    }

                    if (position >= 0 && position < boardIds.size()) {
                        confirmArchive(boardIds.get(position));
                    }

                    return true;
                }
        );
    }

    private void showLoading() {

        isLoading = true;

        LoadingBar.setVisibility(View.VISIBLE);
        BoardList.setVisibility(View.GONE);
        EmptyMessage.setVisibility(View.GONE);
    }

    private void hideLoading() {

        isLoading = false;

        LoadingBar.setVisibility(View.GONE);
    }
    private boolean isInternetAvailable() {

        ConnectivityManager cm = (ConnectivityManager)
                getSystemService(Context.CONNECTIVITY_SERVICE);

        if (cm == null) {
            return false;
        }

        NetworkInfo networkInfo = cm.getActiveNetworkInfo();

        return networkInfo != null && networkInfo.isConnected();
    }

    private void checkAdminRole() {

        String userId = FirebaseAuth.getInstance().getUid();

        if (userId == null) {
            isAdmin = false;
            AddBoardButton.setVisibility(View.GONE);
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

                    AddBoardButton.setVisibility(
                            isAdmin ? View.VISIBLE : View.GONE
                    );

                    if (isAdmin) {
                        AddBoardButton.setOnClickListener(v -> {
                            Intent intent = new Intent(
                                    this,
                                    BoardFamilyFormActivity.class
                            );
                            startActivity(intent);
                        });
                    }
                })
                .addOnFailureListener(e -> {
                    isAdmin = false;
                    AddBoardButton.setVisibility(View.GONE);

                    Toast.makeText(
                            this,
                            "Unable to verify Admin permission",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }


    private void fetchBoardFamilies() {

        if (isLoading) {
            return;
        }

        showLoading();

        db.collection("boardFamilies")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    hideLoading();

                    allBoardList.clear();
                    allBoardIds.clear();

                    HashSet<String> protocols = new HashSet<>();

                    int total = 0;
                    int active = 0;

                    for (DocumentSnapshot document : querySnapshot) {

                        String familyName =
                                document.getString("familyName");

                        String model =
                                document.getString("model");

                        String protocol =
                                document.getString("protocol");

                        String status =
                                document.getString("status");

                        // Skip records without essential fields.
                        if (familyName == null || familyName.trim().isEmpty()
                                || model == null || model.trim().isEmpty()) {
                            continue;
                        }

                        // Show records with missing protocol too.
                        if (protocol == null || protocol.trim().isEmpty()) {
                            protocol = "Not Specified";
                        }

                        if (status == null || status.trim().isEmpty()) {
                            status = "Unknown";
                        }

                        total++;

                        if ("Active".equalsIgnoreCase(status)) {
                            active++;
                        }

                        String details =
                                "Board Family: " + familyName +
                                        "\nModel: " + model +
                                        "\nProtocol: " + protocol +
                                        "\nStatus: " + status;

                        allBoardList.add(details);

                        allBoardIds.add(document.getId());

                        protocols.add(protocol);
                    }

                    // Update summary counts.
                    TotalBoardCount.setText(String.valueOf(total));
                    ActiveBoardCount.setText(String.valueOf(active));

                    // Update protocol filter.
                    protocolList.clear();
                    protocolList.add("All Protocols");

                    ArrayList<String> sortedProtocols =
                            new ArrayList<>(protocols);

                    Collections.sort(sortedProtocols);

                    protocolList.addAll(sortedProtocols);

                    protocolAdapter.notifyDataSetChanged();

                    // Apply search and protocol filters.
                    filterBoardFamilies();

                })
                .addOnFailureListener(e -> {

                    hideLoading();

                    BoardList.setVisibility(View.GONE);
                    EmptyMessage.setVisibility(View.VISIBLE);

                    EmptyMessage.setText(
                            isInternetAvailable()
                                    ? "Unable to load board families. Please try again."
                                    : "No internet connection. Please reconnect."
                    );

                    Toast.makeText(
                            this,
                            "Loading failed: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                });
    }


    private void filterBoardFamilies() {

        String searchText = SearchBoard.getText()
                .toString().trim().toLowerCase();

        String selectedProtocol =
                ProtocolFilter.getSelectedItem() != null
                        ? ProtocolFilter.getSelectedItem().toString()
                        : "All Protocols";

        boardList.clear();
        boardIds.clear();

        for (int i = 0; i < allBoardList.size(); i++) {

            String board = allBoardList.get(i);
            String lowerBoard = board.toLowerCase();

            boolean matchesSearch =
                    lowerBoard.contains(searchText);

            boolean matchesProtocol =
                    selectedProtocol.equals("All Protocols") ||
                            lowerBoard.contains(
                                    "protocol: " +
                                            selectedProtocol.toLowerCase()
                            );

            if (matchesSearch && matchesProtocol) {
                boardList.add(board);
                boardIds.add(allBoardIds.get(i));
            }
        }

        adapter.notifyDataSetChanged();

        if (boardList.isEmpty()) {

            BoardList.setVisibility(View.GONE);
            EmptyMessage.setVisibility(View.VISIBLE);

            EmptyMessage.setText(
                    allBoardList.isEmpty()
                            ? "No board families available yet."
                            : "No matching board families found."
            );

        } else {
            BoardList.setVisibility(View.VISIBLE);
            EmptyMessage.setVisibility(View.GONE);
        }
    }

    private void confirmArchive(String documentId) {

        new AlertDialog.Builder(this)
                .setTitle("Archive Board Family")
                .setMessage(
                        "Are you sure you want to archive this board family?"
                )
                .setPositiveButton("Yes, Archive",
                        (dialog, which) -> archiveBoardFamily(documentId))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void archiveBoardFamily(String documentId) {

        if (isArchiveInProgress) {
            return;
        }

        isArchiveInProgress = true;

        LoadingBar.setVisibility(View.VISIBLE);

        if (!isInternetAvailable()) {

            Toast.makeText(
                    this,
                    "No internet connection. Archive will sync when connected.",
                    Toast.LENGTH_LONG
            ).show();
        }

        db.collection("boardFamilies")
                .document(documentId)
                .update(
                        "status", "Archived",
                        "updatedAt", FieldValue.serverTimestamp()
                )
                .addOnSuccessListener(unused -> {

                    isArchiveInProgress = false;

                    LoadingBar.setVisibility(View.GONE);

                    Toast.makeText(
                            this,
                            "Board family archived successfully",
                            Toast.LENGTH_SHORT
                    ).show();

                    fetchBoardFamilies();

                })
                .addOnFailureListener(e -> {

                    isArchiveInProgress = false;

                    LoadingBar.setVisibility(View.GONE);

                    Toast.makeText(
                            this,
                            "Archive failed: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (db != null) {
            fetchBoardFamilies();
        }
    }
}
