package main.java;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class WeatherAPI {

    public static WeatherData getCurrentWeather(String location) throws IOException, InterruptedException {
        // API key held in env so its not public
        String key = System.getenv("OPENWEATHER_API_KEY");

        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("API key not found");
        }

        // URL Encoding the user location
        String encodedLocation = URLEncoder.encode(location, StandardCharsets.UTF_8);
        // Structuring url request type and variables
        String url = "https://api.openweathermap.org/data/2.5/weather?q="
                + encodedLocation
                + "&appid=" + key
                + "&units=imperial";
        // client and request set up
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        // get response from request
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        // any code but 200 is a failure
        int status = response.statusCode();

        if (status == 404) {
            throw new IllegalArgumentException("Location not found.");

        } else if (status == 401 || status == 403) {
            throw new IllegalStateException("Invalid API key.");

        } else if (status == 429) {
            throw new IOException("API request limit reached. Try again later.");

        } else if (status >= 500) {
            throw new IOException("Weather service is currently unavailable.");

        } else if (status != 200) {
            throw new IOException("Weather request failed. Status code: " + status);
        }

        // start parsing json response into variables
        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();

        String city = json.get("name").getAsString();

        JsonObject main = json.getAsJsonObject("main");

        double temp = main.get("temp").getAsDouble();
        int humidity = main.get("humidity").getAsInt();
        double feelsLike = main.get("feels_like").getAsDouble();
        // weather is an array inside the json response
        JsonArray weatherArray = json.getAsJsonArray("weather");
        // take first part of weather array as JSON, parse as string
        String description = weatherArray.get(0).getAsJsonObject().get("description").getAsString();

        return new WeatherData(city, temp, feelsLike, humidity, description);
    }
}
