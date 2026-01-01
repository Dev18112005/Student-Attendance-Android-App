package com.example.studentattendanceapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView; // Import the SearchView class
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList; // Import ArrayList for filtering
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ViewAttendanceActivity extends AppCompatActivity {

    private TextView selectedDateTextView;
    private Button selectDateButton;
    private LinearLayout attendanceRecordsLayout;
    private SearchView searchView; // Declare SearchView
    private DatabaseHelper dbHelper;
    private Calendar calendar;

    // A list to hold all attendance records for the selected date
    private List<AttendanceRecord> currentRecords;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_attendance);

        // Initialize UI components
        selectedDateTextView = findViewById(R.id.selectedDateTextView);
        selectDateButton = findViewById(R.id.selectDateButton);
        attendanceRecordsLayout = findViewById(R.id.attendanceRecordsLayout);
        searchView = findViewById(R.id.searchView); // Initialize searchView

        // Initialize DatabaseHelper and Calendar
        dbHelper = new DatabaseHelper(this);
        calendar = Calendar.getInstance();

        // Set current date as default
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String todayDate = sdf.format(calendar.getTime());
        selectedDateTextView.setText(todayDate);
        displayAttendanceForDate(todayDate);

        // Set click listener for Select Date button
        selectDateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog();
            }
        });

        // Set up the SearchView listener
        setupSearchView();
    }

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false; // We use onQueryTextChange for live filtering
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterAttendanceRecords(newText);
                return true;
            }
        });
    }

    /**
     * Shows a DatePickerDialog to allow the user to select a date.
     */
    private void showDatePickerDialog() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                        calendar.set(year, monthOfYear, dayOfMonth);
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                        String selectedDate = sdf.format(calendar.getTime());
                        selectedDateTextView.setText(selectedDate);
                        displayAttendanceForDate(selectedDate);
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    /**
     * Displays attendance records for a given date.
     * @param date The date in YYYY-MM-DD format.
     */
    private void displayAttendanceForDate(String date) {
        attendanceRecordsLayout.removeAllViews(); // Clear existing views

        // Fetch all records for the selected date and store them for filtering
        currentRecords = dbHelper.getAttendanceRecordsByDate(date);

        if (currentRecords.isEmpty()) {
            TextView noRecordsText = new TextView(this);
            noRecordsText.setText("No attendance records found for " + date);
            noRecordsText.setTextSize(18f);
            noRecordsText.setPadding(0, 30, 0, 0);
            attendanceRecordsLayout.addView(noRecordsText);
            return;
        }

        // Initially display all records
        inflateRecords(currentRecords);
    }

    /**
     * Filters the attendance records based on a search query.
     * @param query The search query string.
     */
    private void filterAttendanceRecords(String query) {
        attendanceRecordsLayout.removeAllViews(); // Clear previous results

        if (query.isEmpty()) {
            // If query is empty, show all records
            inflateRecords(currentRecords);
            return;
        }

        String lowercaseQuery = query.toLowerCase();
        List<AttendanceRecord> filteredRecords = new ArrayList<>();

        // Loop through the full list of records to find matches
        for (AttendanceRecord record : currentRecords) {
            Student student = dbHelper.getStudentById(record.getStudentDbId());
            if (student != null) {
                if (student.getName().toLowerCase().contains(lowercaseQuery) ||
                        student.getStudentId().toLowerCase().contains(lowercaseQuery)) {
                    filteredRecords.add(record);
                }
            }
        }

        // Display the filtered records
        inflateRecords(filteredRecords);
    }

    /**
     * Helper method to inflate and display a given list of attendance records.
     * @param recordsToDisplay The list of records to inflate.
     */
    private void inflateRecords(List<AttendanceRecord> recordsToDisplay) {
        LayoutInflater inflater = LayoutInflater.from(this);

        if (recordsToDisplay.isEmpty()) {
            TextView noMatchingRecordsText = new TextView(this);
            noMatchingRecordsText.setText("No matching records found.");
            noMatchingRecordsText.setTextSize(18f);
            noMatchingRecordsText.setPadding(0, 30, 0, 0);
            attendanceRecordsLayout.addView(noMatchingRecordsText);
            return;
        }

        for (AttendanceRecord record : recordsToDisplay) {
            // Inflate a custom layout for each attendance record item
            View recordItemView = inflater.inflate(R.layout.item_attendance_record, attendanceRecordsLayout, false);

            TextView studentNameTextView = recordItemView.findViewById(R.id.recordStudentNameTextView);
            TextView studentIdTextView = recordItemView.findViewById(R.id.recordStudentIdTextView);
            TextView statusTextView = recordItemView.findViewById(R.id.recordStatusTextView);

            // Fetch student details using studentDbId
            Student student = dbHelper.getStudentById(record.getStudentDbId());
            if (student != null) {
                studentNameTextView.setText(student.getName());
                studentIdTextView.setText(student.getStudentId());
            } else {
                studentNameTextView.setText("Unknown Student");
                studentIdTextView.setText("N/A");
            }

            statusTextView.setText(record.getStatus());
            // Set text color based on status
            if ("Present".equals(record.getStatus())) {
                statusTextView.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            } else {
                statusTextView.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            }

            attendanceRecordsLayout.addView(recordItemView);
        }
    }
}