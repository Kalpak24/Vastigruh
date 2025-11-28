package com.example.vastigruha;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SignUpMentorActivity extends AppCompatActivity {
    private TextView signup_student_login;
    private EditText fullName, inputemail, inputpassword, retypePassword;
    private Button btnSignup;
    private ProgressDialog pd;
    private FirebaseAuth mAuth;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up_mentor);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Initialize UI components
        signup_student_login = findViewById(R.id.signup_student_login);
        fullName = findViewById(R.id.input_fullName);
        inputemail = findViewById(R.id.input_userEmail);
        inputpassword = findViewById(R.id.input_password);
        retypePassword = findViewById(R.id.input_password_confirm);
        btnSignup = findViewById(R.id.button_register);

        // Initialize ActionBar
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("Create Mentor Account");
        }

        pd = new ProgressDialog(this);
        pd.setMessage("Please wait...");
        pd.setCancelable(false);

        // Handle signup button click
        btnSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });
    }

    private void registerUser() {
        final String name = fullName.getText().toString().trim();
        final String email = inputemail.getText().toString().trim();
        final String password = inputpassword.getText().toString().trim();
        final String confirmPassword = retypePassword.getText().toString().trim();

        // Validate input fields
        if (name.isEmpty() || name.length() <= 2) {
            showToast("Please enter a valid Name.");
            fullName.requestFocus();
            return;
        }

        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Please enter a valid Email.");
            inputemail.requestFocus();
            return;
        }

        if (password.isEmpty() || password.length() <= 5) {
            showToast("Password must be at least 6 characters.");
            inputpassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            showToast("Passwords do not match.");
            retypePassword.requestFocus();
            return;
        }

        pd.show();

        // Firebase Authentication - Create User
        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) {
                        storeUserInDatabase(user.getUid(), name, email);
                    }
                } else {
                    pd.dismiss();
                    showToast("Failed to create account. " + task.getException().getMessage());
                }
            }
        });
    }

    private void storeUserInDatabase(String userId, String name, String email) {
        DatabaseReference db_ref = FirebaseDatabase.getInstance().getReference("/vasti/account/mentor");
        db_ref.child(userId).child("Name").setValue(name);
        db_ref.child(userId).child("Email").setValue(email);
        db_ref.child(userId).child("Role").setValue("Mentor").addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                pd.dismiss();
                if (task.isSuccessful()) {
                    showToast("Mentor account created successfully!");
                    finish();
                } else {
                    showToast("Failed to store user data. Try again!");
                }
            }
        });
    }

    private void showToast(String message) {
        Toast.makeText(SignUpMentorActivity.this, message, Toast.LENGTH_LONG).show();
    }
}
