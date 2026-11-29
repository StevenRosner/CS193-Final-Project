package main.java;

import java.util.ArrayList;

public class OutfitRecommender {

    public static ArrayList<String> recommendOutfit(
            WeatherData weather, OutfitDatabase database) {

        ArrayList<String> outfit = new ArrayList<>();

        // Find the temperature rule
        double temperature = weather.getFeelsLike();
        OutfitDatabase.TemperatureRule temperatureRule = null;

        for (OutfitDatabase.TemperatureRule rule : database.getTemperatureRules()) {
            if (temperature >= rule.getMinTemp()
                    && temperature < rule.getMaxTemp() + 1) {
                temperatureRule = rule;
                break;
            }
        }

        if (temperatureRule == null) {
            outfit.add("No temperature rule found.");
            return outfit;
        }

        // Check for weather conditions
        boolean needsRainProtection = false;
        int additionalWarmth = 0;

        ArrayList<String> accessories = new ArrayList<>();
        String description = weather.getDescription().toLowerCase();

        for (OutfitDatabase.WeatherRule rule : database.getWeatherRules()) {
            if (description.contains(rule.getCondition())) {

                if (rule.requiresUpperRainProtection()) {
                    needsRainProtection = true;
                }

                additionalWarmth += rule.getAdditionalUpperWarmth();
                accessories.addAll(rule.getAccessories());
            }
        }

        // Calculate required warmth
        int upperWarmth = temperatureRule.getMinUpperWarmth()
                + additionalWarmth;

        int lowerWarmth = temperatureRule.getMinLowerWarmth();

        // Select upper-body clothing
        ArrayList<OutfitDatabase.ClothingItem> upperClothing = selectClothing(database, "upper", upperWarmth,
                needsRainProtection);

        for (OutfitDatabase.ClothingItem item : upperClothing) {
            outfit.add("Upper: " + item.getName());
        }

        // Select lower-body clothing
        ArrayList<OutfitDatabase.ClothingItem> lowerClothing = selectClothing(database, "lower", lowerWarmth, false);

        for (OutfitDatabase.ClothingItem item : lowerClothing) {
            outfit.add("Lower: " + item.getName());
        }

        // Add weather accessories
        for (String accessory : accessories) {
            outfit.add("Accessory: " + accessory);
        }

        return outfit;
    }

    // Selects clothing until the required warmth is reached
    private static ArrayList<OutfitDatabase.ClothingItem> selectClothing(
            OutfitDatabase database, String category,
            int requiredWarmth, boolean needsRainProtection) {

        ArrayList<OutfitDatabase.ClothingItem> selected = new ArrayList<>();
        int currentWarmth = 0;

        // Add rain protection first if needed
        if (needsRainProtection) {
            OutfitDatabase.ClothingItem rainItem = findBestItem(database, category, selected, true);

            if (rainItem != null) {
                selected.add(rainItem);
                currentWarmth += rainItem.getWarmth();
            }
        }

        // Keep adding the warmest available items until warmth is sufficient
        while (currentWarmth < requiredWarmth) {
            OutfitDatabase.ClothingItem bestItem = findBestItem(database, category, selected, false);

            if (bestItem == null) {
                break;
            }

            selected.add(bestItem);
            currentWarmth += bestItem.getWarmth();
        }

        return selected;
    }

    // Finds the warmest clothing item that has not already been selected
    private static OutfitDatabase.ClothingItem findBestItem(
            OutfitDatabase database, String category,
            ArrayList<OutfitDatabase.ClothingItem> selected,
            boolean rainProtectionOnly) {

        OutfitDatabase.ClothingItem bestItem = null;

        for (OutfitDatabase.ClothingItem item : database.getClothing()) {
            // filters by upper or lower clothing; skip what we dont want
            if (!item.getCategory().equals(category)) {
                continue;
            }
            // no dupes
            if (selected.contains(item)) {
                continue;
            }

            if (rainProtectionOnly && !item.hasRainProtection()) {
                continue;
            }
            // prioritize warmth levels with priority levels for ties
            if (bestItem == null
                    || item.getWarmth() > bestItem.getWarmth()
                    || (item.getWarmth() == bestItem.getWarmth()
                            && item.getPriority() < bestItem.getPriority())) {

                bestItem = item;
            }
        }

        return bestItem;
    }
}
