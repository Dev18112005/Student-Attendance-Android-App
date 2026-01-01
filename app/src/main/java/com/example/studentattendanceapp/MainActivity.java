package com.example.studentattendanceapp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.FirebaseApp;

public class MainActivity extends AppCompatActivity {

    // Define constants for different action modes
    public static final String ACTION_MODE_KEY = "action_mode";
    public static final String MODE_MANAGE_STUDENTS = "manage_students";
    public static final String MODE_UPDATE_STUDENT = "update_student";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ✅ Ensure Firebase is initialized
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this);
        }

        // Initialize UI components (CardViews instead of Buttons)
        MaterialCardView manageStudentCard = findViewById(R.id.cardManageStudents);
        MaterialCardView updateStudentCard = findViewById(R.id.cardUpdateStudent);
        MaterialCardView takeAttendanceCard = findViewById(R.id.cardTakeAttendance);
        MaterialCardView viewAttendanceCard = findViewById(R.id.cardViewAttendance);

        // Manage Students (Add/Delete)
        manageStudentCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AddStudentActivity.class);
                intent.putExtra(ACTION_MODE_KEY, MODE_MANAGE_STUDENTS);
                startActivity(intent);
            }
        });

        // Update Student Data
        updateStudentCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AddStudentActivity.class);
                intent.putExtra(ACTION_MODE_KEY, MODE_UPDATE_STUDENT);
                startActivity(intent);
            }
        });

        // Take Attendance
        takeAttendanceCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, TakeAttendanceActivity.class);
                startActivity(intent);
            }
        });

        // View Attendance
        viewAttendanceCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ViewAttendanceActivity.class);
                startActivity(intent);
            }
        });
    }
}
