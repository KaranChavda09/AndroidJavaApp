package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class AdminDashboardActivity extends AppCompatActivity {

    Button viewUsersButton, searchUsersButton,boardFamilyButton,hardwareInventoryButton;
    Button manageStatusButton, logoutButton;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        viewUsersButton = findViewById(R.id.ViewUsersButton);
        searchUsersButton = findViewById(R.id.SearchUsersButton);
        manageStatusButton = findViewById(R.id.ManageStatusButton);
        logoutButton = findViewById(R.id.LogoutButton);
        boardFamilyButton=findViewById(R.id.BoardFamilyButton);
        hardwareInventoryButton=findViewById(R.id.HardwareInventoryButton);

        auth = FirebaseAuth.getInstance();

        viewUsersButton.setOnClickListener(v ->
                openUserList());

        searchUsersButton.setOnClickListener(v ->
                openUserList());

        manageStatusButton.setOnClickListener(v ->
                openUserList());

        logoutButton.setOnClickListener(v ->
                logoutUser());

        boardFamilyButton.setOnClickListener(v->{
            startActivity(new Intent(AdminDashboardActivity.this, AdminBoardFamiliesActivity.class));
        });
        hardwareInventoryButton.setOnClickListener(view -> {
            Intent intent=new Intent(AdminDashboardActivity.this,AdminHardwareInventoryActivity.class);
            startActivity(intent);
        });
    }

    private void openUserList() {
        Intent intent = new Intent(
                AdminDashboardActivity.this,
                AdminUserListActivity.class
        );
        startActivity(intent);
    }

    private void logoutUser() {
        auth.signOut();

        Intent intent = new Intent(
                AdminDashboardActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}