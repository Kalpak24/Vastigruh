package com.example.vastigruha;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RegisterComplaintActivity extends AppCompatActivity {

    private EditText input_complaint_title, input_complaint_description;
    private Button btn_submit_complaint;
    private ImageView image1, image2, image3;
    private static final int PICK_IMAGE_REQUEST_1 = 1;
    private static final int PICK_IMAGE_REQUEST_2 = 2;
    private static final int PICK_IMAGE_REQUEST_3 = 3;
    private Uri imageUri1, imageUri2, imageUri3;

    private ProgressDialog progressDialog;
    private String email;

    private FirebaseStorage firebaseStorage;
    private FirebaseDatabase firebaseDatabase;
    private DatabaseReference complaintsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_complaint);

        // Get user email
        email = FirebaseAuth.getInstance().getCurrentUser() != null ?
                FirebaseAuth.getInstance().getCurrentUser().getEmail() : "default";

        // Sanitize email for Firebase usage
        String sanitizedEmail = email.replace(".", "_");

        // Initialize Firebase
        firebaseStorage = FirebaseStorage.getInstance();
        firebaseDatabase = FirebaseDatabase.getInstance();
        complaintsRef = firebaseDatabase.getReference("vasti/complaint");

        input_complaint_title = findViewById(R.id.input_complaint_title);
        input_complaint_description = findViewById(R.id.input_complaint_description);
        btn_submit_complaint = findViewById(R.id.btn_submit_complaint);
        image1 = findViewById(R.id.image1);
        image2 = findViewById(R.id.image2);
        image3 = findViewById(R.id.image3);

        image1.setOnClickListener(v -> pickImageFromGallery(PICK_IMAGE_REQUEST_1));
        image2.setOnClickListener(v -> pickImageFromGallery(PICK_IMAGE_REQUEST_2));
        image3.setOnClickListener(v -> pickImageFromGallery(PICK_IMAGE_REQUEST_3));

        btn_submit_complaint.setOnClickListener(v -> submitComplaint());
    }

    private void pickImageFromGallery(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                switch (requestCode) {
                    case PICK_IMAGE_REQUEST_1:
                        image1.setImageURI(imageUri);
                        imageUri1 = imageUri;
                        break;
                    case PICK_IMAGE_REQUEST_2:
                        image2.setImageURI(imageUri);
                        imageUri2 = imageUri;
                        break;
                    case PICK_IMAGE_REQUEST_3:
                        image3.setImageURI(imageUri);
                        imageUri3 = imageUri;
                        break;
                }
            }
        }
    }

    private void submitComplaint() {
        String title = input_complaint_title.getText().toString().trim();
        String description = input_complaint_description.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty() || imageUri1 == null || imageUri2 == null || imageUri3 == null) {
            Toast.makeText(this, "Please fill all fields and upload all images", Toast.LENGTH_SHORT).show();
            return;
        }

        showProgressDialog();
        uploadImagesToFirebase(title, description);
    }

    private void showProgressDialog() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Uploading complaint... Please wait.");
        progressDialog.setCancelable(false);
        progressDialog.show();
    }

    private void hideProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    private void uploadImagesToFirebase(String title, String description) {
        String sanitizedEmail = email.replace(".", "_");
        StorageReference storageRef = firebaseStorage.getReference("vasti/complaint/" + sanitizedEmail);

        List<UploadTask> uploadTasks = new ArrayList<>();
        List<String> uploadedImageUrls = new ArrayList<>();

        List<Uri> imageUris = new ArrayList<>();
        imageUris.add(imageUri1);
        imageUris.add(imageUri2);
        imageUris.add(imageUri3);

        for (Uri imageUri : imageUris) {
            StorageReference imageRef = storageRef.child(UUID.randomUUID().toString() + ".jpg");
            UploadTask uploadTask = imageRef.putFile(imageUri);
            uploadTasks.add(uploadTask);

            uploadTask.continueWithTask(task -> {
                if (!task.isSuccessful()) {
                    throw task.getException();
                }
                return imageRef.getDownloadUrl();
            }).addOnSuccessListener(uri -> {
                uploadedImageUrls.add(uri.toString());
                if (uploadedImageUrls.size() == imageUris.size()) {
                    uploadComplaintToDatabase(title, description, uploadedImageUrls);
                }
            }).addOnFailureListener(e -> handleUploadFailure());
        }
    }

    private void handleUploadFailure() {
        hideProgressDialog();
        Toast.makeText(this, "Image upload failed. Please try again.", Toast.LENGTH_SHORT).show();
    }

    private void uploadComplaintToDatabase(String title, String description, List<String> imageUrls) {
        String complaintId = complaintsRef.push().getKey();
        if (complaintId == null) {
            handleUploadFailure();
            return;
        }


//        ComplaintModel complaint = new ComplaintModel(complaintId, title, description, imageUrls, email);
        String timestamp = String.valueOf(System.currentTimeMillis()); // Generate a timestamp
        ComplaintModel complaint = new ComplaintModel(complaintId, title, description, imageUrls, email, timestamp);

        complaintsRef.child(complaintId).setValue(complaint).addOnCompleteListener(task -> {
            hideProgressDialog();
            if (task.isSuccessful()) {
                Toast.makeText(this, "Complaint registered successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to register complaint. Try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
