package com.example.vastigruha;

import android.content.Intent;
import android.os.Bundle;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class StudentProfileFragment extends Fragment {

    // Declare all views
    CardView editProfile;
    MaterialButton logout;
    ImageView profile_image2;
    TextView name_text, email_text, full_name_value, email_value, roll_no_value, nationality_value, phone_no_value, parent_no_value;
    private DatabaseReference databaseReference;
    private StorageReference storageReference;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_student_profile, container, false);

        // Initialize views
        editProfile = view.findViewById(R.id.edit_button);
        logout = view.findViewById(R.id.logout);
        profile_image2 = view.findViewById(R.id.profile_image2);
        name_text = view.findViewById(R.id.name_text);
        full_name_value = view.findViewById(R.id.full_name_value);
        email_value = view.findViewById(R.id.email_value);  // TextView to display the email
        roll_no_value = view.findViewById(R.id.roll_no_value);
        nationality_value = view.findViewById(R.id.nationality_value);
        email_text = view.findViewById(R.id.email_text);
        phone_no_value = view.findViewById(R.id.phone_no_value);
        parent_no_value = view.findViewById(R.id.parent_no_value);

        // Firebase database reference
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        databaseReference = FirebaseDatabase.getInstance().getReference("vasti/account/student");
        storageReference = FirebaseStorage.getInstance().getReference("profile_images/" + currentUserId);

        // Fetch user data from Firebase Realtime Database
        databaseReference.child(currentUserId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Set user data to respective views
                    name_text.setText(snapshot.child("Name").getValue(String.class));
                    full_name_value.setText(snapshot.child("Name").getValue(String.class));
                    roll_no_value.setText(snapshot.child("RollNo").getValue(String.class));
                    nationality_value.setText(snapshot.child("RoomNo").getValue(String.class)); // Corrected RoomNo field mapping
                    parent_no_value.setText(snapshot.child("ParentNo").getValue(String.class));
                    phone_no_value.setText(snapshot.child("PhoneNo").getValue(String.class));

                    // Load and display the profile image if it exists
                    String profileImageUrl = snapshot.child("ProfileImage").getValue(String.class);
                    if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                        Glide.with(StudentProfileFragment.this)
                                .load(profileImageUrl)
                                .placeholder(R.drawable.baseline_person_add_24) // Placeholder image
                                .error(R.drawable.baseline_person_add_24) // Error image
                                .into(profile_image2);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e("FirebaseError", "Error fetching data", error.toException());
            }
        });

        // Set the email from Firebase Authentication to the email_value TextView
        String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        if (email != null) {
            email_value.setText(email); // Set the email to the TextView
            email_text.setText(email); // Set the email to the TextView
        }

        // Set logout functionality
        logout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut(); // Log out from Firebase
            // Redirect to the LoginActivity (adjust to your login activity)
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            startActivity(intent);
            getActivity().finish(); // Finish the current activity (so the user can't go back to the profile)
        });

        // Set click listener for editing profile
        editProfile.setOnClickListener(v -> {
            Intent i = new Intent(getActivity(), StudentProfileEditActivity.class);
            startActivity(i);
        });

        return view;
    }
}
