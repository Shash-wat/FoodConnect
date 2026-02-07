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
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

public class MyRequestsFragment extends Fragment {

    private RecyclerView recyclerView;
    private RequestAdapter adapter;
    private TextView textViewNoRequests;
    private AppDatabase db;
    private SharedPreferences sharedPreferences;
    private int currentRecipientId = -1;

    public MyRequestsFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = AppDatabase.getDatabase(requireContext());
        sharedPreferences = requireActivity().getSharedPreferences(
                LoginFragment.SHARED_PREFS_NAME, Context.MODE_PRIVATE);

        currentRecipientId = sharedPreferences.getInt(LoginFragment.KEY_USER_ID, -1);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_my_requests, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Find UI elements
        recyclerView = view.findViewById(R.id.recyclerViewMyRequests);
        textViewNoRequests = view.findViewById(R.id.textViewNoRequests);

        // Setup RecyclerView
        adapter = new RequestAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        // Load data
        loadMyRequests();
    }

    private void loadMyRequests() {
        if (currentRecipientId == -1) {
            textViewNoRequests.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            return;
        }

        // Observe LiveData for requests
        db.requestDao().getRequestsByRecipient(currentRecipientId).observe(getViewLifecycleOwner(), requests -> {
            if (requests == null || requests.isEmpty()) {
                textViewNoRequests.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                textViewNoRequests.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
                adapter.setRequests(requests);
            }
        });
    }
}