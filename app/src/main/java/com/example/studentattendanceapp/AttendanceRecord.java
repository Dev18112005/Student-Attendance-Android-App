package com.example.studentattendanceapp;

public class AttendanceRecord {
    private int id; // Primary key for SQLite
    private int studentDbId; // Foreign key to Student table's ID
    private String date; // Format: YYYY-MM-DD
    private String status; // e.g., "Present", "Absent"

    public AttendanceRecord(int id, int studentDbId, String date, String status) {
        this.id = id;
        this.studentDbId = studentDbId;
        this.date = date;
        this.status = status;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentDbId() {
        return studentDbId;
    }

    public void setStudentDbId(int studentDbId) {
        this.studentDbId = studentDbId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}