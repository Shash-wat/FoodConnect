package com.app.foodconnect; // Your package name

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import androidx.navigation.Navigation;

public class RecipientDashboardFragment extends Fragment {

    private RecyclerView recyclerView;
    private DonationAdapter adapter;
    private AppDatabase db;

    public RecipientDashboardFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = AppDatabase.getDatabase(requireContext());

        setHasOptionsMenu(true); // Tell the fragment it has a menu
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_recipient_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- Setup RecyclerView ---
        recyclerView = view.findViewById(R.id.recyclerViewAvailableDonations);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new DonationAdapter();
        recyclerView.setAdapter(adapter);

        // --- Handle Item Clicks ---
        adapter.setOnItemClickListener(donation -> {
            // A donation was clicked!
            Bundle bundle = new Bundle();
            bundle.putInt("donationId", donation.id);

            // Navigate to the detail fragment
            Navigation.findNavController(view).navigate(
                    R.id.action_recipientDashboardFragment_to_donationDetailFragment,
                    bundle
            );
        });

        // --- Load Data ---
        loadAvailableDonations();
    }

    private void loadAvailableDonations() {
        // This LiveData query now only shows "Available" items,
        // so "Pending" or "Claimed" items are automatically hidden.
        db.donationDao().getAllAvailableDonations().observe(getViewLifecycleOwner(), donations -> {
            if (donations != null) {
                adapter.setDonations(donations);
            }
        });
    }

    // --- START: UPDATED MENU LOGIC ---
    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        // Use the new recipient-specific menu
        inflater.inflate(R.menu.recipient_dashboard_menu, menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.menu_logout) {
            logoutUser();
            return true;
        } else if (itemId == R.id.menu_profile) {
            if (getView() != null) {
                Navigation.findNavController(getView()).navigate(R.id.action_recipientDashboardFragment_to_profileFragment);
            }
            return true;
        } else if (itemId == R.id.menu_my_requests) {
            // NEW: Navigate to My Requests
            if (getView() != null) {
                Navigation.findNavController(getView()).navigate(R.id.action_recipientDashboardFragment_to_myRequestsFragment);
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void logoutUser() {
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences(
                LoginFragment.SHARED_PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        if (getView() != null) {
            Navigation.findNavController(getView()).navigate(R.id.action_recipientDashboardFragment_to_landingFragment);
        }
    }
    // --- END: UPDATED MENU LOGIC ---
}