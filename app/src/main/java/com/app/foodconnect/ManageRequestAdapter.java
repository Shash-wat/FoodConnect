package com.app.foodconnect; // Your package name

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class ManageRequestAdapter extends RecyclerView.Adapter<ManageRequestAdapter.RequestViewHolder> {

    private List<Request> requests = new ArrayList<>();
    private OnButtonClickListener listener;

    // Interface for button clicks
    public interface OnButtonClickListener {
        void onApproveClick(Request request);
        void onRejectClick(Request request);
    }

    public ManageRequestAdapter(OnButtonClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_manage_request, parent, false);
        return new RequestViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        Request currentRequest = requests.get(position);

        // Format the text "Request from: [Name]"
        String requestText = holder.itemView.getContext().getString(
                R.string.request_from, currentRequest.recipientName);
        holder.recipientName.setText(requestText);

        // Set click listeners
        holder.approveButton.setOnClickListener(v -> listener.onApproveClick(currentRequest));
        holder.rejectButton.setOnClickListener(v -> listener.onRejectClick(currentRequest));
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
        private final TextView recipientName;
        private final Button approveButton;
        private final Button rejectButton;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            recipientName = itemView.findViewById(R.id.textViewRecipientName);
            approveButton = itemView.findViewById(R.id.buttonApprove);
            rejectButton = itemView.findViewById(R.id.buttonReject);
        }
    }
}