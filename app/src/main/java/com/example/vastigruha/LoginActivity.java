package com.example.vastigruha;

import android.os.Bundle;
import android.widget.RadioGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

public class LoginActivity extends AppCompatActivity {
    private RadioGroup radioGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        
        // Ensure R.id.main exists in the layout
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        // Initialize RadioGroup
        radioGroup = findViewById(R.id.radio_group);

        // Load default fragment (Student Login)
        replaceFragment(new LoginStudentFragment());

        // Listener for RadioGroup changes
        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            Fragment selectedFragment;

            if (checkedId == R.id.rb_admin) {
                selectedFragment = new LoginAdminFragment();
            } else if (checkedId == R.id.rb_mentor) {
                selectedFragment = new LoginMentorFragment();
            } else {
                selectedFragment = new LoginStudentFragment();
            }

            replaceFragment(selectedFragment);
        });
    }

    private void replaceFragment(@NonNull Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }
}
