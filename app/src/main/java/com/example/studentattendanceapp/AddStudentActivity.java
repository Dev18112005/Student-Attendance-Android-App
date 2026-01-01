package com.example.studentattendanceapp;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class AddStudentActivity extends AppCompatActivity {

    private EditText studentNameEditText;
    private EditText studentIdEditText;
    private Button actionButton;
    private ListView studentListView;
    private DatabaseHelper dbHelper;
    private List<Student> studentList;
    private StudentListAdapter studentAdapter;

    private String currentMode;
    private Student selectedStudentForUpdate = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        studentNameEditText = findViewById(R.id.studentNameEditText);
        studentIdEditText = findViewById(R.id.studentIdEditText);
        actionButton = findViewById(R.id.saveStudentButton);
        studentListView = findViewById(R.id.studentListView);

        dbHelper = new DatabaseHelper(this);

        studentList = new ArrayList<>();
        studentAdapter = new StudentListAdapter(this, studentList);
        studentListView.setAdapter(studentAdapter);

        Intent intent = getIntent();
        currentMode = intent.getStringExtra(MainActivity.ACTION_MODE_KEY);
        if (currentMode == null) {
            currentMode = MainActivity.MODE_MANAGE_STUDENTS;
        }

        setupUIForMode();
        loadStudents();

        actionButton.setOnClickListener(v -> {
            if (selectedStudentForUpdate != null) {
                updateStudent();
            } else {
                saveStudent();
            }
        });

        // This is a key part of the update feature.
        // The list item click listener is only active in update mode.
        if (MainActivity.MODE_UPDATE_STUDENT.equals(currentMode)) {
            studentListView.setOnItemClickListener((parent, view, position, id) -> {
                selectedStudentForUpdate = studentList.get(position);
                studentNameEditText.setText(selectedStudentForUpdate.getName());
                studentIdEditText.setText(selectedStudentForUpdate.getStudentId());
                actionButton.setText("Update Student");
                Toast.makeText(AddStudentActivity.this, "Editing " + selectedStudentForUpdate.getName(), Toast.LENGTH_SHORT).show();
            });
        }
    }

    /**
     * Resets the UI fields and state after an action (add/update).
     */
    private void resetUI() {
        studentNameEditText.setText("");
        studentIdEditText.setText("");
        selectedStudentForUpdate = null;
        setupUIForMode();
    }

    /**
     * Sets up the UI elements based on the current mode (Manage or Update).
     */
    private void setupUIForMode() {
        TextView titleTextView = findViewById(R.id.titleTextView);
        TextView existingStudentsTitle = findViewById(R.id.existingStudentsTitle);

        if (MainActivity.MODE_UPDATE_STUDENT.equals(currentMode)) {
            titleTextView.setText("Update Student Data");
            actionButton.setText("Update Student");
            studentIdEditText.setEnabled(true);
            if (existingStudentsTitle != null) {
                existingStudentsTitle.setText("Select Student to Update");
            }
        } else {
            titleTextView.setText("Manage Students");
            actionButton.setText("Add Student");
            studentIdEditText.setEnabled(true);
            if (existingStudentsTitle != null) {
                existingStudentsTitle.setText("Existing Students");
            }
        }
    }

    /**
     * Saves a new student to the database.
     */
    private void saveStudent() {
        String name = studentNameEditText.getText().toString().trim();
        String studentId = studentIdEditText.getText().toString().trim();

        if (name.isEmpty() || studentId.isEmpty()) {
            Toast.makeText(this, "Please enter both name and student ID", Toast.LENGTH_SHORT).show();
            return;
        }

        Student student = new Student(0, name, studentId);
        long result = dbHelper.addStudent(student);

        if (result != -1) {
            Toast.makeText(this, "Student added successfully!", Toast.LENGTH_SHORT).show();
            resetUI();
            loadStudents();
        } else {
            Toast.makeText(this, "Failed to add student. Student ID might already exist.", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Updates an existing student's data in the database.
     */
    private void updateStudent() {
        if (selectedStudentForUpdate == null) {
            Toast.makeText(this, "No student selected for update.", Toast.LENGTH_SHORT).show();
            return;
        }

        String newName = studentNameEditText.getText().toString().trim();
        String newStudentId = studentIdEditText.getText().toString().trim();

        if (newName.isEmpty() || newStudentId.isEmpty()) {
            Toast.makeText(this, "Please enter both name and student ID.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newName.equals(selectedStudentForUpdate.getName()) && newStudentId.equals(selectedStudentForUpdate.getStudentId())) {
            Toast.makeText(this, "No changes were made.", Toast.LENGTH_SHORT).show();
            resetUI();
            return;
        }

        selectedStudentForUpdate.setName(newName);
        selectedStudentForUpdate.setStudentId(newStudentId);

        int rowsAffected = dbHelper.updateStudent(selectedStudentForUpdate);

        if (rowsAffected > 0) {
            Toast.makeText(this, "Student updated successfully!", Toast.LENGTH_SHORT).show();
            resetUI();
            loadStudents();
        } else {
            if (dbHelper.getStudentByStudentId(newStudentId) != null) {
                Toast.makeText(this, "Failed to update. The student ID already exists.", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Failed to update student. Please try again.", Toast.LENGTH_LONG).show();
            }
            resetUI();
            loadStudents();
        }
    }

    /**
     * Loads all students from the database and updates the ListView.
     */
    private void loadStudents() {
        studentList.clear();
        studentList.addAll(dbHelper.getAllStudents());
        studentAdapter.notifyDataSetChanged();
    }

    /**
     * Shows a confirmation dialog before deleting a student.
     */
    private void showDeleteConfirmationDialog(final Student student) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Student");
        builder.setMessage("Are you sure you want to delete " + student.getName() + " (ID: " + student.getStudentId() + ")? This will also delete their attendance records.");
        builder.setPositiveButton("Delete", (dialog, which) -> deleteStudent(student));
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    /**
     * Deletes the selected student from the database and refreshes the list.
     */
    private void deleteStudent(Student student) {
        int rowsAffected = dbHelper.deleteStudent(student.getId());
        if (rowsAffected > 0) {
            Toast.makeText(this, student.getName() + " deleted successfully!", Toast.LENGTH_SHORT).show();
            loadStudents();
        } else {
            Toast.makeText(this, "Failed to delete " + student.getName(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Custom ArrayAdapter to display Student objects in the ListView.
     */
    private class StudentListAdapter extends ArrayAdapter<Student> {
        public StudentListAdapter(Context context, List<Student> students) {
            super(context, 0, students);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            Student student = getItem(position);

            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_student_list, parent, false);
            }

            TextView studentNameTextView = convertView.findViewById(R.id.studentNameListItemTextView);
            TextView studentIdTextView = convertView.findViewById(R.id.studentIdListItemTextView);

            ImageView deleteIcon = convertView.findViewById(R.id.deleteIcon);
            ImageView updateIcon = convertView.findViewById(R.id.updateIcon);

            if (student != null) {
                studentNameTextView.setText(student.getName());
                studentIdTextView.setText("ID: " + student.getStudentId());
            }

            if (MainActivity.MODE_MANAGE_STUDENTS.equals(currentMode)) {
                // Show delete icon
                deleteIcon.setVisibility(View.VISIBLE);
                updateIcon.setVisibility(View.GONE);

                deleteIcon.setOnClickListener(v -> showDeleteConfirmationDialog(student));
            }
            else if (MainActivity.MODE_UPDATE_STUDENT.equals(currentMode)) {
                // Show update icon
                deleteIcon.setVisibility(View.GONE);
                updateIcon.setVisibility(View.VISIBLE);

                updateIcon.setOnClickListener(v -> {
                    // Instead of tapping whole row, select student only when update icon is tapped
                    selectedStudentForUpdate = student;
                    studentNameEditText.setText(student.getName());
                    studentIdEditText.setText(student.getStudentId());
                    actionButton.setText("Update Student");
                    Toast.makeText(getContext(), "Editing " + student.getName(), Toast.LENGTH_SHORT).show();
                });
            }

            return convertView;
        }

    }
}
