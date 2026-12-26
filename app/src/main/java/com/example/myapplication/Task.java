
package com.example.myapplication;

public class Task {

    private String taskTitle;
    private String description;
    private String projectId;
    private String assignedTo;
    private String status;

    // Firestore document ID
    private String documentId;

    public Task() {
        // Required empty constructor for Firestore
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public String getDescription() {
        return description;
    }

    public String getProjectId() {
        return projectId;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public String getStatus() {
        return status;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }
}
