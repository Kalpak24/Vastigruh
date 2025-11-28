package com.example.vastigruha;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AdminComplaintDetailsActivity extends AppCompatActivity {
    ImageView image1, image2, image3;
    Button delete;
    TextView room_name, room_location;
    DatabaseReference databaseReference;
    String complaintKey;  // To hold the unique key of the complaint

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_complaint_details);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI Components
        image1 = findViewById(R.id.image1);
        image2 = findViewById(R.id.image2);
        image3 = findViewById(R.id.image3);
        room_name = findViewById(R.id.room_name);
        room_location = findViewById(R.id.room_location);
        delete = findViewById(R.id.delete);

        // Get data from Intent
        room_name.setText(getIntent().getStringExtra("title"));
        room_location.setText(getIntent().getStringExtra("des"));
        loadImage(getIntent().getStringExtra("img1"), image1);
        loadImage(getIntent().getStringExtra("img2"), image2);
        loadImage(getIntent().getStringExtra("img3"), image3);

        // Get complaint key from Intent
        complaintKey = getIntent().getStringExtra("com");

        // Initialize Firebase Database reference
        databaseReference = FirebaseDatabase.getInstance().getReference("complaints");

        // Handle Delete Button Click
        delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteComplaint();
            }
        });
    }

    // Function to load images using Glide
    private void loadImage(String url, ImageView imageView) {
        if (url != null && !url.isEmpty()) {
            Glide.with(this)
                    .load(url)
                    .placeholder(R.drawable.photo) // Optional placeholder image
                    .into(imageView);
        }
    }

    // Function to delete complaint from Firebase
    private void deleteComplaint() {
        if (complaintKey == null || complaintKey.isEmpty()) {
            Toast.makeText(this, "Invalid complaint key", Toast.LENGTH_SHORT).show();
            return;
        }

        // Correct Firebase reference based on your database structure
        DatabaseReference complaintRef = FirebaseDatabase.getInstance().getReference("vasti/complaint");

        // Delete directly using the complaintKey
        complaintRef.child(complaintKey).removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(AdminComplaintDetailsActivity.this, "Complaint Deleted", Toast.LENGTH_SHORT).show();
                    finish(); // Close activity after deletion
                })
                .addOnFailureListener(e ->
                        Toast.makeText(AdminComplaintDetailsActivity.this, "Failed to delete", Toast.LENGTH_SHORT).show()
                );
    }


}
