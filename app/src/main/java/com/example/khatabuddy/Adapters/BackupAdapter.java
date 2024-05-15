package com.example.khatabuddy.Adapters;

import android.app.Activity;
//import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.demo_company.R;
import com.example.khatabuddy.BackUp_Activity;
import com.google.api.services.drive.model.File;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BackupAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public Activity context;
    public OnItemClickListener listener;
    public List<File> files;
    public String type;
    DateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy, HH:mm a", Locale.US);
    DateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);


    public BackupAdapter(Activity context, List<File> files, OnItemClickListener listener) {
        this.context = context;
        this.files = files;
        this.listener = listener;

    }

//    public BackupAdapter(BackUp_Activity context, List<File> backupRecycler, OnItemClickListener onItemClickListener2) {
//        this.context = context;
//        this.backupRecycler = backupRecycler;
//        this.listener = onItemClickListener2;
//    }


    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewtype) {

        RecyclerView.ViewHolder viewHolder = null;
        LayoutInflater inflater = LayoutInflater.from(viewGroup.getContext());

        View v1 = inflater.inflate(R.layout.backup_files, null);
        viewHolder = new CustomViewHolder(v1);

        return viewHolder;

    }



    @Override
    public int getItemCount() {
        return files.size();
    }

    @Override
    public void onBindViewHolder(final RecyclerView.ViewHolder holder, final int i) {
        final File item = files.get(i);

        CustomViewHolder customholder = (CustomViewHolder) holder;


        String inputText = item.getCreatedTime().toString();
        String outputText = "";
        Date date = null;
        try {
            date = inputFormat.parse(inputText);
            outputText = outputFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        customholder.file_name.setText("Backup " + outputText);
        customholder.bind(i, item, listener);


    }

    public interface OnItemClickListener {
        void onItemClick(int positon, File item, View view);
    }

    public static class CustomViewHolder extends RecyclerView.ViewHolder {

        TextView file_name;
        ImageView restore, delete;

        public CustomViewHolder(View view) {
            super(view);
            file_name = view.findViewById(R.id.file_name);
            restore = view.findViewById(R.id.restore);
            delete = view.findViewById(R.id.delete);

        }

        public void bind(final int postion, final File item, final OnItemClickListener listener) {
            restore.setOnClickListener(v -> listener.onItemClick(postion, item, v));
            delete.setOnClickListener(v -> listener.onItemClick(postion, item, v));
        }

    }

}