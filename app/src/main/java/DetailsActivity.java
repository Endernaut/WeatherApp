package edu.uiuc.cs427app;

import android.os.Bundle;
import android.view.View;
import android.content.Intent;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import android.content.SharedPreferences;

public class DetailsActivity extends AppCompatActivity{

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Get username and UI theme given username
        Intent intent = getIntent();
        String username = intent.getStringExtra("USERNAME_KEY");
        SharedPreferences preferences = getSharedPreferences("theme_prefs", MODE_PRIVATE);
        boolean isDarkTheme = preferences.getBoolean("theme_" + username, false);

        // Adjust theme to light/dark
        if (isDarkTheme) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        // Process the Intent payload that has opened this Activity and show the information accordingly
        String cityName = getIntent().getStringExtra("city");
        String welcome = "Welcome to the "+cityName;
        String cityWeatherInfo = "Check out detailed information about "+cityName;

        // Initializing the GUI elements
        TextView welcomeMessage = findViewById(R.id.welcomeText);
        TextView cityInfoMessage = findViewById(R.id.cityInfo);

        welcomeMessage.setText(welcome);
        cityInfoMessage.setText(cityWeatherInfo);

        // Show the map information of a city
        Button buttonMap = findViewById(R.id.mapButton);
        buttonMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleMap();
            }
        });

        // View weather details of a city
        Button weatherButton = findViewById(R.id.weatherButton);
        weatherButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DetailsActivity.this, WeatherActivity.class);
                intent.putExtra("CITY_NAME", cityName); // Pass the username with a key
                intent.putExtra("USERNAME_KEY", username); // Pass the username with a key
                startActivity(intent);
            }
        });
    }
    private void handleMap() {
        //TODO map function
        ;
    }

}

