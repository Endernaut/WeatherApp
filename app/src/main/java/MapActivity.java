
package edu.uiuc.cs427app;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/**
 * MapActivity class displays a map using a WebView, showing a specific location
 * based on the latitude and longitude passed from the previous activity.
 */
public class MapActivity extends AppCompatActivity {

    private WebView mapWebView;
    private TextView cityNameTextView;

    // Method called when the activity is first created
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Initializes the activity, sets the content view, and loads the map with the specified location
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Set up the WebView and TextView, and configure WebView settings
        cityNameTextView = findViewById(R.id.cityNameTextView);
        mapWebView = findViewById(R.id.activity_map_webview);

        String cityName = getIntent().getStringExtra("cityName");
        double latitude = getIntent().getDoubleExtra("latitude", 0.0);
        double longitude = getIntent().getDoubleExtra("longitude", 0.0);

        cityNameTextView.setText(cityName);

        WebSettings webSettings = mapWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        mapWebView.setWebViewClient(new WebViewClient());

        // Updated URL format for embedded maps
        String mapUrl = "https://maps.google.com/maps?q=" + latitude + "," + longitude + "&t=&z=15&ie=UTF8&iwloc=&output=embed";

        // Load HTML with iframe
        String htmlData = "<html><body style='margin:0;padding:0;'>" +
                "<iframe width='100%' height='100%' frameborder='0' style='border:0' " +
                "src='" + mapUrl + "'></iframe>" +
                "</body></html>";

        mapWebView.loadData(htmlData, "text/html", "utf-8");
    }
}
