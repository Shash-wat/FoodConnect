package com.app.foodconnect;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.RequestViewHolder> {

    private List<Request> requests = new ArrayList<>();

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request, parent, false);
        return new RequestViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        Request currentRequest = requests.get(position);
        holder.title.setText(currentRequest.donationTitle);

        String statusText = "Status: " + currentRequest.status;
        holder.status.setText(statusText);

        // Set color based on status
        int colorRes;
        if ("Approved".equals(currentRequest.status)) {
            colorRes = android.R.color.holo_green_dark;
        } else if ("Rejected".equals(currentRequest.status)) {
            colorRes = android.R.color.holo_red_dark;
        } else {
            colorRes = android.R.color.darker_gray;
        }
        holder.status.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), colorRes));
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    public void setRequests(List<Request> requests) {
        this.requests = requests;
        notifyDataSetChanged();
    }

    class RequestViewHolder extends RecyclerView.ViewHolder {
        private final TextView title;
        private final TextView status;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textViewRequestTitle);
            status = itemView.findViewById(R.id.textViewRequestStatus);
        }
    }
}