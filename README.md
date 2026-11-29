# Weather Outfit Advisor

A Java 25 command-line application that retrieves current weather for a U.S. city and recommends an outfit using configurable clothing and weather rules.

## The Problem

Figuring out what to wear when you havent been outside, and don't know what the weather is like. I wanted an application that could tell me, in a very short amount of time, a general idea for an outfit based on customizable preferences I decide.

## How It Works

1. The user enters a U.S. city and state in the terminal.
2. `Main.java` validates the input and asks `WeatherAPI.java` to retrieve current conditions from OpenWeatherMap.
3. `WeatherAPI.java` parses the API response and stores the city, temperature, feels-like temperature, humidity, and condition description in a `WeatherData` object.
4. `OutfitDatabase.java` uses Gson to load clothing, temperature ranges, and weather rules from `data/clothingRules.json`.
5. `OutfitRecommender.java` compares the weather with those rules, evaluates clothing combinations, and returns the recommended upper-body clothing, lower-body clothing, and any weather accessories.
6. `Main.java` displays the weather summary and recommended outfit in the terminal.

### System Diagram

![Weather Outfit Advisor system architecture](docs/system-architecture.svg)

### Main Components

| File                      | Responsibility                                                                                   |
| ------------------------- | ------------------------------------------------------------------------------------------------ |
| `Main.java`               | Handles terminal input, coordinates the program, and displays results.                           |
| `WeatherAPI.java`         | Calls the OpenWeatherMap current-weather endpoint and parses its JSON response.                  |
| `WeatherData.java`        | Stores the weather information used by the recommender.                                          |
| `OutfitDatabase.java`     | Loads clothing and recommendation rules from the local JSON file using Gson.                     |
| `OutfitRecommender.java`  | Selects clothing combinations based on temperature, weather rules, warmth, layers, and priority. |
| `data/clothingRules.json` | Stores the temperature ranges, weather rules, clothing options, and their properties.            |

## Customize Your Clothing Rules

The project includes `data/clothingRules.json` as a **working example configuration**. You can run the program with it as-is, but you should customize it to match your own wardrobe and how you personally judge comfortable clothing. You do not need to create a new file: edit the included JSON file and keep its filename and location the same.

The JSON file has three main sections: `temperatureRules`, `weatherRules`, and `clothing`. The Java program reads the file automatically each time it runs.

### 1. Temperature Rules

Each entry in `temperatureRules` defines the minimum clothing warmth needed for a temperature range. The recommender uses the **feels-like temperature in Fahrenheit**, not the regular temperature.

| Field            | Meaning                                                          |
| ---------------- | ---------------------------------------------------------------- |
| `minTemp`        | Lowest temperature in the range.                                 |
| `maxTemp`        | Highest whole-degree temperature in the range.                   |
| `minUpperWarmth` | Minimum combined warmth score required from upper-body clothing. |
| `minLowerWarmth` | Minimum combined warmth score required from lower-body clothing. |

For example:

```json
{
  "minTemp": 41,
  "maxTemp": 50,
  "minUpperWarmth": 3,
  "minLowerWarmth": 2
}
```

This means that when the feels-like temperature is in the 41–50°F range, the selected upper-body clothing should have a combined warmth score of at least 3, and the lower-body clothing should have a combined score of at least 2.

Keep the temperature ranges in ascending order and make sure they cover the temperatures you expect to encounter without gaps or overlaps. The provided configuration is a starting point that you can adjust to your preferences.

### 2. Weather Rules

Each entry in `weatherRules` describes an additional rule that applies when a word in the weather condition description matches `condition`.

| Field                   | Meaning                                                                                                                             |
| ----------------------- | ----------------------------------------------------------------------------------------------------------------------------------- |
| `condition`             | Text to look for in the weather description, such as `rain` or `snow`. Matching is based on the description returned by the API.    |
| `upperRainProtection`   | Set to `true` when this condition should require one rain-protection upper-body item, such as a rain jacket. Otherwise use `false`. |
| `additionalUpperWarmth` | Extra warmth added to the temperature rule's upper-body requirement.                                                                |
| `accessories`           | Accessories added to the recommendation when this weather rule matches.                                                             |

For example, the included rain rule requires a rain-protection item and adds an umbrella. The snow rule adds one point to the upper-body warmth requirement and adds gloves and a winter hat.

**Important:** The current version checks the weather description as text. It does not measure wind speed or precipitation amounts. A `wind` rule only matches when the returned description actually contains the word `wind`; it does not activate just because the measured wind speed is high.

### 3. Clothing Items

Each entry in `clothing` represents an item that the recommender can choose.

| Field            | Meaning                                                                                                                                                                                  |
| ---------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `name`           | Name displayed in the recommended outfit.                                                                                                                                                |
| `category`       | Must be `upper` or `lower`.                                                                                                                                                              |
| `layers`         | Number of clothing layers represented by the item. Lower total layer counts are preferred after warmth has been considered.                                                              |
| `warmth`         | The item's warmth score, on your own relative scale. The scores are added together when evaluating an outfit.                                                                            |
| `priority`       | Tie-breaker preference. A lower number is preferred, but priority is considered only after warmth, total layers, and item count.                                                         |
| `rainProtection` | Set to `true` for an item reserved for conditions that require rain protection. It is excluded when rain protection is not needed and required when a matching weather rule requests it. |
| `baseLayer`      | Marks an item that can serve as the base garment for its category. The algorithm requires exactly one base-layer item in the upper selection and exactly one in the lower selection.     |

The warmth score is **not a real-world measurement**. It is a scale you define consistently for your wardrobe. In the included example, a T-shirt has warmth 1, a crewneck 2, a hoodie 3, and a winter coat 4. You can use different scores, but items that feel warmer to you should generally receive higher scores.

For example, if an upper-body outfit contains a T-shirt with warmth 1 and a hoodie with warmth 3, its total upper warmth is 4. If the temperature rule requires at least 3, that combination meets the requirement. The lower-body score is calculated separately.

Use `baseLayer: true` for items that can be the single starting garment in that category, such as a T-shirt or crewneck for the upper body, or shorts or pants for the lower body. Set it to `false` for additional layers such as hoodies, coats, or rain jackets. Make sure each category has at least one usable base-layer option.

Use `rainProtection: true` only for items that should be selected specifically when rain protection is required. In the example, the rain jacket is `true`, while the winter coat is `false`. This flag does not simply mean that an item is water-resistant.

### How the Outfit Is Selected

The recommender tests different combinations of the clothing items in each category. It evaluates them in this order:

1. **Meet the warmth requirement.** The combined warmth score should be at least the required score from the temperature rule, plus any additional upper warmth from matching weather rules.
2. **Avoid unnecessary warmth.** When multiple combinations meet the requirement, the recommender prefers the one with the least excess warmth. If none meets the requirement, it chooses the combination with the most available warmth and displays a warning.
3. **Prefer fewer layers.** If the warmth scores are tied, it prefers the lower total `layers` value.
4. **Prefer fewer items.** If still tied, it prefers the combination containing fewer clothing items.
5. **Use priority as the final tie-breaker.** If the combinations are still tied, it prefers the lower sum of their `priority` values.

This means `priority` does not override warmth. For example, an outfit that meets the warmth requirement more closely can be selected over an item with a better priority number. Priority only settles a close tie after the earlier comparisons.

### Before Running the Project

- [ ] Edit the temperature ranges and warmth requirements to match your preferences.
- [ ] Update the weather conditions, extra warmth, rain-protection requirements, and accessories you want.
- [ ] Replace or add clothing items to match your own wardrobe, using the same field names and data types.
- [ ] Check that every clothing item has a valid category (`upper` or `lower`) and that each category has at least one `baseLayer: true` option.
- [ ] Keep the JSON syntax valid: use double quotes around names and text, commas between entries, and `true` / `false` without quotation marks.

You can add as many clothing items and rules as you need, as long as you preserve the JSON structure and required fields. If you change the structure or field names, the Java classes that load the file may also need to be changed.

After changing values in `clothingRules.json`, save the file and run the program again. You do **not** need to recompile the Java files for JSON-only changes.

## Tech Stack

- **Language:** Java 25. The project uses `IO.readln` / `IO.println` and an instance `main()` method, so JDK 25 is required. Install it from the [JDK 25 downloads page](https://www.oracle.com/java/technologies/downloads/#java25).
- **Library:** [Gson 2.15.0](https://github.com/google/gson) for reading the clothing-rules JSON file. The JAR is included in `lib/`, so it does not need to be downloaded separately.
- **External API:** [OpenWeatherMap Current Weather API](https://openweathermap.org/api/current) for live weather data.
- **Java standard library:** `java.net.http.HttpClient`, `URI`, `URLEncoder`, and file I/O for requests and local data loading.
- **Data storage:** `data/clothingRules.json`, a local JSON configuration file. The project does not use a database server.
- **Version control:** [Git](https://git-scm.com/downloads) and GitHub.

## Setup and Run

The commands below compile and run the project directly from a terminal. No IDE, Maven, or Gradle is required.

### Requirements

1. **JDK 25** (not just a JRE). Check that both commands work:
   ```bash
   java -version
   javac -version
   ```
   Both should report version 25. The project uses Java 25's `IO` class and instance `main()` support.
2. **Git**, to clone the repository.
3. **An OpenWeatherMap API key.** Create or use an OpenWeatherMap account and obtain an API key from the [OpenWeatherMap API page](https://openweathermap.org/api). The key is read from an environment variable and should not be committed to GitHub.

### 1. Clone the repository

```bash
git clone https://github.com/StevenRosner/CS193-Final-Project.git
cd CS193-Final-Project
```

Run the remaining commands from the project root directory. The application reads the rules file using the relative path `data/clothingRules.json`.

### 2. Set your API key

Choose the command for your terminal. Replace `YOUR_API_KEY` with your own key.

**macOS / Linux (Bash or Zsh):**

```bash
export OPENWEATHER_API_KEY="YOUR_API_KEY"
```

**Windows PowerShell:**

```powershell
$env:OPENWEATHER_API_KEY = "YOUR_API_KEY"
```

This sets the variable for the current terminal session. Set it again in a new terminal session before running the program.

### 3. Compile the Java files

The Gson JAR is already included in `lib/`. Compile the source files into the `bin/` directory.

**macOS / Linux:**

```bash
mkdir -p bin
javac -cp "lib/gson-2.15.0.jar" -d bin \
  src/main/java/Main.java \
  src/main/java/WeatherAPI.java \
  src/main/java/WeatherData.java \
  src/main/java/OutfitDatabase.java \
  src/main/java/OutfitRecommender.java
```

**Windows PowerShell:**

```powershell
New-Item -ItemType Directory -Force bin | Out-Null
javac -cp "lib\gson-2.15.0.jar" -d bin `
  src\main\java\Main.java `
  src\main\java\WeatherAPI.java `
  src\main\java\WeatherData.java `
  src\main\java\OutfitDatabase.java `
  src\main\java\OutfitRecommender.java
```

### 4. Run the application

**macOS / Linux:**

```bash
java -cp "bin:lib/gson-2.15.0.jar" main.java.Main
```

**Windows PowerShell:**

```powershell
java -cp "bin;lib\gson-2.15.0.jar" main.java.Main
```

When prompted, enter a U.S. city and state using the format `City, ST`, such as `Boston, MA`.

### Example Run

The values below are an example to show the program's format. Live weather values and recommendations will vary with the location and current conditions.

```text
==============================
    WEATHER OUTFIT ADVISOR
==============================
Enter your city and state (City, ST):
Boston, MA

Fetching weather data...

====== CURRENT WEATHER =======
Location: Boston
Temperature: 43.0°F
Feels Like: 43.0°F
Humidity: 55%
Conditions: overcast clouds
==============================

========== RECOMMENDED OUTFIT ==========
- Upper: T-shirt
- Upper: Hoodie
- Lower: Pants
========================================
```

## Roadmap

- [x] Retrieve current weather for a user-entered U.S. location.
- [x] Display the current temperature, feels-like temperature, humidity, and condition description.
- [x] Load clothing, temperature, and weather rules from a local JSON file using Gson.
- [x] Recommend upper-body and lower-body clothing based on feels-like temperature and configured weather rules.
- [x] Compare clothing combinations to meet warmth requirements while avoiding unnecessary warmth and layers.
- [x] Add accessories defined by matching weather rules.
- [x] Validate location input and handle common API and local JSON loading errors.
- [ ] Add the planned scheduling feature (details to be finalized).

## Demo

<!-- Replace the placeholder below with the URL to your recorded video walkthrough before submitting. -->

[Watch the video walkthrough](PASTE_VIDEO_LINK_HERE)

## Notes and Current Limitations

- The current MVP retrieves **current weather**, not a multi-day forecast. The scheduling feature is not implemented yet.
- Weather rules are currently matched against the API's text description. The program does not currently use numerical wind speed or measured precipitation amounts, even though the JSON file contains a configurable `wind` condition rule.
- The API key must be available as `OPENWEATHER_API_KEY` each time a new terminal session is opened.
