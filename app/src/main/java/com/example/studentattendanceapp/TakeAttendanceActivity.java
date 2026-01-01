// TakeAttendanceActivity.java
package com.example.studentattendanceapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox; // Still needed for existing logic, but will be replaced in XML
import android.widget.LinearLayout;
import android.widget.RadioButton; // Added import
import android.widget.RadioGroup; // Added import
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TakeAttendanceActivity extends AppCompatActivity {

    private LinearLayout studentListLayout;
    private Button saveAttendanceButton;
    private DatabaseHelper dbHelper;
    private List<Student> students;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_take_attendance);

        // Initialize UI components
        studentListLayout = findViewById(R.id.studentListLayout);
        saveAttendanceButton = findViewById(R.id.saveAttendanceButton);

        // Initialize DatabaseHelper
        dbHelper = new DatabaseHelper(this);

        // Load students from the database
        loadStudents();

        // Set click listener for Save Attendance button
        saveAttendanceButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveAttendance();
            }
        });
    }

    /**
     * Loads all students from the database and displays them in a list with radio buttons.
     */
    private void loadStudents() {
        students = dbHelper.getAllStudents();
        studentListLayout.removeAllViews(); // Clear existing views

        if (students.isEmpty()) {
            TextView noStudentsText = new TextView(this);
            noStudentsText.setText("No students added yet. Please add students first.");
            noStudentsText.setTextSize(18f);
            noStudentsText.setPadding(0, 30, 0, 0);
            studentListLayout.addView(noStudentsText);
            saveAttendanceButton.setEnabled(false); // Disable save button if no students
            return;
        }

        saveAttendanceButton.setEnabled(true); // Enable save button if students exist

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Student student : students) {
            // Inflate a custom layout for each student item
            View studentItemView = inflater.inflate(R.layout.item_student_attendance, studentListLayout, false);

            TextView studentNameTextView = studentItemView.findViewById(R.id.studentNameTextView);
            TextView studentIdTextView = studentItemView.findViewById(R.id.studentIdTextView);
            RadioGroup attendanceRadioGroup = studentItemView.findViewById(R.id.attendanceRadioGroup); // Get the RadioGroup
            RadioButton presentRadioButton = studentItemView.findViewById(R.id.presentRadioButton); // Get Present RadioButton
            RadioButton absentRadioButton = studentItemView.findViewById(R.id.absentRadioButton); // Get Absent RadioButton


            studentNameTextView.setText(student.getName());
            studentIdTextView.setText(student.getStudentId());

            // Store student ID in the RadioGroup tag for easy retrieval during save
            attendanceRadioGroup.setTag(student.getId());

            // You might want to pre-select based on existing attendance for the current date
            // For simplicity, we'll leave them unchecked by default for a fresh attendance taking.
            // If you want to load previous attendance for the day, you'd query the DB here.

            studentListLayout.addView(studentItemView);
        }
    }

    /**
     * Saves the attendance records for the current date.
     */
    private void saveAttendance() {
        // Get current date in YYYY-MM-DD format
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String currentDate = sdf.format(new Date());

        // List to store attendance records for the current date
        List<AttendanceRecord> attendanceRecords = new ArrayList<>();

        // Iterate through each student item in the layout
        for (int i = 0; i < studentListLayout.getChildCount(); i++) {
            View studentItemView = studentListLayout.getChildAt(i);
            RadioGroup attendanceRadioGroup = studentItemView.findViewById(R.id.attendanceRadioGroup);

            if (attendanceRadioGroup != null) {
                int studentDbId = (int) attendanceRadioGroup.getTag(); // Retrieve student ID from tag
                String status = "Absent"; // Default to Absent if nothing is checked

                int checkedRadioButtonId = attendanceRadioGroup.getCheckedRadioButtonId();
                if (checkedRadioButtonId == R.id.presentRadioButton) {
                    status = "Present";
                } else if (checkedRadioButtonId == R.id.absentRadioButton) {
                    status = "Absent";
                } else {
                    // Handle case where neither is selected, e.g., default to Absent or skip
                    Toast.makeText(this, "Please select attendance for all students.", Toast.LENGTH_SHORT).show();
                    return; // Prevent saving if not all are marked
                }

                // Create an AttendanceRecord object
                AttendanceRecord record = new AttendanceRecord(0, studentDbId, currentDate, status);
                attendanceRecords.add(record);
            }
        }

        // Save all attendance records for the current date
        dbHelper.addAttendanceRecords(attendanceRecords);
        Toast.makeText(this, "Attendance saved for " + currentDate, Toast.LENGTH_SHORT).show();
        finish(); // Go back to the previous activity
    }
}
