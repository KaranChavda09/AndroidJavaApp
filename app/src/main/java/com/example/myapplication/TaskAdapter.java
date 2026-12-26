
package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private final List<Task> taskList;
    private final List<String> taskIds;

    private final String[] statuses = {
            "Pending",
            "In Progress",
            "Completed"
    };

    public TaskAdapter(List<Task> taskList, List<String> taskIds) {
        this.taskList = taskList;
        this.taskIds = taskIds;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);

        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {

        Task task = taskList.get(position);

        holder.taskTitle.setText(task.getTaskTitle());
        holder.taskDescription.setText(task.getDescription());
        holder.taskStatus.setText("Status: " + task.getStatus());

        ArrayAdapter<String> spinnerAdapter =
                new ArrayAdapter<>(
                        holder.itemView.getContext(),
                        android.R.layout.simple_spinner_item,
                        statuses
                );

        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        holder.taskStatusSpinner.setAdapter(spinnerAdapter);

        int selectedPosition = 0;

        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i].equals(task.getStatus())) {
                selectedPosition = i;
                break;
            }
        }

        holder.taskStatusSpinner.setSelection(selectedPosition);

        holder.updateTaskButton.setOnClickListener(v -> {

            String newStatus =
                    holder.taskStatusSpinner.getSelectedItem().toString();

            FirebaseFirestore.getInstance()
                    .collection("tasks")
                    .document(taskIds.get(holder.getBindingAdapterPosition()))
                    .update("status", newStatus)
                    .addOnSuccessListener(unused -> {

                        taskList.get(holder.getBindingAdapterPosition());

                        Toast.makeText(
                                holder.itemView.getContext(),
                                "Task status updated",
                                Toast.LENGTH_SHORT
                        ).show();

                        taskList.get(holder.getBindingAdapterPosition());
                        taskList.get(holder.getBindingAdapterPosition());
                        notifyItemChanged(holder.getBindingAdapterPosition());
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(
                                    holder.itemView.getContext(),
                                    "Error: " + e.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show()
                    );
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {

        TextView taskTitle, taskDescription, taskStatus;
        Spinner taskStatusSpinner;
        Button updateTaskButton;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);

            taskTitle = itemView.findViewById(R.id.taskTitle);
            taskDescription = itemView.findViewById(R.id.taskDescription);
            taskStatus = itemView.findViewById(R.id.taskStatus);
            taskStatusSpinner = itemView.findViewById(R.id.taskStatusSpinner);
            updateTaskButton = itemView.findViewById(R.id.updateTaskButton);
        }
    }
}
