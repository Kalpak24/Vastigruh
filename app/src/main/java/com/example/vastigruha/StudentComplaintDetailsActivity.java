package com.example.vastigruha;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;

public class StudentComplaintDetailsActivity extends AppCompatActivity {
ImageView image1,image2,image3;
TextView room_name,room_location;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_student_complaint_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        image1 = findViewById(R.id.image1);
        image2 = findViewById(R.id.image2);
        image3 = findViewById(R.id.image3);
        room_name = findViewById(R.id.room_name);
        room_location = findViewById(R.id.room_location);
//        image1 = findViewById(R.id.image1);


        room_name.setText(getIntent().getStringExtra("title"));
        room_location.setText(getIntent().getStringExtra("des"));
        loadImage(getIntent().getStringExtra("img1"), image1);
        loadImage(getIntent().getStringExtra("img2"), image2);
        loadImage(getIntent().getStringExtra("img3"), image3);


    }
    private void loadImage(String url, ImageView imageView) {
        if (url != null && !url.isEmpty()) {
            Glide.with(this)
                    .load(url)
                    .placeholder(R.drawable.photo) // Optional placeholder image
//                    .error(R.drawable.error) // Optional error image
                    .into(imageView);
        }
    }
}