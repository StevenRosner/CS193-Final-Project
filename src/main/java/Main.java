
package main.java;

import java.io.IOException;
import java.util.ArrayList;
import com.google.gson.JsonSyntaxException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class Main {

    void main() {
        IO.println("==============================");
        IO.println("    WEATHER OUTFIT ADVISOR");
        IO.println("==============================");

        // Get and validate location

        WeatherData weather = null;
        String apiLocation = "";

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

            apiLocation = location + ",US";

            IO.println("\nFetching weather data...");

            try {
                weather = WeatherAPI.getCurrentWeather(apiLocation);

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

        // ask to check at certain time of day

        // Ask whether the user wants to schedule another weather check
        String scheduleChoice = "";

        while (!scheduleChoice.equalsIgnoreCase("y")
                && !scheduleChoice.equalsIgnoreCase("n")) {

            scheduleChoice = IO.readln(
                    "\nSchedule another weather check? (y/n): ").trim();

            if (!scheduleChoice.equalsIgnoreCase("y")
                    && !scheduleChoice.equalsIgnoreCase("n")) {
                IO.println("Please enter y or n.");
            }
        }

        if (scheduleChoice.equalsIgnoreCase("n")) {
            IO.println("Finished. Have a great day!");
            return;
        }

        // Get the scheduled time
        LocalTime scheduledTime = null;

        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm");

        while (scheduledTime == null) {

            try {
                String input = IO.readln(
                        "Enter the time for the weather check (HH:mm, 24-hour format): ");

                scheduledTime = LocalTime.parse(input.trim(), timeFormat);

            } catch (DateTimeParseException e) {
                IO.println("Invalid time. Example: 07:30 or 15:45.");
            }
        }

        // Determine when the scheduled check should happen
        LocalDateTime now = LocalDateTime.now();

        LocalDateTime scheduledDateTime = now.toLocalDate().atTime(scheduledTime);

        // If the time has passed, schedule it for tomorrow
        if (!scheduledDateTime.isAfter(now)) {
            scheduledDateTime = scheduledDateTime.plusDays(1);
        }

        long waitMillis = Duration.between(
                LocalDateTime.now(), scheduledDateTime).toMillis();

        DateTimeFormatter displayFormat = DateTimeFormatter.ofPattern("MMM d 'at' h:mm a");

        IO.println("\nWeather check scheduled for "
                + scheduledDateTime.format(displayFormat));

        IO.println("Keep the application running.");
        IO.println("Press Ctrl+C to stop.");

        // Wait until the scheduled time
        try {
            Thread.sleep(waitMillis);

            IO.println("\nScheduled weather check starting...");

            WeatherData updatedWeather = WeatherAPI.getCurrentWeather(apiLocation);

            ArrayList<String> updatedOutfit = OutfitRecommender.recommendOutfit(updatedWeather, database);

            // Check whether a valid outfit was generated
            if (updatedOutfit == null || updatedOutfit.isEmpty()
                    || updatedOutfit.contains("No temperature rule found.")) {

                IO.println("Could not generate an updated outfit.");
                return;
            }

            // Compare the new recommendation with the original
            if (updatedOutfit.equals(outfit)) {

                IO.println("\nNo outfit changes detected.");

            } else {

                IO.println("\nNew outfit recommendation!");

                IO.println("\nPrevious outfit:");
                for (String item : outfit) {
                    IO.println("- " + item);
                }

                IO.println("\nUpdated outfit:");
                for (String item : updatedOutfit) {
                    IO.println("- " + item);
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            IO.println("\nScheduled weather check stopped.");

        } catch (IllegalArgumentException e) {
            IO.println("Weather update failed: " + e.getMessage());

        } catch (IllegalStateException e) {
            IO.println("Configuration error: " + e.getMessage());

        } catch (IOException e) {
            IO.println("Weather update failed: " + e.getMessage());
        }

    }
}
