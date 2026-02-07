package com.app.foodconnect;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class AddDonationFragment extends Fragment {

    // UI Elements
    private EditText editTextFoodTitle;
    private EditText editTextDescription;
    private EditText editTextQuantity;
    private EditText editTextLocation;
    private Button buttonSaveDonation;
    private Button buttonSelectPhoto;
    private ImageView imageViewPreview;
    private EditText editTextExpires; // NEW

    // Database and Async
    private AppDatabase db;
    private Executor executor = Executors.newSingleThreadExecutor();

    // Session
    private SharedPreferences sharedPreferences;
    private int currentDonorId = -1;

    // Image Selection
    private ActivityResultLauncher<Intent> galleryLauncher;
    private Uri selectedImageUri = null;

    // --- NEW: Location Data ---
    private double selectedLatitude = 0.0;
    private double selectedLongitude = 0.0;
    // --- END: NEW ---

    // --- Date/Time Picker ---
    private Calendar selectedDateTime = Calendar.getInstance();
    private String formattedDateTimeString = "";
    // --- END: Date/Time ---


    public AddDonationFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = AppDatabase.getDatabase(requireContext());
        sharedPreferences = requireActivity().getSharedPreferences(
                LoginFragment.SHARED_PREFS_NAME, Context.MODE_PRIVATE);
        currentDonorId = sharedPreferences.getInt(LoginFragment.KEY_USER_ID, -1);

        // --- Register the ActivityResultLauncher for Gallery ---
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();

                        try {
                            requireActivity().getContentResolver().takePersistableUriPermission(
                                    selectedImageUri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        Glide.with(this)
                                .load(selectedImageUri)
                                .into(imageViewPreview);
                    }
                }
        );

        // --- NEW: Listen for result from MapPickerFragment ---
        getParentFragmentManager().setFragmentResultListener("location_request", this, (requestKey, bundle) -> {
            selectedLatitude = bundle.getDouble("latitude");
            selectedLongitude = bundle.getDouble("longitude");
            String address = bundle.getString("address");
            editTextLocation.setText(address);
        });
        // --- END: NEW ---
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_donation, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Find all UI elements
        editTextFoodTitle = view.findViewById(R.id.editTextFoodTitle);
        editTextDescription = view.findViewById(R.id.editTextDescription);
        editTextQuantity = view.findViewById(R.id.editTextQuantity);
        editTextLocation = view.findViewById(R.id.editTextLocation);
        buttonSaveDonation = view.findViewById(R.id.buttonSaveDonation);
        buttonSelectPhoto = view.findViewById(R.id.buttonSelectPhoto);
        imageViewPreview = view.findViewById(R.id.imageViewDonationPreview);
        editTextExpires = view.findViewById(R.id.editTextExpires);

        // Set click listeners
        buttonSaveDonation.setOnClickListener(v -> saveDonation());
        buttonSelectPhoto.setOnClickListener(v -> openGallery());
        editTextExpires.setOnClickListener(v -> showDatePicker());

        // --- NEW: Click listener for Location picker ---
        editTextLocation.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_addDonationFragment_to_mapPickerFragment);
        });
        // --- END: NEW ---
    }

    // --- Date Picker Method ---
    private void showDatePicker() {
        // Create the Material Date Picker
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Expiration Date")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build();

        // Add listener for when a date is selected
        datePicker.addOnPositiveButtonClickListener(selection -> {
            // 'selection' is the UTC milliseconds for the selected date at midnight.
            // We need to store this in our Calendar object.
            // We also need to adjust for the local time zone.
            TimeZone timeZone = TimeZone.getDefault();
            long offset = timeZone.getOffset(selection);
            selectedDateTime.setTimeInMillis(selection + offset); // Now it's local 00:00

            // After picking a date, show the time picker
            showTimePicker();
        });

        datePicker.show(getChildFragmentManager(), "DATE_PICKER");
    }
    // --- END: Date ---

    // --- Time Picker Method ---
    private void showTimePicker() {
        // Get current hour and minute
        int hour = selectedDateTime.get(Calendar.HOUR_OF_DAY);
        int minute = selectedDateTime.get(Calendar.MINUTE);

        // Create the Material Time Picker
        MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(hour)
                .setMinute(minute)
                .setTitleText("Select Expiration Time")
                .build();

        // Add listener for when a time is selected
        timePicker.addOnPositiveButtonClickListener(v -> {
            // Get the selected hour and minute
            int newHour = timePicker.getHour();
            int newMinute = timePicker.getMinute();

            // Update our Calendar object
            selectedDateTime.set(Calendar.HOUR_OF_DAY, newHour);
            selectedDateTime.set(Calendar.MINUTE, newMinute);

            // Format the date and time to a user-friendly string
            // Example: "Nov 07, 2025 at 5:30 PM"
            SimpleDateFormat formatter = new SimpleDateFormat("MMM dd, yyyy 'at' h:mm a", Locale.getDefault());
            formattedDateTimeString = formatter.format(selectedDateTime.getTime());

            // Set the text in the EditText field
            editTextExpires.setText(formattedDateTimeString);
        });

        timePicker.show(getChildFragmentManager(), "TIME_PICKER");
    }
    // --- END: Time ---

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        galleryLauncher.launch(intent);
    }

    private void saveDonation() {
        // Get data from fields
        String title = editTextFoodTitle.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();
        String quantity = editTextQuantity.getText().toString().trim();
        String location = editTextLocation.getText().toString().trim(); // This is now the address string

        // --- Input Validation ---
        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(description) ||
                TextUtils.isEmpty(quantity) || TextUtils.isEmpty(location)) {
            showToast("All fields are required.");
            return;
        }

        if (selectedImageUri == null) {
            showToast("Please select a photo for the donation.");
            return;
        }

        if (TextUtils.isEmpty(formattedDateTimeString)) {
            showToast("Please select an expiration date and time.");
            return;
        }

        // --- NEW: Check if Location is set ---
        if (selectedLatitude == 0.0 || selectedLongitude == 0.0) {
            showToast("Please select a pickup location from the map.");
            return;
        }
        // --- END: NEW ---

        if (currentDonorId == -1) {
            showToast("Error: Not logged in. Please restart the app.");
            return;
        }

        String imagePath = selectedImageUri.toString();

        // --- Create Donation Object ---
        Donation newDonation = new Donation();
        newDonation.donorId = currentDonorId;
        newDonation.title = title;
        newDonation.description = description;
        newDonation.quantity = quantity;
        newDonation.pickupLocation = location; // Save the address string
        newDonation.imagePath = imagePath;
        newDonation.status = "Available";
        newDonation.timestamp = System.currentTimeMillis();
        newDonation.expiresAt = formattedDateTimeString;
        newDonation.latitude = selectedLatitude;     // NEW
        newDonation.longitude = selectedLongitude;  // NEW

        // --- Save to Database on Background Thread ---
        executor.execute(() -> {
            db.donationDao().insert(newDonation);

            getActivity().runOnUiThread(() -> {
                showToast("Donation posted successfully!");
                Navigation.findNavController(getView()).navigate(R.id.action_addDonationFragment_to_donorDashboardFragment);
            });
        });
    }

    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }
}
//package com.app.foodconnect;
//
//import android.app.Activity;
//import android.content.Context;
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.net.Uri;
//import android.os.Bundle;
//import androidx.activity.result.ActivityResultLauncher;
//import androidx.activity.result.contract.ActivityResultContracts;
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//import androidx.fragment.app.Fragment;
//import androidx.navigation.Navigation;
//import android.text.TextUtils;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.ImageView;
//import android.widget.Toast;
//
//import com.bumptech.glide.Glide;
//import com.google.android.material.datepicker.MaterialDatePicker;
//import com.google.android.material.timepicker.MaterialTimePicker;
//import com.google.android.material.timepicker.TimeFormat;
//
//import java.text.SimpleDateFormat;
//import java.util.Calendar;
//import java.util.Locale;
//import java.util.TimeZone;
//import java.util.concurrent.Executor;
//import java.util.concurrent.Executors;
//
//public class AddDonationFragment extends Fragment {
//
//    // UI Elements
//    private EditText editTextFoodTitle;
//    private EditText editTextDescription;
//    private EditText editTextQuantity;
//    private EditText editTextLocation;
//    private Button buttonSaveDonation;
//    private Button buttonSelectPhoto;
//    private ImageView imageViewPreview;
//    private EditText editTextExpires; // NEW
//
//    // Database and Async
//    private AppDatabase db;
//    private Executor executor = Executors.newSingleThreadExecutor();
//
//    // Session
//    private SharedPreferences sharedPreferences;
//    private int currentDonorId = -1;
//
//    // Image Selection
//    private ActivityResultLauncher<Intent> galleryLauncher;
//    private Uri selectedImageUri = null;
//
//    // --- NEW: Date/Time Picker ---
//    private Calendar selectedDateTime = Calendar.getInstance();
//    private String formattedDateTimeString = "";
//    // --- END: NEW ---
//
//
//    public AddDonationFragment() {
//        // Required empty public constructor
//    }
//
//    @Override
//    public void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//
//        db = AppDatabase.getDatabase(requireContext());
//        sharedPreferences = requireActivity().getSharedPreferences(
//                LoginFragment.SHARED_PREFS_NAME, Context.MODE_PRIVATE);
//        currentDonorId = sharedPreferences.getInt(LoginFragment.KEY_USER_ID, -1);
//
//        // --- Register the ActivityResultLauncher for Gallery ---
//        galleryLauncher = registerForActivityResult(
//                new ActivityResultContracts.StartActivityForResult(),
//                result -> {
//                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
//                        selectedImageUri = result.getData().getData();
//
//                        try {
//                            requireActivity().getContentResolver().takePersistableUriPermission(
//                                    selectedImageUri,
//                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
//                            );
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//
//                        Glide.with(this)
//                                .load(selectedImageUri)
//                                .into(imageViewPreview);
//                    }
//                }
//        );
//    }
//
//    @Override
//    public View onCreateView(LayoutInflater inflater, ViewGroup container,
//                             Bundle savedInstanceState) {
//        // Inflate the layout for this fragment
//        return inflater.inflate(R.layout.fragment_add_donation, container, false);
//    }
//
//    @Override
//    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
//        super.onViewCreated(view, savedInstanceState);
//
//        // Find all UI elements
//        editTextFoodTitle = view.findViewById(R.id.editTextFoodTitle);
//        editTextDescription = view.findViewById(R.id.editTextDescription);
//        editTextQuantity = view.findViewById(R.id.editTextQuantity);
//        editTextLocation = view.findViewById(R.id.editTextLocation);
//        buttonSaveDonation = view.findViewById(R.id.buttonSaveDonation);
//        buttonSelectPhoto = view.findViewById(R.id.buttonSelectPhoto);
//        imageViewPreview = view.findViewById(R.id.imageViewDonationPreview);
//        editTextExpires = view.findViewById(R.id.editTextExpires); // NEW
//
//        // Set click listeners
//        buttonSaveDonation.setOnClickListener(v -> saveDonation());
//        buttonSelectPhoto.setOnClickListener(v -> openGallery());
//
//        // --- NEW: Click listener for Date/Time picker ---
//        editTextExpires.setOnClickListener(v -> showDatePicker());
//        // --- END: NEW ---
//    }
//
//    // --- NEW: Date Picker Method ---
//    private void showDatePicker() {
//        // Create the Material Date Picker
//        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
//                .setTitleText("Select Expiration Date")
//                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
//                .build();
//
//        // Add listener for when a date is selected
//        datePicker.addOnPositiveButtonClickListener(selection -> {
//            // 'selection' is the UTC milliseconds for the selected date at midnight.
//            // We need to store this in our Calendar object.
//            // We also need to adjust for the local time zone.
//            TimeZone timeZone = TimeZone.getDefault();
//            long offset = timeZone.getOffset(selection);
//            selectedDateTime.setTimeInMillis(selection + offset); // Now it's local 00:00
//
//            // After picking a date, show the time picker
//            showTimePicker();
//        });
//
//        datePicker.show(getChildFragmentManager(), "DATE_PICKER");
//    }
//    // --- END: NEW ---
//
//    // --- NEW: Time Picker Method ---
//    private void showTimePicker() {
//        // Get current hour and minute
//        int hour = selectedDateTime.get(Calendar.HOUR_OF_DAY);
//        int minute = selectedDateTime.get(Calendar.MINUTE);
//
//        // Create the Material Time Picker
//        MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
//                .setTimeFormat(TimeFormat.CLOCK_12H)
//                .setHour(hour)
//                .setMinute(minute)
//                .setTitleText("Select Expiration Time")
//                .build();
//
//        // Add listener for when a time is selected
//        timePicker.addOnPositiveButtonClickListener(v -> {
//            // Get the selected hour and minute
//            int newHour = timePicker.getHour();
//            int newMinute = timePicker.getMinute();
//
//            // Update our Calendar object
//            selectedDateTime.set(Calendar.HOUR_OF_DAY, newHour);
//            selectedDateTime.set(Calendar.MINUTE, newMinute);
//
//            // Format the date and time to a user-friendly string
//            // Example: "Nov 07, 2025 at 5:30 PM"
//            SimpleDateFormat formatter = new SimpleDateFormat("MMM dd, yyyy 'at' h:mm a", Locale.getDefault());
//            formattedDateTimeString = formatter.format(selectedDateTime.getTime());
//
//            // Set the text in the EditText field
//            editTextExpires.setText(formattedDateTimeString);
//        });
//
//        timePicker.show(getChildFragmentManager(), "TIME_PICKER");
//    }
//    // --- END: NEW ---
//
//    private void openGallery() {
//        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
//        intent.addCategory(Intent.CATEGORY_OPENABLE);
//        intent.setType("image/*");
//        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
//        galleryLauncher.launch(intent);
//    }
//
//    private void saveDonation() {
//        // Get data from fields
//        String title = editTextFoodTitle.getText().toString().trim();
//        String description = editTextDescription.getText().toString().trim();
//        String quantity = editTextQuantity.getText().toString().trim();
//        String location = editTextLocation.getText().toString().trim();
//
//        // --- Input Validation ---
//        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(description) ||
//                TextUtils.isEmpty(quantity) || TextUtils.isEmpty(location)) {
//            showToast("All fields are required.");
//            return;
//        }
//
//        if (selectedImageUri == null) {
//            showToast("Please select a photo for the donation.");
//            return;
//        }
//
//        // --- NEW: Check if Expiration is set ---
//        if (TextUtils.isEmpty(formattedDateTimeString)) {
//            showToast("Please select an expiration date and time.");
//            return;
//        }
//        // --- END: NEW ---
//
//        if (currentDonorId == -1) {
//            showToast("Error: Not logged in. Please restart the app.");
//            return;
//        }
//
//        String imagePath = selectedImageUri.toString();
//
//        // --- Create Donation Object ---
//        Donation newDonation = new Donation();
//        newDonation.donorId = currentDonorId;
//        newDonation.title = title;
//        newDonation.description = description;
//        newDonation.quantity = quantity;
//        newDonation.pickupLocation = location;
//        newDonation.imagePath = imagePath;
//        newDonation.status = "Available";
//        newDonation.timestamp = System.currentTimeMillis();
//        newDonation.expiresAt = formattedDateTimeString; // NEW: Save the date string
//
//        // --- Save to Database on Background Thread ---
//        executor.execute(() -> {
//            db.donationDao().insert(newDonation);
//
//            getActivity().runOnUiThread(() -> {
//                showToast("Donation posted successfully!");
//                Navigation.findNavController(getView()).navigate(R.id.action_addDonationFragment_to_donorDashboardFragment);
//            });
//        });
//    }
//
//    private void showToast(String message) {
//        if (getContext() != null) {
//            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
//        }
//    }
//}