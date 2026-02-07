package com.app.foodconnect;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class DonationDetailFragment extends Fragment {

    // UI Elements
    private TextView textTitle, textDonorName, textDescription, textQuantity, textLocation;
    private Button buttonRequest;
    private ImageView imageViewDetail;

    // Database and Async
    private AppDatabase db;
    private final Executor executor = Executors.newSingleThreadExecutor(); // Made final
    private SharedPreferences sharedPreferences;

    // Data
    private int donationId = -1;
    private int currentRecipientId = -1;
    private Donation currentDonation;
    private User donor;
    private User currentRecipient;

    public DonationDetailFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // ONLY initialize non-view, non-context-dependent resources here.
        db = AppDatabase.getDatabase(requireContext());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_donation_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- SAFE INITIALIZATION (THE FIX) ---
        // Initialize everything that depends on a Context or a View here.
        // This guarantees the fragment is attached to an activity.
        try {
            sharedPreferences = requireActivity().getSharedPreferences(
                    LoginFragment.SHARED_PREFS_NAME, Context.MODE_PRIVATE);
            currentRecipientId = sharedPreferences.getInt(LoginFragment.KEY_USER_ID, -1);

            if (getArguments() != null) {
                donationId = getArguments().getInt("donationId");
            }
        } catch (IllegalStateException e) {
            // This is a failsafe. If it still fails, show an error and go back.
            showToast("Error initializing session. Please try again.");
            if (getView() != null) {
                Navigation.findNavController(getView()).popBackStack();
            }
            return;
        }

        // --- VIEW BINDING ---
        imageViewDetail = view.findViewById(R.id.imageViewDetail);
        textTitle = view.findViewById(R.id.textViewDetailTitle);
        textDonorName = view.findViewById(R.id.textViewDetailDonorName);
        textDescription = view.findViewById(R.id.textViewDetailDescription);
        textQuantity = view.findViewById(R.id.textViewDetailQuantity);
        textLocation = view.findViewById(R.id.textViewDetailLocation);
        buttonRequest = view.findViewById(R.id.buttonRequest);

        // --- *** RECOMMENDED FIX: START *** ---
        // Disable the button by default to prevent a race condition.
        // It will be enabled in populateUi() *after* data is loaded.
        buttonRequest.setEnabled(false);
        // --- *** RECOMMENDED FIX: END *** ---

        buttonRequest.setOnClickListener(v -> requestDonation());

        // --- DATA LOADING ---
        loadDonationDetails();
    }

    private void loadDonationDetails() {
        if (donationId == -1 || currentRecipientId == -1) {
            showToast("Error: Could not load donation details.");
            if (getView() != null) {
                Navigation.findNavController(getView()).popBackStack();
            }
            return;
        }

        executor.execute(() -> {
            final Donation loadedDonation = db.donationDao().getDonationById(donationId);
            final User loadedDonor = (loadedDonation != null) ? db.userDao().getUserById(loadedDonation.donorId) : null;
            currentRecipient = db.userDao().getUserById(currentRecipientId);

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (loadedDonation != null) {
                        currentDonation = loadedDonation;
                        donor = loadedDonor;
                        populateUi();
                    } else {
                        showToast("Donation not found.");
                        if (getView() != null) {
                            Navigation.findNavController(getView()).popBackStack();
                        }
                    }
                });
            }
        });
    }

    private void populateUi() {
        textTitle.setText(currentDonation.title);
        textDescription.setText(currentDonation.description);
        textQuantity.setText(currentDonation.quantity);
        textLocation.setText(currentDonation.pickupLocation);

        if (currentDonation.imagePath != null && !currentDonation.imagePath.isEmpty()) {
            Glide.with(this)
                    .load(Uri.parse(currentDonation.imagePath))
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(imageViewDetail);
        }

        if (donor != null) {
            textDonorName.setText("Posted by: " + donor.fullName);
        } else {
            textDonorName.setText("Posted by: Unknown");
        }

        // This logic now correctly enables or disables the button
        // *after* currentDonation is guaranteed to be non-null.
        if ("Pending".equals(currentDonation.status)) {
            buttonRequest.setText("Request Pending");
            buttonRequest.setEnabled(false);
        } else if ("Claimed".equals(currentDonation.status)) {
            buttonRequest.setText("Food Claimed");
            buttonRequest.setEnabled(false);
        } else {
            // This is the "Available" state
            buttonRequest.setText(R.string.button_request_food);
            buttonRequest.setEnabled(true);
        }
    }

    private void requestDonation() {
        // This check now protects against the race condition
        if (currentRecipient == null || currentDonation == null) {
            showToast("Error: Missing user or donation data.");
            return;
        }

        buttonRequest.setEnabled(false);
        buttonRequest.setText("Sending Request...");

        executor.execute(() -> {
            Request existingRequest = db.requestDao().getRequestByDonationAndRecipient(
                    currentDonation.id, currentRecipientId);

            if (existingRequest != null) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        showToast(getString(R.string.request_already_made));
                        // Re-enable the button if the request failed
                        buttonRequest.setEnabled(true);
                        buttonRequest.setText(R.string.button_request_food);
                    });
                }
                return;
            }

            // This line is now safe, as currentRecipient is guaranteed non-null
            Request newRequest = new Request();
            newRequest.donationId = currentDonation.id;
            newRequest.donorId = currentDonation.donorId;
            newRequest.recipientId = currentRecipientId;
            newRequest.status = "Pending";
            newRequest.timestamp = System.currentTimeMillis();
            newRequest.donationTitle = currentDonation.title;
            newRequest.recipientName = currentRecipient.fullName;

            db.requestDao().insert(newRequest);
            db.donationDao().updateDonationStatus(currentDonation.id, "Pending");

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    showToast(getString(R.string.request_success));
                    if (getView() != null) {
                        Navigation.findNavController(getView()).popBackStack();
                    }
                });
            }
        });
    }

    private void showToast(String message) {
        if (getContext() == null || getActivity() == null) {
            return;
        }
        getActivity().runOnUiThread(() -> {
            if (getContext() != null) {
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}