package edu.uiuc.cs427app;

import android.content.Intent;
import android.media.Image;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Switch;
import android.widget.Toast;
import android.content.SharedPreferences;
import android.app.AlertDialog;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import android.util.Log;

public class MainActivity extends AppCompatActivity {

    ArrayList<String> locationList = new ArrayList<>();
    private LinearLayout locationLayout;
    private Button buttonAddLocation;
    private Button buttonSignOut;
    private Button buttonSettings;

    private String username;
    private static final String PREFS_NAME = "UserPreferences";
    private static final String THEME_KEY_PREFIX = "theme_";

    // Method called when the activity is first created
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Get username and UI theme given username
        username = getIntent().getStringExtra("username");
        SharedPreferences preferences = getSharedPreferences("theme_prefs", MODE_PRIVATE);
        boolean isDarkTheme = preferences.getBoolean("theme_" + username, false);

        // Adjust theme to light/dark
        if (isDarkTheme) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Set the title with username
        TextView titleText = findViewById(R.id.titleText);
        titleText.setText("CS427 Project App - " + username);

        // Initialize UI components
        locationLayout = findViewById(R.id.locationLayout);
        buttonAddLocation = findViewById(R.id.buttonAddLocation);
        buttonSignOut = findViewById(R.id.buttonSignOut);  // Added this line
        buttonSettings = findViewById(R.id.buttonSettings);


        // Load saved cities
        SharedPreferences cityPrefs = getSharedPreferences("cityPrefs", MODE_PRIVATE);
        Set<String> citySet = cityPrefs.getStringSet("cityList_" + username, null);
        if (citySet != null) {
            ArrayList<String> listCities = new ArrayList<String>(citySet);
            for (int i = 0; i < listCities.size(); i++) {
                addLocation(listCities.get(i));
            }
        }

        // Set up Sign Out button
        buttonSignOut.setOnClickListener(new View.OnClickListener() {  // Added this block
            @Override
            public void onClick(View v) {
                signOut();
            }
        });

        // Set up Add Location button
        buttonAddLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddLocationDialog();
            }
        });

        //Set up Settings button
        buttonSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
                intent.putExtra("USERNAME_KEY", username); // Pass the username with a key
                startActivity(intent);
            }
        });
    }

    /**
     * Signs the user out of the application.
     * Saves the user's city list to SharedPreferences and clears the activity stack.
     * Navigates back to the LoginActivity and shows a toast message.
     */
    private void signOut() {
        // Save user's city list
        SharedPreferences cityPrefs = getSharedPreferences("cityPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = cityPrefs.edit();
        Set<String> cities = new HashSet<String>();
        cities.addAll(locationList);
        editor.putStringSet("cityList_" + username, cities);
        editor.apply();

        // Clear any user-specific data
        locationList.clear();
        locationLayout.removeAllViews();

        // Create intent to go back to login screen
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        // Clear the activity stack so user can't go back using back button
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();  // Close the current activity

        Toast.makeText(MainActivity.this, "Signed out successfully", Toast.LENGTH_SHORT).show();
    }

    /**
     * Displays a dialog to add a new location.
     * Users can input the location name, which will be added to the list and UI.
     */
    private void showAddLocationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Location");

        final EditText input = new EditText(this);
        builder.setView(input);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String location = input.getText().toString();
            if (!location.isEmpty()) {
                addLocation(location);
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    /**
     * Adds a location to the list and updates the UI to display it.
     * @param location The name of the location to add
     */
    private void addLocation(String location) {
        locationList.add(location);

        LinearLayout city = new LinearLayout(this);
        city.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView cityName = new TextView(this);
        cityName.setText(location);
        cityName.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1.0f
        ));

        // Weather button
        Button weatherButton = new Button(this);
        weatherButton.setText("Show Weather");
        weatherButton.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        weatherButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, WeatherActivity.class);
            intent.putExtra("CITY_NAME", location);
            intent.putExtra("USERNAME_KEY", username);
            startActivity(intent);
        });

        // Delete button
        Button deleteButton = new Button(this);
        deleteButton.setText("Delete");
        deleteButton.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        deleteButton.setOnClickListener(v -> {
            locationLayout.removeView(city);
            locationList.remove(location);
        });

        city.addView(cityName);
        city.addView(weatherButton);
        city.addView(deleteButton);

        locationLayout.addView(city);
    }
}

