package com.example.tp4.model;

import java.io.Serializable;

public class Task implements Serializable {

    // Attributs
    private int id;
    private String title;
    private String description;
    private String dueDate;
    private String priority;
    private String status;
    private int subjectId;
    private int userId;
    private String subjectName;

    // Constructeurs
    public Task(int id, String title, String description, String dueDate,
                String priority, String status, int subjectId, int userId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = status;
        this.subjectId = subjectId;
        this.userId = userId;
    }
    public Task(int id, String title, String description, String dueDate,
                String priority, String status, int subjectId, int userId,
                String subjectName) {
        this(id, title, description, dueDate, priority, status, subjectId, userId);
        this.subjectName = subjectName;
    }
    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDueDate() { return dueDate; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }
    public int getSubjectId() { return subjectId; }
    public int getUserId() { return userId; }
    public String getSubjectName() { return subjectName; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setStatus(String status) { this.status = status; }
    public void setSubjectId(int subjectId) { this.subjectId = subjectId; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public boolean isCompleted() {
        if (status == null) return false;
        return status.equalsIgnoreCase("Terminée")
                || status.equalsIgnoreCase("Done")
                || status.equalsIgnoreCase("Completed")
                || status.equalsIgnoreCase("DONE");
    }

    public boolean isInProgress() {
        if (status == null) return false;
        return status.equalsIgnoreCase("En cours")
                || status.equalsIgnoreCase("In progress")
                || status.equalsIgnoreCase("IN_PROGRESS");
    }
}
