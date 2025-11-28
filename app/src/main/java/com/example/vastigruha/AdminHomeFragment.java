package com.example.vastigruha;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class AdminHomeFragment extends Fragment {
    ImageView newNotice;

    AppCompatButton reg ,logout, regM;

    private FirebaseDatabase firebaseDatabase;
    RelativeLayout popupLayout;
    private ArrayList<NoticeModel> recycleList;
    private RecyclerView recyclerView;


    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_admin_home, container, false);

        logout = view.findViewById(R.id.logout);
        // Initialize the views
        firebaseDatabase = FirebaseDatabase.getInstance();
        reg = view.findViewById(R.id.reg);
        regM = view.findViewById(R.id.regM);
        newNotice = view.findViewById(R.id.newNotice);
        popupLayout = view.findViewById(R.id.popupLayout); // Correct initialization of popupLayout
        recycleList = new ArrayList<>();
        recyclerView = view.findViewById(R.id.recyclerView);
//        recyclerView = fin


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

        reg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getContext(), SignupActivity.class);
                startActivity(i);
            }
        });

        regM.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getContext(), SignUpMentorActivity.class);
                startActivity(i);
            }
        });

        logout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut(); // Log out from Firebase
            // Redirect to the LoginActivity (adjust to your login activity)
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            startActivity(intent);
            getActivity().finish(); // Finish the current activity (so the user can't go back to the profile)
        });


        newNotice.setOnClickListener(v -> {
            // Find the layout in the hosting activity and make it visible
            popupLayout = requireActivity().findViewById(R.id.popupLayout);
            if (popupLayout != null) {
                popupLayout.setVisibility(View.VISIBLE);
                Animation slideup = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_up);
                popupLayout.startAnimation(slideup);
            }
        });
        return view;
    }
}
