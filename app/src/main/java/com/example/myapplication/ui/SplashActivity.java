package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.myapplication.AdminDashboardActivity;
import com.example.myapplication.DeveloperDashboardActivity;
import com.example.myapplication.LabStaffDashboardActivity;
import com.example.myapplication.LoginActivity;
import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class SplashActivity extends AppCompatActivity {

    ImageView image;

    FirebaseAuth auth;
    FirebaseFirestore db;

    Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        image = findViewById(R.id.splash_image);

        Glide.with(this)
                .load(R.drawable.phone)
                .placeholder(R.mipmap.ic_launcher)
                .into(image);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        handler.postDelayed(() -> checkLoginSession(), 2000);
    }

    private void checkLoginSession() {

        if (auth.getCurrentUser() == null) {
            openLogin();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(document -> {

                    if (isFinishing() || isDestroyed()) return;

                    if (!document.exists()) {
                        auth.signOut();
                        openLogin();
                        return;
                    }

                    String role = document.getString("role");
                    String status = document.getString("status");

                    if (!"active".equalsIgnoreCase(
                            status == null ? "" : status.trim())) {

                        auth.signOut();
                        openLogin();
                        Toast.makeText(this,
                                "Your account is inactive",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    if ("admin".equalsIgnoreCase(role)) {

                        openDashboard(AdminDashboardActivity.class);

                    } else if ("developer".equalsIgnoreCase(role)) {

                        openDashboard(DeveloperDashboardActivity.class);

                    } else if ("lab_staff".equalsIgnoreCase(role)) {

                        openDashboard(LabStaffDashboardActivity.class);

                    } else {

                        auth.signOut();
                        openLogin();
                    }

                })
                .addOnFailureListener(e -> {

                    if (isFinishing() || isDestroyed()) return;

                    Toast.makeText(this,
                            "Connection error. Please try again.",
                            Toast.LENGTH_LONG).show();

                    openLogin();
                });
    }

    private void openLogin() {

        Intent intent = new Intent(
                SplashActivity.this,
                LoginActivity.class
        );

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }

    private void openDashboard(Class<?> dashboardClass) {

        Intent intent = new Intent(
                SplashActivity.this,
                dashboardClass
        );

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}