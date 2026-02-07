package com.app.foodconnect;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private AppBarConfiguration appBarConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Find the Toolbar we just added
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar); // Set it as the app's action bar

        // 2. Find the NavController
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        navController = navHostFragment.getNavController();

        // 3. Define "Top-Level" screens (these won't show a "Back" arrow)
        Set<Integer> topLevelDestinations = new HashSet<>();
        topLevelDestinations.add(R.id.splashFragment);
        topLevelDestinations.add(R.id.loginFragment);
        topLevelDestinations.add(R.id.donorDashboardFragment);
        topLevelDestinations.add(R.id.recipientDashboardFragment);

        // 4. Set up the AppBarConfiguration
        appBarConfiguration = new AppBarConfiguration.Builder(topLevelDestinations).build();

        // 5. Link the NavController to the Toolbar (this adds titles and back buttons)
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
    }

    // This method handles the "Up" (back) button in the toolbar
    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }
}