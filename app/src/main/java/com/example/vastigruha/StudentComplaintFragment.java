package com.example.vastigruha;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class StudentComplaintFragment extends Fragment {
//public class StudentComplaintFragment extends Fragment {

    private AppCompatButton registerComplaint;
    private ArrayList<ComplaintModel> recycleList;
    private RecyclerView recyclerView;
    private FirebaseDatabase firebaseDatabase;
    private ComplaintAdapterStudent recycleAdapter;
    private String sanitizedEmail; // Declare at class level

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_student_complaint, container, false);

        String email = FirebaseAuth.getInstance().getCurrentUser() != null ? FirebaseAuth.getInstance().getCurrentUser().getEmail() : "default";

        sanitizedEmail = email.replace(".", "_"); // Assign to class variable

        firebaseDatabase = FirebaseDatabase.getInstance();
        recyclerView = view.findViewById(R.id.recycler_view);

        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("vasti/account/student");
        // Initialize UI components
        recycleList = new ArrayList<>();
        recycleAdapter = new ComplaintAdapterStudent(recycleList, getContext());

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setNestedScrollingEnabled(false);
        recyclerView.setAdapter(recycleAdapter);

        registerComplaint = view.findViewById(R.id.registerComplaint);

        // Handle button click for registering complaints
        registerComplaint.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), RegisterComplaintActivity.class);
            startActivity(intent);
        });

        fetchRoomData(); // Call function
        return view;
    }

    private void fetchRoomData() {
        firebaseDatabase.getReference().child("vasti/complaint").addListenerForSingleValueEvent(new ValueEventListener() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                recycleList.clear(); // Clear old data

                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    ComplaintModel complaintModel = dataSnapshot.getValue(ComplaintModel.class);
                    if (complaintModel != null) {
                        recycleList.add(complaintModel); // Add data to list
                    }
                }

                recycleAdapter.notifyDataSetChanged(); // Update UI
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to fetch data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}



