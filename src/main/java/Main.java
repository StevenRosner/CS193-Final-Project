
package main.java;

import java.io.IOException;
import java.util.ArrayList;
import com.google.gson.JsonSyntaxException;

public class Main {

    void main() {
        IO.println("==============================");
        IO.println("    WEATHER OUTFIT ADVISOR");
        IO.println("==============================");

        // Get and validate location

        WeatherData weather = null;

        while (weather == null) {

            String location = IO.readln(
                    "Enter your city and state (City, ST):\n").trim();

            if (location.isEmpty()) {
                IO.println("Error: Location cannot be empty.");
                continue;
            }

            if (!location.contains(",")) {
                IO.println("Error: Please enter a city and state (City, ST).");
                continue;
            }

            location += ",US";

            IO.println("\nFetching weather data...");

            try {
                weather = WeatherAPI.getCurrentWeather(location);

            } catch (IllegalArgumentException e) {
                IO.println("Error: Location not found. Check your spelling.");

            } catch (IllegalStateException e) {
                IO.println("Configuration error: " + e.getMessage());
                return;

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                IO.println("Weather request was interrupted.");
                return;

            } catch (IOException e) {
                IO.println("Weather error: " + e.getMessage());
                return;
            }
        }

        // Load clothing database
        OutfitDatabase database;

        try {
            database = OutfitDatabase.loadFromFile(
                    "data/clothingRules.json");

            if (database == null) {
                IO.println("Error: Clothing database is empty or invalid.");
                return;
            }

        } catch (JsonSyntaxException e) {
            IO.println("Error: Clothing database contains invalid JSON.");
            return;

        } catch (IOException e) {
            IO.println("Error: Could not find or read clothing database.");
            return;
        }

        // Generate outfit recommendation
        ArrayList<String> outfit = OutfitRecommender.recommendOutfit(weather, database);

        // Display current weather
        IO.println();
        IO.println("====== CURRENT WEATHER =======");
        IO.println("Location: " + weather.getCity());
        IO.println("Temperature: " + weather.getTemp() + "°F");
        IO.println("Feels Like: " + weather.getFeelsLike() + "°F");
        IO.println("Humidity: " + weather.getHumidity() + "%");
        IO.println("Conditions: " + weather.getDescription());
        IO.println("==============================");

        // Check whether an outfit was generated
        if (outfit == null || outfit.isEmpty()
                || outfit.contains("No temperature rule found.")) {

            IO.println("\nCould not generate an outfit.");
            IO.println("Check your clothing database and temperature rules.");
            return;
        }

        // Display recommended outfit
        IO.println("\n========== RECOMMENDED OUTFIT ==========");

        for (String item : outfit) {
            IO.println("- " + item);
        }

        IO.println("========================================");
    }
}
