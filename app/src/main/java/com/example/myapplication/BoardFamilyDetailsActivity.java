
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

public class BoardFamilyDetailsActivity extends AppCompatActivity {

    FirebaseFirestore db;

    TextView FamilyName, Model, Protocol;
    TextView Description, Status, CreatedAt, UpdatedAt;
    TextView EmptyMessage;

    ProgressBar LoadingBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_board_family_details);

        db = FirebaseFirestore.getInstance();

        FamilyName = findViewById(R.id.FamilyName);
        Model = findViewById(R.id.Model);
        Protocol = findViewById(R.id.Protocol);
        Description = findViewById(R.id.Description);
        Status = findViewById(R.id.Status);
        CreatedAt = findViewById(R.id.CreatedAt);
        UpdatedAt = findViewById(R.id.UpdatedAt);

        LoadingBar = findViewById(R.id.LoadingBar);
        EmptyMessage = findViewById(R.id.EmptyMessage);

        String documentId = getIntent().getStringExtra("documentId");

        if (documentId == null || documentId.isEmpty()) {
            showError("Invalid board family ID.");
            return;
        }

        loadBoardDetails(documentId);
    }

    private void loadBoardDetails(String documentId) {

        LoadingBar.setVisibility(View.VISIBLE);

        db.collection("boardFamilies")
                .document(documentId)
                .get()
                .addOnSuccessListener(document -> {

                    LoadingBar.setVisibility(View.GONE);

                    if (!document.exists()) {
                        showError("Board family not found.");
                        return;
                    }

                    FamilyName.setText(
                            "Family Name: " +
                                    getValue(document, "familyName")
                    );

                    Model.setText(
                            "Model: " + getValue(document, "model")
                    );

                    Protocol.setText(
                            "Protocol: " + getValue(document, "protocol")
                    );

                    Description.setText(
                            "Description: " +
                                    getValue(document, "description")
                    );

                    Status.setText(
                            "Status: " + getValue(document, "status")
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
                    showError("Unable to load board family details.");
                });
    }

    private String getValue(DocumentSnapshot document, String field) {

        String value = document.getString(field);

        return value != null && !value.trim().isEmpty()
                ? value
                : "Not specified";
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
