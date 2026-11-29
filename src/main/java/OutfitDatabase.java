package main.java;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

import com.google.gson.Gson;

public class OutfitDatabase {

    private ArrayList<TemperatureRule> temperatureRules;
    private ArrayList<WeatherRule> weatherRules;
    private ArrayList<ClothingItem> clothing;

    public static OutfitDatabase loadFromFile(String filePath)
            throws IOException {

        Gson gson = new Gson();

        try (FileReader reader = new FileReader(filePath)) {
            return gson.fromJson(reader, OutfitDatabase.class);
        }
    }

    public ArrayList<TemperatureRule> getTemperatureRules() {
        return temperatureRules;
    }

    public ArrayList<WeatherRule> getWeatherRules() {
        return weatherRules;
    }

    public ArrayList<ClothingItem> getClothing() {
        return clothing;
    }

    // represents one piece of clothing
    public static class ClothingItem {

        private String name;
        private String category;
        private int layers;
        private int warmth;
        private int priority;
        private boolean rainProtection;
        private boolean baseLayer;

        public String getName() {
            return name;
        }

        public String getCategory() {
            return category;
        }

        public int getLayers() {
            return layers;
        }

        public int getWarmth() {
            return warmth;
        }

        public int getPriority() {
            return priority;
        }

        public boolean hasRainProtection() {
            return rainProtection;
        }

        public boolean isBaseLayer() {
            return baseLayer;
        }
    }

    // represents a temperature range and its required warmth levels
    public static class TemperatureRule {

        private int minTemp;
        private int maxTemp;
        private int minUpperWarmth;
        private int minLowerWarmth;

        public int getMinTemp() {
            return minTemp;
        }

        public int getMaxTemp() {
            return maxTemp;
        }

        public int getMinUpperWarmth() {
            return minUpperWarmth;
        }

        public int getMinLowerWarmth() {
            return minLowerWarmth;
        }
    }

    // additional info about the weather condition i.e snow, raining, extra warmth
    // or accessories
    public static class WeatherRule {

        private String condition;
        private boolean upperRainProtection;
        private int additionalUpperWarmth;
        private ArrayList<String> accessories;

        public String getCondition() {
            return condition;
        }

        public boolean requiresUpperRainProtection() {
            return upperRainProtection;
        }

        public int getAdditionalUpperWarmth() {
            return additionalUpperWarmth;
        }

        public ArrayList<String> getAccessories() {
            return accessories;
        }
    }
}
