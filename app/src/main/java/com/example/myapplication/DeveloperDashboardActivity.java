package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.LayoutInflater;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Spinner;
import android.widget.Toast;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.util.ArrayList;
import java.util.Arrays;

public class DeveloperDashboardActivity extends AppCompatActivity {

    Button profileButton, projectsButton, tasksButton, logoutButton,boardFamiliesButton,hardwareInventoryButton;

    FirebaseAuth auth;
    FirebaseFirestore db;

    ListView projectsList;
    TextView emptyMessage;

    ArrayList<Project> projectArrayList;
    ArrayList<Task> taskArrayList;

    ProjectAdapter projectAdapter;
    TaskAdapter taskAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_developer_dashboard);

        profileButton = findViewById(R.id.ProfileButton);
        projectsButton = findViewById(R.id.ProjectsButton);
        tasksButton = findViewById(R.id.TasksButton);
        logoutButton = findViewById(R.id.LogoutButton);
        boardFamiliesButton=findViewById(R.id.BoardFamiliesButton);
        hardwareInventoryButton=findViewById(R.id.HardwareInventoryButton);

        projectsList = findViewById(R.id.ProjectsList);
        emptyMessage = findViewById(R.id.EmptyMessage);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        projectArrayList = new ArrayList<>();
        taskArrayList = new ArrayList<>();

        projectAdapter = new ProjectAdapter(projectArrayList);
        taskAdapter = new TaskAdapter(taskArrayList);

        projectsList.setAdapter(projectAdapter);

        projectsList.setVisibility(View.GONE);
        emptyMessage.setVisibility(View.VISIBLE);
        emptyMessage.setText("Select My Projects or My Assigned Tasks.");

        boardFamiliesButton.setOnClickListener(v -> {
            startActivity(new Intent(DeveloperDashboardActivity.this,
                    BoardFamiliesActivity.class));
        });

        hardwareInventoryButton.setOnClickListener(v -> {
            startActivity(new Intent(
                    DeveloperDashboardActivity.this,
                    HardwareInventoryActivity.class
            ));
        });

        profileButton.setOnClickListener(v -> {
            startActivity(new Intent(
                    DeveloperDashboardActivity.this,
                    ProfileActivity.class
            ));
        });

        projectsButton.setOnClickListener(v -> fetchProjects());

        tasksButton.setOnClickListener(v -> fetchTasks());

        logoutButton.setOnClickListener(v -> logoutUser());
    }

    // CHECK LOGIN AND GET EMAIL
    private String getUserEmail() {

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this,
                    "Please login again",
                    Toast.LENGTH_SHORT).show();

            logoutUser();
            return null;
        }

        String email = auth.getCurrentUser().getEmail();

        if (email == null || email.trim().isEmpty()) {
            Toast.makeText(this,
                    "User email not found",
                    Toast.LENGTH_SHORT).show();

            return null;
        }

        Log.d("DEVELOPER_CHECK",
                "UID: " + auth.getCurrentUser().getUid());

        Log.d("DEVELOPER_CHECK",
                "Email: " + email);

        return email;
    }

    // FETCH MY PROJECTS
    private void fetchProjects() {

        String userEmail = getUserEmail();

        if (userEmail == null) {
            return;
        }

        projectsButton.setEnabled(false);

        db.collection("projects")
                .whereEqualTo("assignedTo", userEmail)
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    projectArrayList.clear();

                    for (DocumentSnapshot document : querySnapshot) {

                        Project project =
                                document.toObject(Project.class);

                        if (project != null) {
                            projectArrayList.add(project);
                        }
                    }

                    projectsList.setAdapter(projectAdapter);
                    projectAdapter.notifyDataSetChanged();

                    if (projectArrayList.isEmpty()) {

                        projectsList.setVisibility(View.GONE);
                        emptyMessage.setVisibility(View.VISIBLE);
                        emptyMessage.setText(
                                "No projects assigned yet."
                        );

                    } else {

                        projectsList.setVisibility(View.VISIBLE);
                        emptyMessage.setVisibility(View.GONE);
                    }

                    projectsButton.setEnabled(true);
                })
                .addOnFailureListener(e -> {

                    projectsButton.setEnabled(true);

                    showFirestoreError("PROJECT_ERROR", e);
                });
    }

    // FETCH MY ASSIGNED TASKS
    private void fetchTasks() {

        String userEmail = getUserEmail();

        if (userEmail == null) {
            return;
        }

        tasksButton.setEnabled(false);

        db.collection("tasks")
                .whereEqualTo("assignedTo", userEmail)
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    taskArrayList.clear();

                    for (DocumentSnapshot document : querySnapshot) {

                        Task task = document.toObject(Task.class);

                        if (task != null) {

                            // Store Firestore document ID
                            // Required for updating task status
                            task.setDocumentId(document.getId());

                            taskArrayList.add(task);
                        }
                    }

                    projectsList.setAdapter(taskAdapter);
                    taskAdapter.notifyDataSetChanged();

                    if (taskArrayList.isEmpty()) {

                        projectsList.setVisibility(View.GONE);
                        emptyMessage.setVisibility(View.VISIBLE);
                        emptyMessage.setText(
                                "No tasks assigned yet."
                        );

                    } else {

                        projectsList.setVisibility(View.VISIBLE);
                        emptyMessage.setVisibility(View.GONE);
                    }

                    tasksButton.setEnabled(true);
                })
                .addOnFailureListener(e -> {

                    tasksButton.setEnabled(true);

                    showFirestoreError("TASK_ERROR", e);
                });
    }

    // DISPLAY FIRESTORE ERRORS
    private void showFirestoreError(String tag, Exception e) {

        Log.e(tag, "Firestore operation failed", e);

        if (e instanceof FirebaseFirestoreException) {

            FirebaseFirestoreException exception =
                    (FirebaseFirestoreException) e;

            Toast.makeText(
                    this,
                    "Firestore: " + exception.getCode(),
                    Toast.LENGTH_LONG
            ).show();

        } else {

            Toast.makeText(
                    this,
                    "Error: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // PROJECT ADAPTER
    private class ProjectAdapter extends ArrayAdapter<Project> {

        ProjectAdapter(ArrayList<Project> projects) {
            super(DeveloperDashboardActivity.this, 0, projects);
        }

        @Override
        public View getView(int position, View convertView,
                            ViewGroup parent) {

            if (convertView == null) {

                convertView = LayoutInflater.from(
                        DeveloperDashboardActivity.this
                ).inflate(
                        R.layout.item_project,
                        parent,
                        false
                );
            }

            Project project = getItem(position);

            TextView projectName =
                    convertView.findViewById(R.id.projectName);

            TextView projectDescription =
                    convertView.findViewById(R.id.projectDescription);

            TextView projectStatus =
                    convertView.findViewById(R.id.projectStatus);

            projectName.setText(project.getProjectName());

            projectDescription.setText(
                    project.getDescription()
            );

            projectStatus.setText(
                    "Status: " + project.getStatus()
            );

            return convertView;
        }
    }

    // TASK ADAPTER
    private class TaskAdapter extends ArrayAdapter<Task> {

        private final String[] statusOptions = {
                "Pending",
                "In Progress",
                "Completed"
        };

        TaskAdapter(ArrayList<Task> tasks) {
            super(DeveloperDashboardActivity.this, 0, tasks);
        }

        @Override
        public View getView(int position, View convertView,
                            ViewGroup parent) {

            if (convertView == null) {

                convertView = LayoutInflater.from(
                        DeveloperDashboardActivity.this
                ).inflate(
                        R.layout.item_task,
                        parent,
                        false
                );
            }

            Task task = getItem(position);

            TextView taskTitle =
                    convertView.findViewById(R.id.taskTitle);

            TextView taskDescription =
                    convertView.findViewById(R.id.taskDescription);

            TextView taskStatus =
                    convertView.findViewById(R.id.taskStatus);

            Spinner statusSpinner =
                    convertView.findViewById(R.id.taskStatusSpinner);

            Button updateButton =
                    convertView.findViewById(R.id.updateTaskButton);

            taskTitle.setText(task.getTaskTitle());

            taskDescription.setText(
                    task.getDescription()
            );

            taskStatus.setText(
                    "Current Status: " + task.getStatus()
            );

            ArrayAdapter<String> spinnerAdapter =
                    new ArrayAdapter<>(
                            DeveloperDashboardActivity.this,
                            android.R.layout.simple_spinner_item,
                            statusOptions
                    );

            spinnerAdapter.setDropDownViewResource(
                    android.R.layout.simple_spinner_dropdown_item
            );

            statusSpinner.setAdapter(spinnerAdapter);

            int selectedPosition = Arrays.asList(statusOptions)
                    .indexOf(normalizeStatus(task.getStatus()));

            if (selectedPosition >= 0) {
                statusSpinner.setSelection(selectedPosition);
            }

            updateButton.setOnClickListener(v -> {

                String selectedStatus =
                        statusSpinner.getSelectedItem().toString();

                updateTaskStatus(task, selectedStatus, updateButton);
            });

            return convertView;
        }
    }

    // NORMALIZE OLD LOWERCASE STATUS VALUES
    private String normalizeStatus(String status) {

        if (status == null) {
            return "Pending";
        }

        if (status.equalsIgnoreCase("pending")) {
            return "Pending";
        }

        if (status.equalsIgnoreCase("in progress")) {
            return "In Progress";
        }

        if (status.equalsIgnoreCase("completed")) {
            return "Completed";
        }

        return "Pending";
    }

    // UPDATE TASK STATUS IN FIRESTORE
    private void updateTaskStatus(Task task,
                                  String newStatus,
                                  Button updateButton) {

        if (auth.getCurrentUser() == null) {
            logoutUser();
            return;
        }

        String documentId = task.getDocumentId();

        if (documentId == null || documentId.isEmpty()) {

            Toast.makeText(this,
                    "Task document ID not found",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        updateButton.setEnabled(false);

        db.collection("tasks")
                .document(documentId)
                .update("status", newStatus)
                .addOnSuccessListener(unused -> {

                    task.setStatus(newStatus);

                    Toast.makeText(
                            DeveloperDashboardActivity.this,
                            "Task status updated successfully",
                            Toast.LENGTH_SHORT
                    ).show();

                    taskAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {

                    updateButton.setEnabled(true);

                    showFirestoreError("UPDATE_TASK_ERROR", e);
                });
    }

    // LOGOUT
    private void logoutUser() {

        auth.signOut();

        Toast.makeText(this,
                "Logged out successfully",
                Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(
                DeveloperDashboardActivity.this,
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
