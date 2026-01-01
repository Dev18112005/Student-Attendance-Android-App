package com.example.studentattendanceapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "attendance.db";
    private static final int DATABASE_VERSION = 1;

    // Table Names
    public static final String TABLE_STUDENTS = "students";
    public static final String TABLE_ATTENDANCE = "attendance";

    // Common column names
    public static final String KEY_ID = "id";

    // STUDENTS Table - columns
    public static final String KEY_STUDENT_NAME = "name";
    public static final String KEY_STUDENT_ID_COL = "student_id";

    // ATTENDANCE Table - columns
    public static final String KEY_STUDENT_DB_ID = "student_db_id";
    public static final String KEY_DATE = "date";
    public static final String KEY_STATUS = "status";

    // Table Create Statements
    private static final String CREATE_TABLE_STUDENTS = "CREATE TABLE "
            + TABLE_STUDENTS + "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_STUDENT_NAME + " TEXT,"
            + KEY_STUDENT_ID_COL + " TEXT UNIQUE" + ")";

    private static final String CREATE_TABLE_ATTENDANCE = "CREATE TABLE "
            + TABLE_ATTENDANCE + "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_STUDENT_DB_ID + " INTEGER,"
            + KEY_DATE + " TEXT,"
            + KEY_STATUS + " TEXT,"
            + "FOREIGN KEY(" + KEY_STUDENT_DB_ID + ") REFERENCES "
            + TABLE_STUDENTS + "(" + KEY_ID + ") ON DELETE CASCADE" + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_STUDENTS);
        db.execSQL(CREATE_TABLE_ATTENDANCE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ATTENDANCE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
        onCreate(db);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    /**
     * Adds a new student to the database.
     * @param student The Student object to add.
     * @return The row ID of the newly inserted row, or -1 if an error occurred.
     */
    public long addStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_STUDENT_NAME, student.getName());
        values.put(KEY_STUDENT_ID_COL, student.getStudentId());

        long id = -1;
        try {
            id = db.insert(TABLE_STUDENTS, null, values);
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error adding student: " + e.getMessage());
        } finally {
            db.close();
        }
        return id;
    }

    /**
     * Updates an existing student's data in the database.
     * @param student The Student object with updated data and existing ID.
     * @return The number of rows affected.
     */
    public int updateStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_STUDENT_NAME, student.getName());
        values.put(KEY_STUDENT_ID_COL, student.getStudentId());

        int rowsAffected = 0;
        try {
            rowsAffected = db.update(TABLE_STUDENTS, values, KEY_ID + " = ?",
                    new String[]{String.valueOf(student.getId())});
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error updating student: " + e.getMessage());
        } finally {
            db.close();
        }
        return rowsAffected;
    }

    /**
     * Retrieves all students from the database.
     * @return A list of Student objects.
     */
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_STUDENTS + " ORDER BY " + KEY_STUDENT_NAME + " ASC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(selectQuery, null);

        if (c.moveToFirst()) {
            do {
                Student student = new Student(
                        c.getInt(c.getColumnIndexOrThrow(KEY_ID)),
                        c.getString(c.getColumnIndexOrThrow(KEY_STUDENT_NAME)),
                        c.getString(c.getColumnIndexOrThrow(KEY_STUDENT_ID_COL))
                );
                students.add(student);
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return students;
    }

    /**
     * Retrieves a student by their unique student ID.
     * This is the new method that was missing.
     * @param studentId The unique student ID string.
     * @return The Student object, or null if not found.
     */
    public Student getStudentByStudentId(String studentId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_STUDENTS,
                new String[]{KEY_ID, KEY_STUDENT_NAME, KEY_STUDENT_ID_COL},
                KEY_STUDENT_ID_COL + "=?",
                new String[]{studentId},
                null, null, null, null);

        Student student = null;
        if (c != null && c.moveToFirst()) {
            student = new Student(
                    c.getInt(c.getColumnIndexOrThrow(KEY_ID)),
                    c.getString(c.getColumnIndexOrThrow(KEY_STUDENT_NAME)),
                    c.getString(c.getColumnIndexOrThrow(KEY_STUDENT_ID_COL))
            );
        }
        if (c != null) {
            c.close();
        }
        db.close();
        return student;
    }

    /**
     * Retrieves a student by their database ID.
     * @param studentDbId The database ID of the student.
     * @return The Student object, or null if not found.
     */
    public Student getStudentById(int studentDbId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_STUDENTS,
                new String[]{KEY_ID, KEY_STUDENT_NAME, KEY_STUDENT_ID_COL},
                KEY_ID + "=?",
                new String[]{String.valueOf(studentDbId)},
                null, null, null, null);

        Student student = null;
        if (c != null && c.moveToFirst()) {
            student = new Student(
                    c.getInt(c.getColumnIndexOrThrow(KEY_ID)),
                    c.getString(c.getColumnIndexOrThrow(KEY_STUDENT_NAME)),
                    c.getString(c.getColumnIndexOrThrow(KEY_STUDENT_ID_COL))
            );
        }
        if (c != null) {
            c.close();
        }
        db.close();
        return student;
    }

    /**
     * Adds a list of attendance records for a specific date.
     * @param records The list of AttendanceRecord objects to add.
     */
    public void addAttendanceRecords(List<AttendanceRecord> records) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            if (!records.isEmpty()) {
                String dateToDelete = records.get(0).getDate();
                db.delete(TABLE_ATTENDANCE, KEY_DATE + " = ?", new String[]{dateToDelete});
            }

            for (AttendanceRecord record : records) {
                ContentValues values = new ContentValues();
                values.put(KEY_STUDENT_DB_ID, record.getStudentDbId());
                values.put(KEY_DATE, record.getDate());
                values.put(KEY_STATUS, record.getStatus());
                db.insert(TABLE_ATTENDANCE, null, values);
            }
            db.setTransactionSuccessful();
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error adding attendance records: " + e.getMessage());
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    /**
     * Retrieves attendance records for a specific date.
     * @param date The date in YYYY-MM-DD format.
     * @return A list of AttendanceRecord objects for the given date.
     */
    public List<AttendanceRecord> getAttendanceRecordsByDate(String date) {
        List<AttendanceRecord> records = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_ATTENDANCE +
                " WHERE " + KEY_DATE + " = '" + date + "'";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(selectQuery, null);

        if (c.moveToFirst()) {
            do {
                AttendanceRecord record = new AttendanceRecord(
                        c.getInt(c.getColumnIndexOrThrow(KEY_ID)),
                        c.getInt(c.getColumnIndexOrThrow(KEY_STUDENT_DB_ID)),
                        c.getString(c.getColumnIndexOrThrow(KEY_DATE)),
                        c.getString(c.getColumnIndexOrThrow(KEY_STATUS))
                );
                records.add(record);
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return records;
    }

    /**
     * Deletes a student and all their associated attendance records from the database.
     * @param studentDbId The database ID of the student to delete.
     * @return The number of rows affected (should be 1 for the student, plus attendance records).
     */
    public int deleteStudent(int studentDbId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = 0;
        db.beginTransaction();
        try {
            rowsAffected = db.delete(TABLE_STUDENTS, KEY_ID + " = ?",
                    new String[]{String.valueOf(studentDbId)});
            db.setTransactionSuccessful();
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error deleting student: " + e.getMessage());
        } finally {
            db.endTransaction();
            db.close();
        }
        return rowsAffected;
    }
}
