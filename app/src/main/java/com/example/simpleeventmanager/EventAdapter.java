package com.example.simpleeventmanager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    public interface OnEventActionListener {
        void onEditClick(Event event);
        void onDeleteClick(Event event);
    }

    private final List<Event> eventList;
    private final OnEventActionListener listener;

    public EventAdapter(List<Event> eventList, OnEventActionListener listener) {
        this.eventList = eventList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = eventList.get(position);
        holder.tvName.setText(event.getName());
        holder.tvType.setText(event.getType());
        holder.tvStatus.setText(event.getStatus());
        holder.tvDate.setText("Date: " + event.getDate());
        holder.tvLocation.setText("Location: " + event.getLocation());
        holder.tvOrganiser.setText("Organiser: " + event.getOrganiser());

        // Đổi màu badge theo Status
        int statusColorRes;
        switch (event.getStatus()) {
            case "Completed":
                statusColorRes = R.color.status_completed;
                break;
            case "Cancelled":
                statusColorRes = R.color.status_cancelled;
                break;
            default:
                statusColorRes = R.color.status_upcoming;
                break;
        }
        holder.tvStatus.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), statusColorRes));

        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(event));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(event));
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvType, tvStatus, tvDate, tvLocation, tvOrganiser;
        Button btnEdit, btnDelete;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvType = itemView.findViewById(R.id.tvItemType);
            tvStatus = itemView.findViewById(R.id.tvItemStatus);
            tvDate = itemView.findViewById(R.id.tvItemDate);
            tvLocation = itemView.findViewById(R.id.tvItemLocation);
            tvOrganiser = itemView.findViewById(R.id.tvItemOrganiser);
            btnEdit = itemView.findViewById(R.id.btnItemEdit);
            btnDelete = itemView.findViewById(R.id.btnItemDelete);
        }
    }
}