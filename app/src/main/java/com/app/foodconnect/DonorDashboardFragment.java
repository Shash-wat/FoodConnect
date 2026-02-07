package com.app.foodconnect; // Your package name

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class DonorDashboardFragment extends Fragment {

    private RecyclerView recyclerView;
    private DonationAdapter adapter;
    private AppDatabase db;
    private SharedPreferences sharedPreferences;
    private int currentDonorId = -1;

    public DonorDashboardFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = AppDatabase.getDatabase(requireContext());
        sharedPreferences = requireActivity().getSharedPreferences(
                LoginFragment.SHARED_PREFS_NAME, Context.MODE_PRIVATE);

        currentDonorId = sharedPreferences.getInt(LoginFragment.KEY_USER_ID, -1);

        setHasOptionsMenu(true); // Tell the fragment it has a menu
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_donor_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- Setup RecyclerView ---
        recyclerView = view.findViewById(R.id.recyclerViewDonations);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new DonationAdapter();
        recyclerView.setAdapter(adapter);

        // --- *** UPDATED: Click Listener *** ---
        // When a Donor clicks their donation, they go to the Manage screen
        adapter.setOnItemClickListener(donation -> {
            Bundle bundle = new Bundle();
            bundle.putInt("donationId", donation.id);
            Navigation.findNavController(view).navigate(
                    R.id.action_donorDashboardFragment_to_manageRequestsFragment,
                    bundle
            );
        });
        // --- *** END: UPDATE *** ---

        // --- Setup FAB Click ---
        FloatingActionButton fab = view.findViewById(R.id.fabAddDonation);
        fab.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_donorDashboardFragment_to_addDonationFragment);
        });

        // --- Load Data ---
        if (currentDonorId != -1) {
            loadDonations();
        }

        loadDonorName();
    }

    private void loadDonations() {
        db.donationDao().getDonationsByDonor(currentDonorId).observe(getViewLifecycleOwner(), donations -> {
            if (donations != null) {
                adapter.setDonations(donations);
            }
        });
    }

    private void loadDonorName() {
        TextView textViewWelcome = getView().findViewById(R.id.textViewDonorWelcome);
        if (currentDonorId == -1) {
            textViewWelcome.setText("Welcome!");
            return;
        }

        Executor executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            User user = db.userDao().getUserById(currentDonorId);
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (user != null) {
                        textViewWelcome.setText("Welcome, " + user.fullName + "!");
                    } else {
                        textViewWelcome.setText("Welcome!");
                    }
                });
            }
        });
    }

    // --- Menu Logic (Unchanged) ---
    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.dashboard_menu, menu); // Use the original donor menu
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.menu_logout) {
            logoutUser();
            return true;
        } else if (itemId == R.id.menu_profile) {
            if (getView() != null) {
                Navigation.findNavController(getView()).navigate(R.id.action_donorDashboardFragment_to_profileFragment);
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void logoutUser() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        if (getView() != null) {
            Navigation.findNavController(getView()).navigate(R.id.action_donorDashboardFragment_to_landingFragment);
        }
    }
}