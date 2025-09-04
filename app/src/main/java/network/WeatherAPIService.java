package edu.uiuc.cs427app.network;

import edu.uiuc.cs427app.model.City;
import edu.uiuc.cs427app.model.Weather;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;
import java.util.List;

public interface WeatherAPIService {

    // Get the city details (City Key)
    @GET("locations/v1/cities/search")
    Call<List<City>> getCityDetails(@Query("apikey") String apiKey, @Query("q") String city);

    // Get the weather conditions using the city key
    @GET("currentconditions/v1/{cityKey}")
    Call<List<Weather>> getWeatherConditions(@Path("cityKey") String cityKey, @Query("apikey") String apiKey, @Query("details") boolean details);
}