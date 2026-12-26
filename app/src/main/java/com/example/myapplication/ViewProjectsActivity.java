
package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ViewProjectsActivity extends AppCompatActivity {

    RecyclerView projectsRecyclerView;
    ProgressBar progressBar;
    TextView emptyText;

    FirebaseFirestore db;

    List<Project> projectList;
    ProjectAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_projects);

        projectsRecyclerView = findViewById(R.id.projectsRecyclerView);
        progressBar = findViewById(R.id.progressBar);
        emptyText = findViewById(R.id.emptyText);

        db = FirebaseFirestore.getInstance();

        projectList = new ArrayList<>();

        adapter = new ProjectAdapter(projectList);

        projectsRecyclerView.setLayoutManager(
                new LinearLayoutManager(this));

        projectsRecyclerView.setAdapter(adapter);

        loadProjects();
    }

    private void loadProjects() {

        progressBar.setVisibility(View.VISIBLE);
        emptyText.setVisibility(View.GONE);
        String email = FirebaseAuth.getInstance()
                .getCurrentUser().getEmail();

        db.collection("projects")
                .whereEqualTo("assignedTo", email)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    progressBar.setVisibility(View.GONE);

                    projectList.clear();

                    for (var document : queryDocumentSnapshots) {

                        Project project = document.toObject(Project.class);

                        projectList.add(project);
                    }

                    adapter.notifyDataSetChanged();

                    if (projectList.isEmpty()) {
                        emptyText.setVisibility(View.VISIBLE);
                    }

                })
                .addOnFailureListener(e -> {

                    progressBar.setVisibility(View.GONE);

                    emptyText.setVisibility(View.VISIBLE);

                    emptyText.setText("Firestore Error: " + e.getMessage());

                    android.util.Log.e("PROJECT_ERROR",
                            "Failed to load projects", e);
                });
    }
}
