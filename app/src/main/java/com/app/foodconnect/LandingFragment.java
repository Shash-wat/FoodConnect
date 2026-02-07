package com.app.foodconnect;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

public class LandingFragment extends Fragment {

    public LandingFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_landing, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Find buttons
        Button buttonDonors = view.findViewById(R.id.buttonDonors);
        Button buttonReceivers = view.findViewById(R.id.buttonReceivers);
        Button buttonAboutUs = view.findViewById(R.id.buttonAboutUs);
        Button buttonContactUs = view.findViewById(R.id.buttonContactUs);

        // --- Set Click Listeners ---

        // Both Donors and Receivers go to the Login screen
        View.OnClickListener goToLogin = v -> {
            Navigation.findNavController(v).navigate(R.id.action_landingFragment_to_loginFragment);
        };
        buttonDonors.setOnClickListener(goToLogin);
        buttonReceivers.setOnClickListener(goToLogin);

        // Go to About Us
        buttonAboutUs.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_landingFragment_to_aboutUsFragment);
        });

        // Go to Contact Us
        buttonContactUs.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_landingFragment_to_contactUsFragment);
        });
    }
}