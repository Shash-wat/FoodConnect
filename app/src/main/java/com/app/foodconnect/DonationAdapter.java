package com.app.foodconnect; // Make sure this is your package name

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class DonationAdapter extends RecyclerView.Adapter<DonationAdapter.DonationViewHolder> {

    private List<Donation> donations = new ArrayList<>();

    // --- START: CLICK LISTENER ---
    private OnItemClickListener listener;

    // Interface for the click listener
    public interface OnItemClickListener {
        void onItemClick(Donation donation);
    }

    // Method for the fragment to set the listener
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public DonationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_donation, parent, false);
        return new DonationViewHolder(itemView);
    }

    // This is where you bind the data (a Donation object) to the row's view
    @Override
    public void onBindViewHolder(@NonNull DonationViewHolder holder, int position) {
        Donation currentDonation = donations.get(position);
        holder.title.setText(currentDonation.title);
        holder.quantity.setText("Quantity: " + currentDonation.quantity);
        holder.status.setText(currentDonation.status);

        // --- Load image with Glide ---
        if (currentDonation.imagePath != null && !currentDonation.imagePath.isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(Uri.parse(currentDonation.imagePath))
                    .placeholder(android.R.drawable.ic_menu_gallery) // A default placeholder
                    .error(android.R.drawable.ic_menu_close_clear_cancel) // An error placeholder
                    .into(holder.imageView);
        } else {
            // Set a default placeholder if no image
            holder.imageView.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        // --- END: Load image ---
    }

    // Returns the total number of items in the list
    @Override
    public int getItemCount() {
        return donations.size();
    }

    // This method is how we update the list in the adapter
    public void setDonations(List<Donation> donations) {
        this.donations = donations;
        notifyDataSetChanged(); // Tells the RecyclerView to refresh
    }

    // This class holds the views for a single row
    class DonationViewHolder extends RecyclerView.ViewHolder {
        private final TextView title;
        private final TextView quantity;
        private final TextView status;
        private final ImageView imageView; // The thumbnail

        public DonationViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textViewDonationTitle);
            quantity = itemView.findViewById(R.id.textViewDonationQuantity);
            status = itemView.findViewById(R.id.textViewDonationStatus);
            imageView = itemView.findViewById(R.id.imageViewDonationItem); // Find the thumbnail

            // --- SET ONCLICK LISTENER FOR THE ROW ---
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(donations.get(position));
                }
            });
            // --- END ONCLICK LISTENER ---
        }
    }
}