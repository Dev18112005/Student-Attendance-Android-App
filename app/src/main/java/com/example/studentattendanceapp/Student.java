package com.example.studentattendanceapp;

public class Student {
    private int id; // Primary key for SQLite
    private String name;
    private String studentId; // Unique student identifier (e.g., roll number)

    public Student(int id, String name, String studentId) {
        this.id = id;
        this.name = name;
        this.studentId = studentId;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
}