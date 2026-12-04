package com.example.coloroslauncher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HiddenAppAdapter extends RecyclerView.Adapter<HiddenAppAdapter.Holder> {

    public interface OnAppClick {
        void onClick(HiddenApp app);
    }

    private final List<HiddenApp> apps;
    private final OnAppClick listener;

    public HiddenAppAdapter(List<HiddenApp> apps, OnAppClick listener) {
        this.apps = apps;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_settings, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        HiddenApp app = apps.get(position);
        holder.title.setText(app.label);
        holder.desc.setText(app.packageName);
        holder.itemView.setOnClickListener(v -> listener.onClick(app));
    }

    @Override
    public int getItemCount() {
        return apps.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView desc;

        Holder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            desc = itemView.findViewById(R.id.desc);
        }
    }
}
