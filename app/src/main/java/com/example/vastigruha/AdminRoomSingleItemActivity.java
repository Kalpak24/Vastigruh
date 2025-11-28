


package com.example.vastigruha;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class AdminRoomSingleItemActivity extends AppCompatActivity {

    TextView email, start, end, total, reason;
    Button accept, reject;
    DatabaseReference userLeaveRef, adminLeaveRef, notificationRef;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_room_single_item);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SharedPreferences sharedPreferences = getSharedPreferences("email", Context.MODE_PRIVATE);
        String email1 = sharedPreferences.getString("user_email", "Error");

        notificationRef = FirebaseDatabase.getInstance().getReference().child("/vasti/notification");

        // Save the value in SharedPreferences
//        SharedPreferences sharedPreferences2 = getSharedPreferences("Notificatiion", MODE_PRIVATE);
//        SharedPreferences.Editor editor = sharedPreferences2.edit();
//        editor.putString("email", email1);
//        editor.apply(); // Apply changes

        email = findViewById(R.id.email);
        start = findViewById(R.id.start);
        end = findViewById(R.id.end);
        total = findViewById(R.id.total);
        accept = findViewById(R.id.accept);
        reject = findViewById(R.id.reject);
        reason = findViewById(R.id.reason);

        email.setText(email1);
        start.setText("Start date: " + getIntent().getStringExtra("start"));
        end.setText("End date: " + getIntent().getStringExtra("end"));
        total.setText("Total Days: " + getIntent().getStringExtra("total"));
        reason.setText(getIntent().getStringExtra("reason"));

        SharedPreferences sharedPreferences1 = getSharedPreferences("Notification", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences1.edit();
        editor.putString("email", email1); // Example email
        editor.apply();


        String key1 = getIntent().getStringExtra("leave_key");
        String userEmail = email1.replace(".", "_");

        // Debugging logs
        Log.d("FirebaseDebug", "Leave Key: " + key1);
        Log.d("FirebaseDebug", "User Email: " + userEmail);

        if (key1 == null || email1 == null) {
            Toast.makeText(this, "Error: Missing required data", Toast.LENGTH_SHORT).show();
            return;
        }

        // Reference to user's leave data
        userLeaveRef = FirebaseDatabase.getInstance().getReference("vasti")
                .child("leave").child(userEmail).child(key1);

        // Reference to admin leave data
        adminLeaveRef = FirebaseDatabase.getInstance().getReference("vasti")
                .child("admin").child("leave").child(key1);

        accept.setOnClickListener(v -> {
            updateLeaveStatus("Accepted");
            notificationRef.setValue("Accepted");
        });
        reject.setOnClickListener(v -> {
            updateLeaveStatus("Rejected");
            notificationRef.setValue("Rejected");
        });
    }

    private void updateLeaveStatus(String status) {
        if (userLeaveRef == null || adminLeaveRef == null) {
            Toast.makeText(this, "Database reference is null", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("status", status);

        // Update user leave data
        userLeaveRef.updateChildren(updates).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "User status updated to " + status, Toast.LENGTH_SHORT).show();

                // Upload to admin path
                uploadToAdmin(status);
//                Intent i = new Intent(AdminRoomSingleItemActivity.this,)
            } else {
                Toast.makeText(this, "Failed to update user status", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void uploadToAdmin(String status) {
        String id = getIntent().getStringExtra("leave_key");

        Map<String, Object> adminData = new HashMap<>();
        adminData.put("email", email.getText().toString());
        adminData.put("date_start", getIntent().getStringExtra("start"));
        adminData.put("date_end", getIntent().getStringExtra("end"));
        adminData.put("status", status);
        adminData.put("reason", getIntent().getStringExtra("reason"));
        adminData.put("total", total.getText().toString());

        adminLeaveRef.setValue(adminData).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                // Check if email matches
                adminLeaveRef.child("email").get().addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        String storedEmail = snapshot.getValue(String.class);
                        String currentEmail = email.getText().toString();

                        if (storedEmail != null && storedEmail.equals(currentEmail)) {
                            // Delete the entire node
                            FirebaseDatabase.getInstance().getReference("vasti")
                                    .child("admin").child("leave").child(id)
                                    .removeValue()
                                    .addOnCompleteListener(deleteTask -> {
                                        if (deleteTask.isSuccessful()) {
                                            Toast.makeText(this, "Request deleted from admin path", Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(this, "Failed to delete admin data", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        } else {
                            Toast.makeText(this, "Emails do not match. Not deleting.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "No email found at admin path", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(this, "Failed to upload data to admin", Toast.LENGTH_SHORT).show();
            }
        });
    }

}
