package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class LabStaffDashboardActivity extends AppCompatActivity {

    Button viewProjectsButton,boardFamilyButton,hardwareInventoryButton;
    Button manageTasksButton;
    Button logoutButton;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab_staff_dashboard);

        viewProjectsButton = findViewById(R.id.ViewProjectsButton);
        manageTasksButton = findViewById(R.id.ManageTasksButton);
        logoutButton = findViewById(R.id.LogoutButton);
        boardFamilyButton=findViewById(R.id.BoardFamilyButton);
        hardwareInventoryButton=findViewById(R.id.HardwareInventoryButton);

        auth = FirebaseAuth.getInstance();

        viewProjectsButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LabStaffDashboardActivity.this,
                    ViewProjectsActivity.class
            );
            startActivity(intent);
        });
        hardwareInventoryButton.setOnClickListener(v -> {
            startActivity(new Intent(
                    LabStaffDashboardActivity.this,
                    HardwareInventoryActivity.class
            ));
        });

        boardFamilyButton.setOnClickListener(v -> {
            startActivity(new Intent(LabStaffDashboardActivity.this,
                    BoardFamiliesActivity.class));
        });

        manageTasksButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LabStaffDashboardActivity.this,
                    ManageTasksActivity.class
            );
            startActivity(intent);
        });

        logoutButton.setOnClickListener(v -> logoutUser());
    }

    private void logoutUser() {

        auth.signOut();

        Intent intent = new Intent(
                LabStaffDashboardActivity.this,
                LoginActivity.class
        );

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}
