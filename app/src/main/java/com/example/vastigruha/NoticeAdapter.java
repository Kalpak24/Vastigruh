package com.example.vastigruha;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.ViewHolderNotice> {

    private ArrayList<NoticeModel> notice_list;
    private Context notice_context;

    public NoticeAdapter(ArrayList<NoticeModel> notice_list, Context notice_context) {
        this.notice_list = notice_list;
        this.notice_context = notice_context;
    }

    @NonNull
    @Override
    public ViewHolderNotice onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(notice_context).inflate(R.layout.notice_look, parent, false);
        return new ViewHolderNotice(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderNotice holder, int position) {
        NoticeModel model = notice_list.get(position);
        holder.notice.setText(model.getNotice());
    }

    @Override
    public int getItemCount() {
        return notice_list.size();
    }

    public class ViewHolderNotice extends RecyclerView.ViewHolder {
        TextView notice;
        public ViewHolderNotice(@NonNull View itemView) {
            super(itemView);

            notice = itemView.findViewById(R.id.notice);
        }
    }
}
