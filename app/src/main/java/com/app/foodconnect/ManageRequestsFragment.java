package com.app.foodconnect; // Your package name

import android.net.Uri;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

// Implement the adapter's click listener interface
public class ManageRequestsFragment extends Fragment implements ManageRequestAdapter.OnButtonClickListener {

    // UI
    private ImageView imageViewDonation;
    private TextView textViewDonationTitle;
    private TextView textViewDonationStatus;
    private RecyclerView recyclerViewRequests;
    private TextView textViewNoRequests;
    private ManageRequestAdapter adapter;

    // DB & Data
    private AppDatabase db;
    private Executor executor = Executors.newSingleThreadExecutor();
    private int donationId = -1;
    private Donation currentDonation;

    public ManageRequestsFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = AppDatabase.getDatabase(requireContext());

        // Get the passed-in donationId
        if (getArguments() != null) {
            donationId = getArguments().getInt("donationId");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_manage_requests, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Find UI elements
        imageViewDonation = view.findViewById(R.id.imageViewDonation);
        textViewDonationTitle = view.findViewById(R.id.textViewDonationTitle);
        textViewDonationStatus = view.findViewById(R.id.textViewDonationStatus);
        recyclerViewRequests = view.findViewById(R.id.recyclerViewRequests);
        textViewNoRequests = view.findViewById(R.id.textViewNoRequests);

        // Setup Adapter and RecyclerView
        adapter = new ManageRequestAdapter(this); // 'this' is the listener
        recyclerViewRequests.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewRequests.setAdapter(adapter);

        // Load all data
        if (donationId != -1) {
            loadDonationDetails();
            loadPendingRequests();
        }
    }

    private void loadDonationDetails() {
        executor.execute(() -> {
            // Get donation from DB
            currentDonation = db.donationDao().getDonationById(donationId);

            // Update UI on main thread
            if (getActivity() != null) {
                getActivity().runOnUiThread(this::populateDonationUI);
            }
        });
    }

    private void populateDonationUI() {
        if (currentDonation == null) return;

        textViewDonationTitle.setText(currentDonation.title);

        // Format status text "Status: [Pending]"
        String statusText = getString(R.string.donation_status, currentDonation.status);
        textViewDonationStatus.setText(statusText);

        // Load image
        if (currentDonation.imagePath != null && !currentDonation.imagePath.isEmpty()) {
            Glide.with(this)
                    .load(Uri.parse(currentDonation.imagePath))
                    .into(imageViewDonation);
        }
    }

    private void loadPendingRequests() {
        // Use LiveData to get all "Pending" requests for this donation
        db.requestDao().getPendingRequestsForDonation(donationId).observe(getViewLifecycleOwner(), requests -> {
            if (requests == null || requests.isEmpty()) {
                // Show "No requests" message
                textViewNoRequests.setVisibility(View.VISIBLE);
                recyclerViewRequests.setVisibility(View.GONE);
            } else {
                // Show the list
                textViewNoRequests.setVisibility(View.GONE);
                recyclerViewRequests.setVisibility(View.VISIBLE);
                adapter.setRequests(requests);
            }

            // If donation is "Claimed", also hide the list
            if (currentDonation != null && currentDonation.status.equals("Claimed")) {
                textViewNoRequests.setText(R.string.donation_now_claimed);
                textViewNoRequests.setVisibility(View.VISIBLE);
                recyclerViewRequests.setVisibility(View.GONE);
            }
        });
    }

    // --- Handle Adapter Clicks ---

    @Override
    public void onApproveClick(Request request) {
        executor.execute(() -> {
            // 1. Update Request status to "Approved"
            db.requestDao().updateRequestStatus(request.id, "Approved");

            // 2. Update Donation status to "Claimed"
            db.donationDao().updateDonationStatus(request.donationId, "Claimed");

            // 3. Reject all other pending requests for this donation
            db.requestDao().rejectOtherPendingRequests(request.donationId, request.id);

            // 4. Show success on main thread and refresh
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    showToast(getString(R.string.approve_success));
                    loadDonationDetails(); // Refresh UI to show "Claimed"
                });
            }
        });
    }

    @Override
    public void onRejectClick(Request request) {
        executor.execute(() -> {
            // 1. Update Request status to "Rejected"
            db.requestDao().updateRequestStatus(request.id, "Rejected");

            // 2. Show success on main thread
            // The LiveData will automatically remove this item from the list
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    showToast(getString(R.string.reject_success));
                });
            }
        });
    }

    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }
}