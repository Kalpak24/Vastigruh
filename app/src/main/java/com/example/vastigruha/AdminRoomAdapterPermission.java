package com.example.vastigruha;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class AdminRoomAdapterPermission extends RecyclerView.Adapter<AdminRoomAdapterPermission.ViewHolderRoom> {

    private ArrayList<LeaveModel> room_list;
    private Context room_context;

    public AdminRoomAdapterPermission(ArrayList<LeaveModel> room_list, Context room_context) {
        this.room_list = room_list;
        this.room_context = room_context;
    }

    @NonNull
    @Override
    public ViewHolderRoom onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(room_context).inflate(R.layout.leave_eamil_inside_look, parent, false);
        return new ViewHolderRoom(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderRoom holder, int position) {
        LeaveModel model = room_list.get(position);
        String nodeKey = model.getKey(); // Get the unique node key

        SharedPreferences sharedPreferences = room_context.getSharedPreferences("email", Context.MODE_PRIVATE);
        String email = sharedPreferences.getString("user_email", "Error");

        // Fetch start and end dates from the model
        String start = model.getDate_start();
        String end = model.getDate_end();

        // Calculate the total number of days
        String total_days = calculateDaysGap(start, end);

        // Set the values to UI components
        holder.name_text.setText(email);
        holder.days.setText(total_days);
        holder.status.setText(model.getStatus());
        holder.tv_leave_description2.setText(model.getReason());

        holder.itemView.setOnClickListener(v -> {

            Intent i = new Intent(room_context, AdminRoomSingleItemActivity.class);
            i.putExtra("leave_key", nodeKey);
            i.putExtra("total",total_days);
            i.putExtra("start", model.getDate_start());
            i.putExtra("end", model.getDate_end());
            i.putExtra("status", model.getStatus());
            i.putExtra("reason", model.getReason());

            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            room_context.startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return room_list.size();
    }

    public static class ViewHolderRoom extends RecyclerView.ViewHolder {
        TextView tv_leave_description2, days, name_text,status;

        public ViewHolderRoom(@NonNull View itemView) {
            super(itemView);
            name_text = itemView.findViewById(R.id.name_text);
            days = itemView.findViewById(R.id.tv_leave_title2);
            tv_leave_description2 = itemView.findViewById(R.id.tv_leave_description2);
            status = itemView.findViewById(R.id.status);
        }
    }

    // Method to calculate the difference between two dates
    private String calculateDaysGap(String startDate, String endDate) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        try {
            Date start = sdf.parse(startDate);
            Date end = sdf.parse(endDate);

            if (start != null && end != null) {
                long diffInMillis = end.getTime() - start.getTime();
                long daysDiff = TimeUnit.MILLISECONDS.toDays(diffInMillis) + 1; // Including last day
                return String.valueOf(daysDiff);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return "0"; // Default if parsing fails
    }
}
