package com.example.vastigruha;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class MentorComplaintFragment extends Fragment {

    private ArrayList<ComplaintModel> recycleList;
    private RecyclerView recyclerView;
    private FirebaseDatabase firebaseDatabase;
    private ComplaintAdapter recycleAdapter;

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_mentor_complaint, container, false);

        firebaseDatabase = FirebaseDatabase.getInstance();
        recyclerView = view.findViewById(R.id.recycler_view);

        recycleList = new ArrayList<>();
        recycleAdapter = new ComplaintAdapter(recycleList, getContext());

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setNestedScrollingEnabled(false);
        recyclerView.setAdapter(recycleAdapter);
//        registerComplaint = view.findViewById(R.id.registerComplaint);
        fetchRoomData();
        return view;
    }

    private void fetchRoomData() {
        firebaseDatabase.getReference().child("vasti/complaint").addListenerForSingleValueEvent(new ValueEventListener() {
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