package edu.uiuc.cs427app;

import android.os.Bundle;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import android.content.SharedPreferences;
import android.widget.TextView;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import edu.uiuc.cs427app.model.City;
import edu.uiuc.cs427app.model.Weather;
import edu.uiuc.cs427app.network.WeatherAPIService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

import android.util.Log;
import java.util.List;

/**
 * WeatherActivity class handles fetching and displaying weather information for a specified city.
 * It uses Retrofit for network requests to fetch weather data from the AccuWeather API.
 */
public class WeatherActivity extends AppCompatActivity {

    private String city;
    private String username;
    private String apiKey;
    private WeatherAPIService weatherAPIService;
    private double latitude, longitude; // Add these variables

    // Method called when the activity is first created
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);

        // Get API key from BuildConfig
        apiKey = BuildConfig.ACCUWEATHER_API_KEY;

        // Get other info from the previous activity
        Intent intent = getIntent();
        city = intent.getStringExtra("CITY_NAME");
        username = intent.getStringExtra("USERNAME_KEY");

        SharedPreferences preferences = getSharedPreferences("theme_prefs", MODE_PRIVATE);
        boolean isDarkTheme = preferences.getBoolean("theme_" + username, false);

        // Adjust theme to light/dark
        if (isDarkTheme) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        TextView titleMessage = findViewById(R.id.weatherTitle);
        titleMessage.setText("Weather for " + city);

        // Initialize Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://dataservice.accuweather.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .client(getOkHttpClient())
                .build();

        weatherAPIService = retrofit.create(WeatherAPIService.class);

        // Fetch weather data
        fetchCityData();

        // Refresh weather data
        Button refreshButton = findViewById(R.id.refresh);
        refreshButton.setOnClickListener(v -> fetchCityData());

        // Set up the "Show Map" button
        Button mapButton = findViewById(R.id.mapButton); // Ensure this button exists in activity_weather.xml
        mapButton.setOnClickListener(v -> {
            // Start MapActivity and pass city name, latitude, and longitude
            Intent mapIntent = new Intent(WeatherActivity.this, MapActivity.class);
            mapIntent.putExtra("cityName", city);
            mapIntent.putExtra("latitude", latitude);
            mapIntent.putExtra("longitude", longitude);
            startActivity(mapIntent);
        });
    }

    /**
     * Configures the OkHttpClient with an HTTP logging interceptor for monitoring network requests.
     * @return Configured OkHttpClient instance
     */
    private OkHttpClient getOkHttpClient() {
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        return new OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .build();
    }

    /**
     * Fetches city details such as latitude, longitude, and city key from the AccuWeather API.
     * Calls fetchWeatherData() to get weather information using the city key.
     */
    private void fetchCityData() {
        weatherAPIService.getCityDetails(apiKey, city).enqueue(new Callback<List<City>>() {
            @Override
            public void onResponse(Call<List<City>> call, Response<List<City>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    City cityDetails = response.body().get(0);
                    String cityKey = cityDetails.getKey();
                    latitude = cityDetails.getGeoPosition().getLatitude(); // Get latitude
                    longitude = cityDetails.getGeoPosition().getLongitude(); // Get longitude

                    Log.d("WeatherActivity", "Latitude: " + latitude + ", Longitude: " + longitude);

                    // Fetch and display the weather data
                    fetchWeatherData(cityKey);
                } else {
                    Log.e("WeatherActivity", "Error: " + response.code() + " - " + response.message());
                    Toast.makeText(WeatherActivity.this, "City not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<City>> call, Throwable t) {
                Log.e("WeatherActivity", "Error fetching city data", t);
                Toast.makeText(WeatherActivity.this, "Error fetching city data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Fetches the weather conditions for the city using the city key from the AccuWeather API.
     * @param cityKey The key of the city used to request weather data
     */
    private void fetchWeatherData(String cityKey) {
        weatherAPIService.getWeatherConditions(cityKey, apiKey, true).enqueue(new Callback<List<Weather>>() {
            @Override
            public void onResponse(Call<List<Weather>> call, Response<List<Weather>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Weather weather = response.body().get(0);
                    displayWeatherData(weather);
                } else {
                    Toast.makeText(WeatherActivity.this, "Weather data not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Weather>> call, Throwable t) {
                Toast.makeText(WeatherActivity.this, "Error fetching weather data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Displays the fetched weather data on the UI.
     * @param weather The Weather object containing the weather details to be displayed
     */
    private void displayWeatherData(Weather weather) {
        TextView dateTimeTextView = findViewById(R.id.dateTimeTextView);
        TextView temperatureTextView = findViewById(R.id.temperatureTextView);
        TextView weatherTextView = findViewById(R.id.weatherTextView);
        TextView humidityTextView = findViewById(R.id.humidityTextView);
        TextView windTextView = findViewById(R.id.windTextView);

        String dateTime = "Last updated: " + weather.getLocalObservationDateTime();
        String temperature = "Temperature: " + weather.getTemperature().getImperial().getValue() + " °F";
        String condition = "Condition: " + weather.getWeatherText();
        String humidity = "Humidity: " + weather.getRelativeHumidity() + "%";
        String wind = "Wind: " + weather.getWind().getSpeed().getImperial().getValue() +
                " mi/h, Direction: " + weather.getWind().getDirection().getEnglish();

        dateTimeTextView.setText(dateTime);
        temperatureTextView.setText(temperature);
        weatherTextView.setText(condition);
        humidityTextView.setText(humidity);
        windTextView.setText(wind);

        // Format weather data for LLM insights
        String weatherData = String.format(
                "Weather in %s:\n%s\n%s\n%s\n%s\n%s",
                city, dateTime, temperature, condition, humidity, wind
        );

        // Set up Weather Insights button
        Button insightsButton = findViewById(R.id.weatherInsightsButton);
        insightsButton.setOnClickListener(v -> {
            Intent insightIntent = new Intent(WeatherActivity.this, LLMInsightActivity.class);
            insightIntent.putExtra("weatherData", weatherData);
            startActivity(insightIntent);
        });
    }
}
