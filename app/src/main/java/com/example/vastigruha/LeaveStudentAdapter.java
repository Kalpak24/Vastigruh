package com.example.vastigruha;

import static android.graphics.Color.GRAY;
import static android.graphics.Color.GREEN;
import static android.graphics.Color.RED;
import static android.graphics.Color.YELLOW;

import android.annotation.SuppressLint;
import android.content.Context;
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

public class LeaveStudentAdapter extends RecyclerView.Adapter<LeaveStudentAdapter.ViewHolderLeave> {

    private ArrayList<LeaveModel> leave_list;
    private Context leave_context;
//    int YELLOW = ContextCompat.getColor(leave_context, R.color.yellow);
//    int GREEN = ContextCompat.getColor(leave_context, R.color.green);
//    int RED = ContextCompat.getColor(leave_context, R.color.red);
//    int GRAY = ContextCompat.getColor(leave_context, R.color.gray);

    public LeaveStudentAdapter(ArrayList<LeaveModel> leave_list, Context leave_context) {
        this.leave_list = leave_list;
        this.leave_context = leave_context;
    }

    @NonNull
    @Override
    public LeaveStudentAdapter.ViewHolderLeave onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(leave_context).inflate(R.layout.leave_look, parent, false);
        return new LeaveStudentAdapter.ViewHolderLeave(view);
    }

    @SuppressLint("ResourceAsColor")
    @Override
    public void onBindViewHolder(@NonNull LeaveStudentAdapter.ViewHolderLeave holder, int position) {
        LeaveModel model = leave_list.get(position);

        String start_date = model.getDate_start(); // e.g., "1/1/2005"
        String end_date = model.getDate_end();     // e.g., "5/1/2005"
        String join_date = start_date + " - " + end_date; // Corrected concatenation

        // Define the date format
        SimpleDateFormat sdf = new SimpleDateFormat("d/M/yyyy", Locale.getDefault());

        try {
            // Convert Strings to Date
            Date startDate = sdf.parse(start_date);
            Date endDate = sdf.parse(end_date);

            if (startDate != null && endDate != null) {
                // Calculate difference in milliseconds
                long diffInMillis = endDate.getTime() - startDate.getTime();

                // Convert milliseconds to days
                long daysDifference = TimeUnit.DAYS.convert(diffInMillis, TimeUnit.MILLISECONDS);

                // Display difference in TextView
                holder.tv_leave_title2.setText(String.valueOf(daysDifference) + " days");
                holder.tv_leave_description2.setText(model.getReason());
                holder.tv_leave_dates2.setText(join_date);
                holder.btn_leave_status2.setText(model.getStatus());
                holder.email.setText(model.getEmail());

                // Get the status and check if it's not null before comparing
                String status = model.getStatus();
                if (status != null) {
                    if (status.equals("Pending")) {
                        holder.btn_leave_status2.setBackgroundColor(YELLOW);
                    } else if (status.equals("Accepted")) {
                        holder.btn_leave_status2.setBackgroundColor(GREEN);
                    } else if (status.equals("Rejected")) {
                        holder.btn_leave_status2.setBackgroundColor(RED);
                    } else {
                        holder.btn_leave_status2.setBackgroundColor(GRAY);
                    }
                } else {
                    // Handle the case when status is null
                    holder.btn_leave_status2.setBackgroundColor(GRAY);
                }

            } else {
                holder.tv_leave_dates2.setText("Invalid Dates");
            }
        } catch (ParseException e) {
            e.printStackTrace();
            holder.tv_leave_dates2.setText("Error in Date Format");
        }
    }

    @Override
    public int getItemCount() {
        return leave_list.size();
    }

    public class ViewHolderLeave extends RecyclerView.ViewHolder {
        TextView tv_leave_dates2, tv_leave_description2, tv_leave_title2, btn_leave_status2,email;

        public ViewHolderLeave(@NonNull View itemView) {
            super(itemView);

            tv_leave_dates2 = itemView.findViewById(R.id.tv_leave_dates2);
            tv_leave_description2 = itemView.findViewById(R.id.tv_leave_description2);
            tv_leave_title2 = itemView.findViewById(R.id.tv_leave_title2);
            btn_leave_status2 = itemView.findViewById(R.id.btn_leave_status2);
            email = itemView.findViewById(R.id.email);
        }
    }
}
