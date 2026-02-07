package com.app.foodconnect;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.Task;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MapPickerFragment extends Fragment implements OnMapReadyCallback {

    private GoogleMap gMap;
    private FusedLocationProviderClient fusedLocationClient;
    private LatLng lastKnownLocation;

    // Launcher for location permission
    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                if (Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION))) {
                    // Permission granted
                    getCurrentLocation();
                } else {
                    // Permission denied
                    showToast("Location permission is required to use the map");
                    // Default to a generic location (e.g., Vellore)
                    lastKnownLocation = new LatLng(12.9165, 79.1325);
                    if (gMap != null) {
                        gMap.moveCamera(CameraUpdateFactory.newLatLngZoom(lastKnownLocation, 15f));
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_map_picker, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.mapPickerFragmentContainer);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        Button selectLocationButton = view.findViewById(R.id.buttonSelectThisLocation);
        selectLocationButton.setOnClickListener(v -> selectLocation());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        gMap = googleMap;
        checkLocationPermission();
    }

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void getCurrentLocation() {
        try {
            gMap.setMyLocationEnabled(true);
            Task<Location> locationTask = fusedLocationClient.getLastLocation();
            locationTask.addOnSuccessListener(requireActivity(), location -> {
                if (location != null) {
                    lastKnownLocation = new LatLng(location.getLatitude(), location.getLongitude());
                    gMap.moveCamera(CameraUpdateFactory.newLatLngZoom(lastKnownLocation, 15f));
                } else {
                    // Fallback if last location is null
                    lastKnownLocation = new LatLng(12.9165, 79.1325); // Vellore
                    gMap.moveCamera(CameraUpdateFactory.newLatLngZoom(lastKnownLocation, 15f));
                }
            });
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    private void selectLocation() {
        if (gMap == null) return;

        // Get the center of the map (where the pin is)
        LatLng selectedLatLng = gMap.getCameraPosition().target;

        // Use Geocoder to get the address
        Geocoder geocoder = new Geocoder(requireContext(), Locale.getDefault());
        String addressString = "Selected Location";
        try {
            List<android.location.Address> addresses = geocoder.getFromLocation(
                    selectedLatLng.latitude, selectedLatLng.longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                addressString = addresses.get(0).getAddressLine(0);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Send the result back to AddDonationFragment
        Bundle result = new Bundle();
        result.putDouble("latitude", selectedLatLng.latitude);
        result.putDouble("longitude", selectedLatLng.longitude);
        result.putString("address", addressString);
        getParentFragmentManager().setFragmentResult("location_request", result);

        // Go back
        Navigation.findNavController(getView()).popBackStack();
    }

    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }
}