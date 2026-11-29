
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

        if (upperClothing.isEmpty()) {
            outfit.add("No suitable upper-body clothing combination found.");
        } else {
            for (OutfitDatabase.ClothingItem item : upperClothing) {
                outfit.add("Upper: " + item.getName());
            }

            if (getTotalWarmth(upperClothing) < upperWarmth) {
                outfit.add("Warning: Available upper clothing does not meet the required warmth.");
            }
        }

        // Select lower-body clothing
        ArrayList<OutfitDatabase.ClothingItem> lowerClothing = selectClothing(database, "lower", lowerWarmth, false);

        if (lowerClothing.isEmpty()) {
            outfit.add("No suitable lower-body clothing combination found.");
        } else {
            for (OutfitDatabase.ClothingItem item : lowerClothing) {
                outfit.add("Lower: " + item.getName());
            }

            if (getTotalWarmth(lowerClothing) < lowerWarmth) {
                outfit.add("Warning: Available lower clothing does not meet the required warmth.");
            }
        }

        // Add weather accessories
        for (String accessory : accessories) {
            outfit.add("Accessory: " + accessory);
        }

        return outfit;
    }

    // Finds the best combination of clothing for a category
    private static ArrayList<OutfitDatabase.ClothingItem> selectClothing(
            OutfitDatabase database, String category,
            int requiredWarmth, boolean needsRainProtection) {

        ArrayList<OutfitDatabase.ClothingItem> available = new ArrayList<>();

        // Collect clothing that can be used in the current weather
        for (OutfitDatabase.ClothingItem item : database.getClothing()) {

            if (!item.getCategory().equals(category)) {
                continue;
            }

            // Skip rain-exclusive clothing when rain protection is not needed
            if (item.hasRainProtection() && !needsRainProtection) {
                continue;
            }

            available.add(item);
        }

        ArrayList<OutfitDatabase.ClothingItem> best = new ArrayList<>();
        ArrayList<OutfitDatabase.ClothingItem> current = new ArrayList<>();

        findBestCombination(
                available, 0, current, best, requiredWarmth, needsRainProtection);

        return best;
    }

    // Tests combinations by either including or skipping each clothing item
    private static void findBestCombination(
            ArrayList<OutfitDatabase.ClothingItem> available,
            int index,
            ArrayList<OutfitDatabase.ClothingItem> current,
            ArrayList<OutfitDatabase.ClothingItem> best,
            int requiredWarmth,
            boolean needsRainProtection) {

        // Check a completed combination
        if (index == available.size()) {

            int baseLayerCount = 0;
            int rainItemCount = 0;

            for (OutfitDatabase.ClothingItem item : current) {
                if (item.isBaseLayer()) {
                    baseLayerCount++;
                }

                if (item.hasRainProtection()) {
                    rainItemCount++;
                }
            }

            // Require exactly one base layer and at most one rain item
            if (baseLayerCount != 1 || rainItemCount > 1) {
                return;
            }

            // Require rain protection when the weather calls for it
            if (needsRainProtection && rainItemCount != 1) {
                return;
            }

            // Save the combination if it is better than the current best
            if (best.isEmpty()
                    || isBetterCombination(current, best, requiredWarmth)) {

                best.clear();
                best.addAll(current);
            }

            return;
        }

        // First, test the combination without this item
        findBestCombination(
                available, index + 1, current, best,
                requiredWarmth, needsRainProtection);

        // Then, test the combination with this item
        current.add(available.get(index));

        findBestCombination(
                available, index + 1, current, best,
                requiredWarmth, needsRainProtection);

        // Remove the item before testing other combinations
        current.remove(current.size() - 1);
    }

    // Compares two complete clothing combinations
    private static boolean isBetterCombination(
            ArrayList<OutfitDatabase.ClothingItem> candidate,
            ArrayList<OutfitDatabase.ClothingItem> best,
            int requiredWarmth) {

        int candidateWarmth = getTotalWarmth(candidate);
        int bestWarmth = getTotalWarmth(best);

        boolean candidateMeetsRequirement = candidateWarmth >= requiredWarmth;
        boolean bestMeetsRequirement = bestWarmth >= requiredWarmth;

        // Prefer a combination that meets the warmth requirement
        if (candidateMeetsRequirement != bestMeetsRequirement) {
            return candidateMeetsRequirement;
        }

        // If both meet the requirement, prefer less excess warmth
        if (candidateMeetsRequirement && candidateWarmth != bestWarmth) {
            return candidateWarmth < bestWarmth;
        }

        // If neither meets the requirement, prefer more warmth
        if (!candidateMeetsRequirement && candidateWarmth != bestWarmth) {
            return candidateWarmth > bestWarmth;
        }

        int candidateLayers = 0;
        int bestLayers = 0;
        int candidatePriority = 0;
        int bestPriority = 0;

        for (OutfitDatabase.ClothingItem item : candidate) {
            candidateLayers += item.getLayers();
            candidatePriority += item.getPriority();
        }

        for (OutfitDatabase.ClothingItem item : best) {
            bestLayers += item.getLayers();
            bestPriority += item.getPriority();
        }

        // Prefer fewer total layers
        if (candidateLayers != bestLayers) {
            return candidateLayers < bestLayers;
        }

        // Prefer fewer clothing items
        if (candidate.size() != best.size()) {
            return candidate.size() < best.size();
        }

        // Lower priority values are preferred
        return candidatePriority < bestPriority;
    }

    // Calculates the total warmth of a clothing combination
    private static int getTotalWarmth(
            ArrayList<OutfitDatabase.ClothingItem> clothing) {

        int totalWarmth = 0;

        for (OutfitDatabase.ClothingItem item : clothing) {
            totalWarmth += item.getWarmth();
        }

        return totalWarmth;
    }
}
