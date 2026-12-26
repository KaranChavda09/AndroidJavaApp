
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

public class ManageTasksActivity extends AppCompatActivity {

    RecyclerView tasksRecyclerView;
    ProgressBar taskProgressBar;
    TextView emptyTaskText;

    FirebaseFirestore db;

    List<Task> taskList;
    List<String> taskIds;

    TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_tasks);

        tasksRecyclerView = findViewById(R.id.tasksRecyclerView);
        taskProgressBar = findViewById(R.id.taskProgressBar);
        emptyTaskText = findViewById(R.id.emptyTaskText);

        db = FirebaseFirestore.getInstance();

        taskList = new ArrayList<>();
        taskIds = new ArrayList<>();

        adapter = new TaskAdapter(taskList, taskIds);

        tasksRecyclerView.setLayoutManager(
                new LinearLayoutManager(this));

        tasksRecyclerView.setAdapter(adapter);

        loadTasks();
    }

    private void loadTasks() {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "Please login again",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String email = FirebaseAuth.getInstance()
                .getCurrentUser().getEmail();

        taskProgressBar.setVisibility(View.VISIBLE);
        emptyTaskText.setVisibility(View.GONE);

        db.collection("tasks")
                .whereEqualTo("assignedTo", email)
                .get()
                .addOnSuccessListener(query -> {

                    taskProgressBar.setVisibility(View.GONE);

                    taskList.clear();
                    taskIds.clear();

                    for (var document : query.getDocuments()) {

                        Task task = document.toObject(Task.class);

                        if (task != null) {
                            taskList.add(task);
                            taskIds.add(document.getId());
                        }
                    }

                    adapter.notifyDataSetChanged();

                    emptyTaskText.setVisibility(
                            taskList.isEmpty() ? View.VISIBLE : View.GONE
                    );
                })
                .addOnFailureListener(e -> {

                    taskProgressBar.setVisibility(View.GONE);

                    emptyTaskText.setVisibility(View.VISIBLE);
                    emptyTaskText.setText(
                            "Error loading tasks: " + e.getMessage()
                    );
                });
    }
}
