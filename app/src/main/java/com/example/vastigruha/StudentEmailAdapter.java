package com.example.vastigruha;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import org.w3c.dom.Node;

import java.util.List;

public class StudentEmailAdapter extends RecyclerView.Adapter<StudentEmailAdapter.ViewHolderEmail> {

    private List<Node> nodeList;  // List of Node objects (instead of String)
    private Context leaveContext;

    public StudentEmailAdapter(List<Node> nodeList, Context leaveContext) {
        this.nodeList = nodeList;
        this.leaveContext = leaveContext;
    }

    @NonNull
    @Override
    public ViewHolderEmail onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.leave_look, parent, false);
        return new ViewHolderEmail(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderEmail holder, int position) {
        Node node = nodeList.get(position);

        // Set the node name and other fields for each item in RecyclerView
        holder.nodeNameTextView.setText(node.getNodeName());
//        holder.otherFieldTextView.setText(node.getOtherField());  // Add other fields if needed

        // Set OnClickListener using lambda
        holder.itemView.setOnClickListener(v -> {
            // Create an Intent to start AdminRoomSingleActivity
            Intent i = new Intent(leaveContext, AdminLeaveSingleActivity.class);

            // Pass the node details (nodeName or other field) as an extra
            i.putExtra("admin_owner_email", node.getNodeName());

            // Set flags if needed
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            // Start the activity using ContextCompat
            ContextCompat.startActivity(leaveContext, i, null);
        });
    }

    @Override
    public int getItemCount() {
        return (nodeList != null ? nodeList.size() : 0);
    }

    public class ViewHolderEmail extends RecyclerView.ViewHolder {

        TextView nodeNameTextView;
        TextView otherFieldTextView;  // Add this for additional fields

        public ViewHolderEmail(@NonNull View itemView) {
            super(itemView);
            nodeNameTextView = itemView.findViewById(R.id.student_name);  // Ensure this ID exists
//            otherFieldTextView = itemView.findViewById(R.id.other_field);  // Ensure this ID exists
        }
    }
}
