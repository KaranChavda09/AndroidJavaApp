
package com.example.myapplication;

public class Project {

    private String projectName;
    private String description;
    private String status;
    private String assignedTo;
    private String createdAt;

    public Project() {
        // Required empty constructor for Firestore
    }

    public String getProjectName() {
        return projectName;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
