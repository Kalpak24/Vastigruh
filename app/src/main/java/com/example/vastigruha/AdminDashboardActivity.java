package com.example.vastigruha;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.FirebaseDatabase;

public class AdminDashboardActivity extends AppCompatActivity {
    BottomNavigationView bottomNavigationView;
    CardView slideDown;
    RelativeLayout popupLayout;
    TextInputEditText input_complaint_title;
    Button newAnnouncement;

    private FirebaseDatabase database;
    private ProgressDialog dialog;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dashboard);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, systemBars.bottom);
            return insets;
        });

        database = FirebaseDatabase.getInstance();
        dialog = new ProgressDialog(this);
        dialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        dialog.setMessage("Please wait...");
        dialog.setCancelable(false);
        dialog.setTitle("Uploading");
        dialog.setCanceledOnTouchOutside(false);

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        slideDown = findViewById(R.id.slideDown);
        popupLayout = findViewById(R.id.popupLayout);

        input_complaint_title = findViewById(R.id.input_complaint_title);
        newAnnouncement = findViewById(R.id.newAnnouncement);

        // Load the default fragment (AdminHomeFragment)
        if (savedInstanceState == null) {
            replaceFragment(new AdminHomeFragment());
        }

        // Handle newAnnouncement button click to upload the notice
        newAnnouncement.setOnClickListener(v -> {
            dialog.show();

            // Create the model for the notice
            NoticeModel model = new NoticeModel();
            model.setNotice(input_complaint_title.getText().toString());

            // Upload the notice to Firebase Realtime Database
            database.getReference().child("vasti/notices").push().setValue(model)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(AdminDashboardActivity.this, "Notice Uploaded!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    })
                    .addOnFailureListener(e -> {
                        dialog.dismiss();
                        Toast.makeText(AdminDashboardActivity.this, "Error uploading notice", Toast.LENGTH_SHORT).show();
                    });
        });

        // Set up the BottomNavigationView listener
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment;
            if (item.getItemId() == R.id.status) {
                selectedFragment = new AdminLeaveStatusFragment();
            } else if (item.getItemId() == R.id.complaint) {
                selectedFragment = new AdminComplaintFragment();
            } else if (item.getItemId() == R.id.leave) {
                selectedFragment = new AdminLeaveFragment();
            } else {
                selectedFragment = new AdminHomeFragment();
            }

            replaceFragment(selectedFragment);
            return true;
        });

        // Handle slide down animation for popupLayout visibility
        slideDown.setOnClickListener(v -> {
            Animation slideDownAnimation = AnimationUtils.loadAnimation(AdminDashboardActivity.this, R.anim.slide_down);
            popupLayout.startAnimation(slideDownAnimation);
            slideDownAnimation.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {
                }

                @Override
                public void onAnimationEnd(Animation animation) {
                    popupLayout.setVisibility(View.GONE);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {
                }
            });
        });
    }

    // Method to replace fragments
    private void replaceFragment(@NonNull Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);

        // Optionally add to backstack if you want back navigation between fragments
        // transaction.addToBackStack(null);

        transaction.commit();
    }
}
