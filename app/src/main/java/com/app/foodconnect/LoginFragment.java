package com.app.foodconnect; // Your package name

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class LoginFragment extends Fragment {

    // Database and background thread
    private AppDatabase db;
    private Executor executor = Executors.newSingleThreadExecutor();

    // UI Elements
    private EditText editTextEmail;
    private EditText editTextPassword;
    private Button buttonLogin;
    private TextView registerLink;

    // SharedPreferences for session
    public static final String SHARED_PREFS_NAME = "FoodConnectPrefs";
    public static final String KEY_USER_ID = "loggedInUserId";
    public static final String KEY_USER_TYPE = "loggedInUserType";
    private SharedPreferences sharedPreferences;

    public LoginFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = AppDatabase.getDatabase(requireContext());
        sharedPreferences = requireActivity().getSharedPreferences(SHARED_PREFS_NAME, Context.MODE_PRIVATE);

        // --- SESSION CHECK ---
        // Check if user is already logged in
        if (sharedPreferences.contains(KEY_USER_ID)) {
            System.out.println("User is already logged in.");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Find UI elements
        editTextEmail = view.findViewById(R.id.editTextEmail);
        editTextPassword = view.findViewById(R.id.editTextPassword);
        buttonLogin = view.findViewById(R.id.buttonLogin);
        registerLink = view.findViewById(R.id.textViewRegisterLink);

        // --- Set Click Listeners ---

        // Register Link Click
        registerLink.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_loginFragment_to_registerFragment);
        });

        // Login Button Click
        buttonLogin.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {
        // Get data from fields
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        // --- Input Validation ---
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            showToast("Email and Password are required.");
            return;
        }

        // --- Database Operation on Background Thread ---
        executor.execute(() -> {
            // 1. Try to log in
            User user = db.userDao().login(email, password);

            // 2. Check result on main thread
            getActivity().runOnUiThread(() -> {
                if (user != null) {
                    // --- LOGIN SUCCESS ---
                    showToast("Login Successful!");

                    // 3. Save user session (CO: 4-1)
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putInt(KEY_USER_ID, user.id);
                    editor.putString(KEY_USER_TYPE, user.userType);
                    editor.apply();

                    // 4. Navigate to correct dashboard
                    NavController navController = Navigation.findNavController(getView());
                    if (user.userType.equals("Donor")) {
                        navController.navigate(R.id.action_loginFragment_to_donorDashboardFragment);
                    } else {
                        navController.navigate(R.id.action_loginFragment_to_recipientDashboardFragment);
                    }

                } else {
                    // --- LOGIN FAILED ---
                    showToast("Invalid Email or Password.");
                }
            });
        });
    }

    // Helper method to show Toast messages
    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }
}