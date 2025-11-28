package com.example.vastigruha;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ComplaintAdapterStudent extends RecyclerView.Adapter<ComplaintAdapterStudent.ViewHolderComplaint> {

    private ArrayList<ComplaintModel> complaintList;
    private Context complaintContext;

    public ComplaintAdapterStudent(ArrayList<ComplaintModel> complaintList, Context complaintContext) {
        this.complaintList = complaintList;
        this.complaintContext = complaintContext;
    }

    @NonNull
    @Override
    public ComplaintAdapterStudent.ViewHolderComplaint onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(complaintContext).inflate(R.layout.complaint_look_student, parent, false);
        return new ComplaintAdapterStudent.ViewHolderComplaint(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ComplaintAdapterStudent.ViewHolderComplaint holder, int position) {
        ComplaintModel model = complaintList.get(position);

        holder.tvComplaintTitle.setText(model.getEmail());
        holder.tvComplaintReason.setText(model.getTitle());
        holder.rl1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i  =new Intent(complaintContext, StudentComplaintDetailsActivity.class);
                i.putExtra("title",model.getTitle());
                i.putExtra("des",model.getDescription());
//                i.putExtra("img1",model.getImageUrls());
                i.putExtra("img1", model.getImageUrls().get(0)); // Get the first image
                i.putExtra("img2", model.getImageUrls().get(1)); // Get the first image
                i.putExtra("img3", model.getImageUrls().get(2)); // Get the first image

                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                complaintContext.startActivity(i);
            }
        });


    }

    @Override
    public int getItemCount() {
        return complaintList.size();
    }

    public static class ViewHolderComplaint extends RecyclerView.ViewHolder {
        TextView tvComplaintTitle, tvComplaintReason;
        RelativeLayout rl1;

        public ViewHolderComplaint(@NonNull View itemView) {
            super(itemView);
            tvComplaintTitle = itemView.findViewById(R.id.tv_complaint_title);
            tvComplaintReason = itemView.findViewById(R.id.tv_complaint_reason);
            rl1 = itemView.findViewById(R.id.rl1);
        }
    }
}

