
package com.example.myapplication;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class AdminUserListActivity extends AppCompatActivity {

    EditText searchUsers;
    LinearLayout userContainer;

    FirebaseFirestore db;

    ArrayList<QueryDocumentSnapshot> userData = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_user_list);

        searchUsers = findViewById(R.id.SearchUsers);
        userContainer = findViewById(R.id.UserContainer);

        db = FirebaseFirestore.getInstance();

        loadUsers();

        searchUsers.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                searchUser(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadUsers() {

        db.collection("users")
                .get()
                .addOnSuccessListener(snapshot -> {

                    userData.clear();

                    for (QueryDocumentSnapshot document : snapshot) {
                        userData.add(document);
                    }

                    searchUser(searchUsers.getText().toString());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Error: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void searchUser(String keyword) {

        ArrayList<QueryDocumentSnapshot> filteredUsers =
                new ArrayList<>();

        for (QueryDocumentSnapshot document : userData) {

            String name = document.getString("name");
            String email = document.getString("email");

            if ((name != null && name.toLowerCase()
                    .contains(keyword.toLowerCase())) ||
                    (email != null && email.toLowerCase()
                            .contains(keyword.toLowerCase()))) {

                filteredUsers.add(document);
            }
        }

        displayUsers(filteredUsers);
    }

    private void displayUsers(ArrayList<QueryDocumentSnapshot> users) {

        userContainer.removeViews(2, userContainer.getChildCount() - 2);

        if (users.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No users found.");
            userContainer.addView(empty);
            return;
        }

        for (QueryDocumentSnapshot document : users) {

            String name = document.getString("name");
            String email = document.getString("email");
            String role = document.getString("role");
            String status = document.getString("status");

            TextView userInfo = new TextView(this);

            userInfo.setText(
                    "Name: " + name + "\nEmail: " + email + "\nRole: " + role + "\nStatus: " + status
            );

            userInfo.setTextSize(16);
            userInfo.setPadding(15, 15, 15, 15);

            userContainer.addView(userInfo);

            Button manageButton = new Button(this);
            manageButton.setText("Manage Account Status");

            manageButton.setOnClickListener(v ->
                    showUserDialog(document));

            userContainer.addView(manageButton);

            TextView space = new TextView(this);
            space.setHeight(20);
            userContainer.addView(space);
        }
    }

    private void showUserDialog(QueryDocumentSnapshot document) {

        String userId = document.getId();

        String[] options = {"Active", "Disabled"};

        new AlertDialog.Builder(this)
                .setTitle("Select Account Status")
                .setItems(options, (dialog, which) -> {

                    String newStatus = options[which];

                    db.collection("users")
                            .document(userId)
                            .update("status", newStatus)
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(this,
                                        "Status updated to " + newStatus,
                                        Toast.LENGTH_SHORT).show();

                                loadUsers();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this,
                                            "Update failed: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}