package com.example.vastigruha;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoginStudentFragment extends Fragment {

    private EditText input_username, input_password;
    private TextView forget, login_student_signup;
    private Button button_login;
    private FirebaseAuth mAuth;
    private ProgressDialog progressDialog;
    private DatabaseReference rootRef;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login_student, container, false);

        // Initialize UI elements
        input_username = view.findViewById(R.id.input_username);
        input_password = view.findViewById(R.id.input_password);
        forget = view.findViewById(R.id.forget);
        button_login = view.findViewById(R.id.button_login);
        login_student_signup = view.findViewById(R.id.login_student_signup);

        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("MyPreferences", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        // Initialize Firebase and ProgressDialog
        mAuth = FirebaseAuth.getInstance();
        progressDialog = new ProgressDialog(getContext());
        progressDialog.setMessage("Logging in...");
        progressDialog.setCancelable(false);

        // Initialize Firebase database reference
        rootRef = FirebaseDatabase.getInstance().getReference("vasti/account");

        // Check if user is already logged in
        if (mAuth.getCurrentUser() != null) {
            progressDialog.show();
            navigateBasedOnRole(mAuth.getCurrentUser().getUid());
        }

        // Login button click listener
        button_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String email = input_username.getText().toString().trim();
                final String password = input_password.getText().toString().trim();

                // Save email to SharedPreferences
                editor.putString("login_email", email);
                editor.apply();

                if (!email.isEmpty() && !password.isEmpty()) {
                    progressDialog.show();
                    mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(requireActivity(), new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (!task.isSuccessful()) {
                                showErrorDialog("Authentication Failed", task.getException().getMessage());
                            } else {
                                // Navigate based on the user role
                                navigateBasedOnRole(mAuth.getCurrentUser().getUid());
                            }
                            progressDialog.dismiss();
                        }
                    });
                } else {
                    Toast.makeText(getContext(), "Please fill all the fields.", Toast.LENGTH_LONG).show();
                }
            }
        });

        // Sign-up text click listener
        login_student_signup.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), SignupActivity.class);
            startActivity(intent);
        });

        // Forget password click listener
        forget.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), ForgotPasswordActivity.class);
            startActivity(intent);
        });

        return view;
    }

    /**
     * Navigates the user to the appropriate activity based on their role.
     */
    private void navigateBasedOnRole(String userId) {
        checkRole(userId, "admin", AdminDashboardActivity.class);
        checkRole(userId, "student", StudentDashboardActivity.class);
        checkRole(userId, "mentor", MentorDashboardActivity.class);
    }

    private void checkRole(String userId, String role, final Class<?> destinationActivity) {
        rootRef.child(role).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    if (snapshot.getKey().equals(userId)) {
                        String roleName = snapshot.child("Role").getValue(String.class);
                        if (role.equalsIgnoreCase(roleName)) {
                            Intent intent = new Intent(getActivity(), destinationActivity);
                            startActivity(intent);
                            requireActivity().finish();
                            return; // Exit after finding a match
                        }
                    }
                }
                progressDialog.dismiss();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                showErrorDialog("Database Error", "Error validating " + role + " role.");
                progressDialog.dismiss();
            }
        });
    }

    private void showErrorDialog(String title, String message) {
        new AlertDialog.Builder(getContext()).setTitle(title).setMessage(message).setPositiveButton("OK", (dialog, which) -> dialog.dismiss()).show();
    }
}
