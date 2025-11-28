package com.example.vastigruha;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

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
import java.util.HashMap;

public class StudentProfileEditActivity extends AppCompatActivity {

    private DatabaseReference databaseReference;
    private StorageReference storageReference;
    private EditText input_full_name, input_email;
    private EditText input_roll_no, input_room_no, input_parent_no, input_phone_no;
    private MaterialButton saveChanges;
    private ImageView profile_image;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_student_profile_edit);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI components
        input_email = findViewById(R.id.input_email);
        input_full_name = findViewById(R.id.input_full_name);
        input_roll_no = findViewById(R.id.input_roll_no);
        input_room_no = findViewById(R.id.input_room_no);
        input_parent_no = findViewById(R.id.input_parent_no);
        input_phone_no = findViewById(R.id.input_phone_no);
        saveChanges = findViewById(R.id.saveChanges);
        profile_image = findViewById(R.id.profile_image);

        // Initialize Firebase references
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        databaseReference = FirebaseDatabase.getInstance().getReference("vasti/account/student");
        storageReference = FirebaseStorage.getInstance().getReference("profile_images/" + currentUserId);

        // Initialize ProgressDialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Saving changes...");
        progressDialog.setCancelable(false); // Disable canceling during upload

        // Fetch profile data and load into UI
        databaseReference.child(currentUserId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    input_full_name.setText(snapshot.child("Name").getValue(String.class));
                    input_roll_no.setText(snapshot.child("RollNo").getValue(String.class));
                    input_room_no.setText(snapshot.child("RoomNo").getValue(String.class));
                    input_parent_no.setText(snapshot.child("ParentNo").getValue(String.class));
                    input_phone_no.setText(snapshot.child("PhoneNo").getValue(String.class));

                    // Load and display the profile image if it exists
                    String profileImageUrl = snapshot.child("ProfileImage").getValue(String.class);
                    if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                        Glide.with(StudentProfileEditActivity.this).load(profileImageUrl).placeholder(R.drawable.baseline_person_add_24) // Placeholder image
                                .error(R.drawable.baseline_person_add_24) // Error image
                                .into(profile_image);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e("FirebaseError", "Error fetching data", error.toException());
            }
        });

        String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        if (email != null) {
            input_email.setText(email); // Set the email to the TextView
        }

        // Set up the click listener for the profile image
        profile_image.setOnClickListener(v -> openImageSelector());

        // Save changes to Firebase
        saveChanges.setOnClickListener(v -> {
            // Show the progress dialog
            progressDialog.show();
            saveProfileData(currentUserId);
            Intent i = new Intent(StudentProfileEditActivity.this,StudentDashboardActivity.class);
            startActivity(i);

        });
    }

    // Method to open the image selector
    private void openImageSelector() {
        Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, 1);
    }

    // Method to handle image selection result
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            profile_image.setImageURI(imageUri);
            uploadProfileImage(imageUri);
        }
    }

    // Method to upload the selected image to Firebase
    private void uploadProfileImage(Uri imageUri) {
        storageReference.putFile(imageUri).addOnSuccessListener(taskSnapshot -> {
            storageReference.getDownloadUrl().addOnSuccessListener(uri -> {
                String imageUrl = uri.toString();
                databaseReference.child(FirebaseAuth.getInstance().getCurrentUser().getUid()).child("ProfileImage").setValue(imageUrl);
            });
        }).addOnFailureListener(e -> Log.e("FirebaseError", "Image upload failed", e));
    }

    // Method to save profile data to Firebase
    private void saveProfileData(String userId) {
        HashMap<String, String> profileData = new HashMap<>();
        profileData.put("Name", input_full_name.getText().toString());
        profileData.put("Email", input_email.getText().toString());
        profileData.put("RollNo", input_roll_no.getText().toString());
        profileData.put("RoomNo", input_room_no.getText().toString());
        profileData.put("ParentNo", input_parent_no.getText().toString());
        profileData.put("PhoneNo", input_phone_no.getText().toString());

        databaseReference.child(userId).updateChildren((HashMap) profileData).addOnSuccessListener(aVoid -> {
            // Dismiss the progress dialog once save is successful
            progressDialog.dismiss();
            Log.d("FirebaseSuccess", "Profile updated successfully");
        }).addOnFailureListener(e -> {
            // Dismiss the progress dialog and handle failure
            progressDialog.dismiss();
            Log.e("FirebaseError", "Profile update failed", e);
        });
    }
}
