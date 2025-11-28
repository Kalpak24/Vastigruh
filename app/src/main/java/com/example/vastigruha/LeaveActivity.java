package com.example.vastigruha;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.cardview.widget.CardView;

import com.akexorcist.snaptimepicker.SnapTimePickerDialog;
import com.akexorcist.snaptimepicker.TimeValue;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.CalendarMode;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;

import java.util.Calendar;

public class LeaveActivity extends AppCompatActivity {
    private MaterialCalendarView calendarView;
    private CardView cardView;
    private EditText reason;

    private FirebaseDatabase database;
    private ProgressDialog dialog;

    private CalendarDay firstDate = null;
    private CalendarDay secondDate = null;

    private String status = "Pending";

    private AppCompatTextView leavingDate, arrivalDate, timePicker;
    private AppCompatButton applyLeave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this); // Only use if needed
        setContentView(R.layout.activity_leave);

//        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        if (email == null) {
            email = "default"; // Default email (if sharedPreferences is empty)
        }

        // Initialize Firebase Database and ProgressDialog
        database = FirebaseDatabase.getInstance();
        dialog = new ProgressDialog(this);
        dialog.setMessage("Uploading leave data...");

        // Initialize views
        calendarView = findViewById(R.id.calendarView);
        cardView = findViewById(R.id.cv3);
        leavingDate = findViewById(R.id.leavingDate);
        arrivalDate = findViewById(R.id.arrivalDate);
        timePicker = findViewById(R.id.timePicker);
        applyLeave = findViewById(R.id.applyLeave);
        reason = findViewById(R.id.reason);

//        String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        // Set up the calendar view
        setupCalendar();

        // Set up the time picker
        cardView.setOnClickListener(v -> showTimePicker());

        // Handle the apply leave button click
        String finalEmail = email;
        applyLeave.setOnClickListener(v -> {
            String leaveReason = reason.getText().toString().trim();
            if (leaveReason.isEmpty()) {
                Toast.makeText(LeaveActivity.this, "Please enter a reason for your leave", Toast.LENGTH_SHORT).show();
                return;
            }
            if (firstDate == null || secondDate == null) {
                Toast.makeText(LeaveActivity.this, "Please select both start and end dates.", Toast.LENGTH_SHORT).show();
                return;
            }
            displayLeaveDetails(leaveReason, finalEmail);
            Intent i = new Intent(LeaveActivity.this, StudentDashboardActivity.class); // Show all details in a Toast
            startActivity(i);
        });

        // Handle calendar range selection
        calendarView.setOnRangeSelectedListener((widget, dates) -> {
            if (dates.size() > 0) {
                firstDate = dates.get(0);
                leavingDate.setText(formatDate(firstDate));
            }

            if (dates.size() > 1) {
                secondDate = dates.get(dates.size() - 1);
                arrivalDate.setText(formatDate(secondDate));
                Toast.makeText(LeaveActivity.this, "Selected Range: " + formatDate(firstDate) + " to " + formatDate(secondDate), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayLeaveDetails(String leaveReason, String email) {
        String details = "Leave Details:\n" +
                "Start Date: " + formatDate(firstDate) + "\n" +
                "End Date: " + formatDate(secondDate) + "\n" +
                "Time: " + timePicker.getText().toString() + "\n" +
                "Reason: " + leaveReason + "\n" +
                "Email: " + email;

        Toast.makeText(LeaveActivity.this, details, Toast.LENGTH_LONG).show();

        // Proceed to upload after showing the details
        upload(leaveReason, email);
    }

    private void upload(String leaveReason, String email) {
        Log.d("LeaveActivity", "First date: " + firstDate);
        Log.d("LeaveActivity", "Second date: " + secondDate);
        Log.d("LeaveActivity", "Time: " + timePicker.getText().toString());
        Log.d("LeaveActivity", "Leave reason: " + leaveReason);

        dialog.show();

        // Create LeaveModel object and populate data
        LeaveModel model = new LeaveModel();
        model.setDate_start(formatDate(firstDate));
        model.setDate_end(formatDate(secondDate));
        model.setEmail(email);
        model.setTime(timePicker.getText().toString());
        model.setStatus(status);
        model.setReason(leaveReason);

        // Sanitize email for Firebase storage
        String sanitizedEmail = email.replace(".", "_");

        // Upload to Firebase
        database.getReference().child("vasti/leave/" + sanitizedEmail).push().setValue(model)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(LeaveActivity.this, "Upload successful!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    resetCalendar();
                })
                .addOnFailureListener(e -> {
                    dialog.dismiss();
                    Toast.makeText(LeaveActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("LeaveActivity", "Error uploading leave data", e);
                });

        database.getReference().child("vasti/admin/leave/" ).push().setValue(model)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(LeaveActivity.this, "Upload successful!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    resetCalendar();
                })
                .addOnFailureListener(e -> {
                    dialog.dismiss();
                    Toast.makeText(LeaveActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("LeaveActivity", "Error uploading leave data", e);
                });
    }

    private void resetCalendar() {
        firstDate = null;
        secondDate = null;
        leavingDate.setText("- - - - - - - - -");
        arrivalDate.setText("- - - - - - - - -");
        calendarView.state().edit()
                .setMinimumDate(CalendarDay.from(1900, 1, 1))
                .commit();
        calendarView.clearSelection();
    }

    private String formatDate(CalendarDay date) {
        return date.getDay() + "/" + (date.getMonth() + 1) + "/" + date.getYear();
    }

    private void showTimePicker() {
        SnapTimePickerDialog dialog = new SnapTimePickerDialog.Builder()
                .setTitle(R.string.timePickerTitle)
                .setThemeColor(R.color.colorPrimary)
                .setPreselectedTime(new TimeValue(0, 0))
                .build();

        dialog.setListener((hour, minute) -> {
            String formattedTime = String.format("%02d:%02d %s", (hour == 0 || hour == 12) ? 12 : hour % 12, minute, hour < 12 ? "AM" : "PM");
            timePicker.setText(formattedTime);
        });

        dialog.show(getSupportFragmentManager(), "TimePicker");
    }

    private void setupCalendar() {
        calendarView.state().edit()
                .setFirstDayOfWeek(Calendar.SUNDAY)
                .setMinimumDate(CalendarDay.from(1900, 1, 1))
                .setMaximumDate(CalendarDay.from(2100, 12, 31))
                .setCalendarDisplayMode(CalendarMode.MONTHS)
                .commit();
        calendarView.setTopbarVisible(true);
        calendarView.setSelectionMode(MaterialCalendarView.SELECTION_MODE_RANGE);
    }
}
