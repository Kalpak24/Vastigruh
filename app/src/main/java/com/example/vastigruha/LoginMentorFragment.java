package com.example.vastigruha;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoginMentorFragment extends Fragment {

    private EditText input_username, input_password;
    private TextView forget, login_student_signup;
    private Button button_login;
    private FirebaseAuth mAuth;
    private ProgressDialog pd;
    private DatabaseReference rootRef;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_login_mentor, container, false);

        input_username = view.findViewById(R.id.input_username);
        input_password = view.findViewById(R.id.input_password);
//        forget = view.findViewById(R.id.forget);
        button_login = view.findViewById(R.id.button_login);
//        login_student_signup = view.findViewById(R.id.login_student_signup);

        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("MyPreferences", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        mAuth = FirebaseAuth.getInstance();
        pd = new ProgressDialog(getContext());
        pd.setMessage("Loading...");
        pd.setCancelable(false);

        rootRef = FirebaseDatabase.getInstance().getReference("vasti/account");

        if (mAuth.getCurrentUser() != null) {
            navigateBasedOnRole(mAuth.getCurrentUser().getUid());
        }

        button_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String email = input_username.getText().toString().trim();
                final String password = input_password.getText().toString().trim();

                editor.putString("login_email", email);
                editor.apply();

                if (!email.isEmpty() && !password.isEmpty()) {
                    pd.show();
                    mAuth.signInWithEmailAndPassword(email, password)
                            .addOnCompleteListener(requireActivity(), new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(@NonNull Task<AuthResult> task) {
                                    if (!task.isSuccessful()) {
                                        Toast.makeText(getContext(),
                                                "Authentication Failed",
                                                Toast.LENGTH_LONG).show();
                                        Log.v("error", task.getException().getMessage());
                                    } else {
                                        // Navigate based on the user role
                                        navigateBasedOnRole(mAuth.getCurrentUser().getUid());
                                    }
                                    pd.dismiss();
                                }
                            });
                } else {
                    Toast.makeText(getContext(), "Please fill all the fields.", Toast.LENGTH_LONG).show();
                }
            }
        });


        return view;
    }
    private void navigateBasedOnRole(String userId) {
        // Check for Admin role
        rootRef.child("admin").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String role = dataSnapshot.child("Role").getValue(String.class);
                    if ("Admin".equalsIgnoreCase(role)) {
                        Intent intent = new Intent(getActivity(), AdminDashboardActivity.class);
                        startActivity(intent);
                        requireActivity().finish();
                    }
                } else {
                    // Check for Mentor role
                    rootRef.child("mentor").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                            if (dataSnapshot.exists()) {
                                String role = dataSnapshot.child("Role").getValue(String.class);
                                if ("Mentor".equalsIgnoreCase(role)) {
                                    Intent intent = new Intent(getActivity(), MentorDashboardActivity.class);
                                    startActivity(intent);
                                    requireActivity().finish();
                                }
                            } else {
                                // Check for Student role
                                rootRef.child("student").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                        if (dataSnapshot.exists()) {
                                            String role = dataSnapshot.child("Role").getValue(String.class);
                                            if ("Student".equalsIgnoreCase(role)) {
                                                Intent intent = new Intent(getActivity(), StudentDashboardActivity.class);
                                                startActivity(intent);
                                                requireActivity().finish();
                                            }
                                        } else {
                                            Toast.makeText(getContext(), "Role not found. Contact support.", Toast.LENGTH_LONG).show();
                                            mAuth.signOut();
                                        }
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError databaseError) {
                                        Toast.makeText(getContext(), "Error validating student role.", Toast.LENGTH_LONG).show();
                                    }
                                });
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {
                            Toast.makeText(getContext(), "Error validating mentor role.", Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(getContext(), "Error validating admin role.", Toast.LENGTH_LONG).show();
            }
        });
    }
}

