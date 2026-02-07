package com.app.foodconnect; // Your package name

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ProfileFragment extends Fragment {

    // UI Elements
    private TextInputEditText editTextName;
    private TextInputEditText editTextEmail;
    private Button buttonEdit, buttonSave;

    // DB and Session
    private AppDatabase db;
    private SharedPreferences sharedPreferences;
    private Executor executor = Executors.newSingleThreadExecutor();
    private int currentUserId = -1;
    private User currentUser;

    public ProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = AppDatabase.getDatabase(requireContext());
        sharedPreferences = requireActivity().getSharedPreferences(
                LoginFragment.SHARED_PREFS_NAME, Context.MODE_PRIVATE);

        currentUserId = sharedPreferences.getInt(LoginFragment.KEY_USER_ID, -1);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Find UI elements
        editTextName = view.findViewById(R.id.editTextProfileName);
        editTextEmail = view.findViewById(R.id.editTextProfileEmail);
        buttonEdit = view.findViewById(R.id.buttonEditProfile);
        buttonSave = view.findViewById(R.id.buttonSaveProfile);

        // Set click listeners
        buttonEdit.setOnClickListener(v -> enableEditing());
        buttonSave.setOnClickListener(v -> saveChanges());

        // Load the user's data
        loadUserData();
    }

    private void loadUserData() {
        if (currentUserId == -1) return;

        executor.execute(() -> {
            currentUser = db.userDao().getUserById(currentUserId);

            if (currentUser != null && getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    editTextName.setText(currentUser.fullName);
                    editTextEmail.setText(currentUser.email);
                });
            }
        });
    }

    private void enableEditing() {
        // Enable text fields
        editTextName.setEnabled(true);
        editTextEmail.setEnabled(true);

        // Swap button visibility
        buttonEdit.setVisibility(View.GONE);
        buttonSave.setVisibility(View.VISIBLE);
    }

    private void saveChanges() {
        // Get new values
        String newName = editTextName.getText().toString().trim();
        String newEmail = editTextEmail.getText().toString().trim();

        if (newName.isEmpty() || newEmail.isEmpty()) {
            showToast("Fields cannot be empty.");
            return;
        }

        // Update the currentUser object
        currentUser.fullName = newName;
        currentUser.email = newEmail;

        // Run update on background thread
        executor.execute(() -> {
            db.userDao().updateUser(currentUser);

            // Show result on UI thread
            getActivity().runOnUiThread(() -> {
                showToast(getString(R.string.profile_update_success));

                // Disable text fields
                editTextName.setEnabled(false);
                editTextEmail.setEnabled(false);

                // Swap buttons back
                buttonSave.setVisibility(View.GONE);
                buttonEdit.setVisibility(View.VISIBLE);
            });
        });
    }

    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }
}