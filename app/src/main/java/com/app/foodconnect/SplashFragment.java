package com.app.foodconnect;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

public class SplashFragment extends Fragment {

    private SharedPreferences sharedPreferences;

    public SplashFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_splash, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sharedPreferences = requireActivity().getSharedPreferences(
                LoginFragment.SHARED_PREFS_NAME, Context.MODE_PRIVATE);

        // We use a Handler to add a small delay (e.g., 1 second)
        // so the "splash" is visible for a moment.
        new Handler().postDelayed(this::checkUserSession, 1000);
    }

    private void checkUserSession() {
        // Ensure the fragment is still attached to an activity
        if (getActivity() == null || getView() == null) {
            return;
        }

        NavController navController = Navigation.findNavController(getView());

        // Check if a user is logged in
        if (sharedPreferences.contains(LoginFragment.KEY_USER_ID)) {
            String userType = sharedPreferences.getString(LoginFragment.KEY_USER_TYPE, null);

            if (userType == null) {
                // Data is corrupted, go to login
                navController.navigate(R.id.action_splashFragment_to_landingFragment);
                return;
            }

            // User is logged in, navigate to the correct dashboard
            if (userType.equals("Donor")) {
                navController.navigate(R.id.action_splashFragment_to_donorDashboardFragment);
            } else {
                navController.navigate(R.id.action_splashFragment_to_recipientDashboardFragment);
            }
        } else {
            // No user is logged in, go to login screen
            navController.navigate(R.id.action_splashFragment_to_landingFragment);
        }
    }
}