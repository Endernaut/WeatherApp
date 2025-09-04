package edu.uiuc.cs427app;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Switch;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import android.content.SharedPreferences;

public class SettingsActivity extends AppCompatActivity{
    private Switch switchTheme;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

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

        switchTheme = findViewById(R.id.switchTheme);
        switchTheme.setChecked(isDarkTheme);

        //Toggle switch for theme
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked != isDarkTheme) {
                SharedPreferences.Editor editor = preferences.edit();
                editor.putBoolean("theme_" + username, isChecked);  // 'username' is the logged-in user
                editor.apply();

                AppCompatDelegate.setDefaultNightMode(
                        isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
                );

                //Recreate the screen with new theme
                recreate();
            }
        });
    }
}



