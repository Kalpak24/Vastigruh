package com.example.vastigruha;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class StudentHomeFragment extends Fragment {
    AppCompatButton applyLeave;
    TextView name;
    ImageView user;

    private FirebaseDatabase firebaseDatabase;
    RelativeLayout popupLayout;
    private ArrayList<NoticeModel> recycleList;
    private RecyclerView recyclerView;

    private DatabaseReference databaseReference;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_student_home, container, false);

        firebaseDatabase = FirebaseDatabase.getInstance();
        recycleList = new ArrayList<>();
        recyclerView = view.findViewById(R.id.recyclerView);

        applyLeave = view.findViewById(R.id.applyLeave);
        user = view.findViewById(R.id.user);
        name = view.findViewById(R.id.name);

        NoticeAdapter recycleAdapter = new NoticeAdapter(recycleList,getContext());
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setNestedScrollingEnabled(false);
        recyclerView.setAdapter(recycleAdapter);

        firebaseDatabase.getReference().child("vasti/notices")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
//                    public void onDataChange(@NonNull DataSnapshot snapshot) {
//                        for (DataSnapshot dataSnapshot : snapshot.getChildren()){
//                            NoticeModel noticeModel = dataSnapshot.getValue(NoticeModel.class);
//                        }
//                        recycleAdapter.notifyDataSetChanged();
//                    }
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        // Clear the existing data to avoid duplicates when the data is updated
                        recycleList.clear();

                        // Loop through each child of the snapshot and add it to the list
                        for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                            NoticeModel noticeModel = dataSnapshot.getValue(NoticeModel.class);
                            if (noticeModel != null) {
                                recycleList.add(noticeModel); // Add the new notice to the list
                            }
                        }

                        // Notify the adapter that the data has changed
                        recycleAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });

        // Initialize Firebase database reference
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        databaseReference = FirebaseDatabase.getInstance().getReference("vasti/account/student");

        // Fetch user data from Firebase
        databaseReference.child(currentUserId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Set user name to TextView
                    name.setText(snapshot.child("Name").getValue(String.class));

                    // Fetch and load profile image
                    String profileImageUrl = snapshot.child("ProfileImage").getValue(String.class);
                    if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                        // Use Glide to load the image into the ImageView
                        Glide.with(StudentHomeFragment.this)
                                .load(profileImageUrl)
                                .placeholder(R.drawable.baseline_person_add_24) // Placeholder image
                                .error(R.drawable.baseline_person_add_24) // Error image
                                .into(user);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Handle any errors while fetching data
            }
        });

        // Set onClickListener for applyLeave button
        applyLeave.setOnClickListener(v -> {
            Intent i = new Intent(getActivity(), LeaveActivity.class);
            startActivity(i);
        });

        return view;
    }
}
