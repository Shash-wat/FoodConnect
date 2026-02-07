package com.app.foodconnect; // Your package name

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class RegisterFragment extends Fragment {

    // Database and background thread
    private AppDatabase db;
    private Executor executor = Executors.newSingleThreadExecutor();

    // UI Elements
    private EditText editTextName;
    private EditText editTextEmail;
    private EditText editTextPassword;
    private RadioGroup radioGroupUserType;
    private Button buttonRegister;
    private TextView loginLink;

    public RegisterFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Get the database instance
        db = AppDatabase.getDatabase(requireContext());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_register, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Find all UI elements
        editTextName = view.findViewById(R.id.editTextName);
        editTextEmail = view.findViewById(R.id.editTextEmailRegister);
        editTextPassword = view.findViewById(R.id.editTextPasswordRegister);
        radioGroupUserType = view.findViewById(R.id.radioGroupUserType);
        buttonRegister = view.findViewById(R.id.buttonRegister);
        loginLink = view.findViewById(R.id.textViewLoginLink);

        // --- Set Click Listeners ---

        // Register Button Click
        buttonRegister.setOnClickListener(v -> registerUser());

        // Login Link Click
        loginLink.setOnClickListener(v -> {
            // Navigate back to LoginFragment
            Navigation.findNavController(v).navigate(R.id.action_registerFragment_to_loginFragment);
        });
    }

    private void registerUser() {
        // Get data from fields
        String name = editTextName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        // Get selected user type from RadioGroup
        int selectedRadioId = radioGroupUserType.getCheckedRadioButtonId();

        // --- Input Validation ---
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            showToast("All fields are required.");
            return;
        }

        if (selectedRadioId == -1) {
            showToast("Please select a user type (Donor or Recipient).");
            return;
        }

        // Get the text from the selected radio button
        RadioButton selectedRadioButton = getView().findViewById(selectedRadioId);
        String userType = selectedRadioButton.getText().toString();

        // Fix: Use the full string from strings.xml to check
        if (userType.equals(getString(R.string.user_type_donor))) {
            userType = "Donor";
        } else {
            userType = "Recipient";
        }

        // --- Database Operation on Background Thread ---
        String finalUserType = userType;
        executor.execute(() -> {
            // 1. Check if user already exists
            User existingUser = db.userDao().getUserByEmail(email);

            if (existingUser != null) {
                // User exists, show error on main thread
                showToast("Email already registered. Please login.");
            } else {
                // 2. User does not exist, create new user
                User newUser = new User(name, email, password, finalUserType);
                db.userDao().insert(newUser);

                // 3. Show success message and navigate to login
                showToast("Registration successful! Please login.");
                // Navigate back to login
                getActivity().runOnUiThread(() -> {
                    Navigation.findNavController(getView()).navigate(R.id.action_registerFragment_to_loginFragment);
                });
            }
        });
    }

    // Helper method to show Toast messages from any thread
    private void showToast(String message) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
            });
        }
    }
}