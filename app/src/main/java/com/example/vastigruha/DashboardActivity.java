package com.example.vastigruha;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class DashboardActivity extends AppCompatActivity {
    AppCompatButton applyLeave, complaints;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        applyLeave = findViewById(R.id.applyLeave);
        complaints = findViewById(R.id.complaints);

        applyLeave.setOnClickListener(v -> {
            Intent i = new Intent(DashboardActivity.this, LeaveActivity.class);
            startActivity(i);
        });

        complaints.setOnClickListener(v -> {
            Intent i = new Intent(DashboardActivity.this, ComplaintActivity.class);
            startActivity(i);
        });

    }
}