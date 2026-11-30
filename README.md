# Weather Outfit Advisor

A Java 25 command-line application that checks the current weather for a U.S. city and recommends an outfit using clothing rules you can customize.

## The Problem

When I haven't been outside, I don't always know what the weather feels like or what would be comfortable to wear. I built this project to give me a quick outfit suggestion based on the current weather and clothing preferences I can adjust myself.

## How It Works

1. The user enters a U.S. city and state in the terminal.
2. `Main.java` sends the location to `WeatherAPI.java`, which requests current conditions from OpenWeatherMap.
3. `WeatherAPI.java` reads the temperature, feels-like temperature, humidity, and condition description, then stores them in a `WeatherData` object.
4. `OutfitDatabase.java` loads the clothing options and recommendation rules from `data/clothingRules.json` using Gson.
5. `OutfitRecommender.java` compares the weather with those rules and chooses an outfit based on warmth, layers, and priority. It can also add weather-related accessories.
6. `Main.java` displays the weather and recommended outfit. The user can also schedule one more weather check for a chosen time. At that time, the program retrieves the weather again, generates another outfit, and reports whether the recommendation changed.

![Weather Outfit Advisor system diagram](docs/system-architecture-preview.png)

### Main Components

| File                      | Responsibility                                                                                   |
| ------------------------- | ------------------------------------------------------------------------------------------------ |
| `Main.java`               | Gets the user's location, displays the recommendation, and handles the optional scheduled check. |
| `WeatherAPI.java`         | Calls the OpenWeatherMap Current Weather API and parses its response.                            |
| `WeatherData.java`        | Stores the weather information used by the recommender.                                          |
| `OutfitDatabase.java`     | Loads clothing and recommendation rules from the JSON file using Gson.                           |
| `OutfitRecommender.java`  | Selects clothing combinations based on temperature, weather rules, warmth, layers, and priority. |
| `data/clothingRules.json` | Stores temperature ranges, weather rules, clothing options, and their properties.                |

## Customize Your Clothing Rules

The project includes `data/clothingRules.json` as a working example. You can run the program with it as-is, but you should edit it to match your own wardrobe and clothing preferences. Keep the same file name and location. The program loads the file each time it starts, so you do not need to recompile Java after changing the JSON.

The JSON file has three sections: `temperatureRules`, `weatherRules`, and `clothing`.

### Temperature Rules

Each `temperatureRules` entry sets the minimum warmth needed for a temperature range. The recommender uses the **feels-like temperature in Fahrenheit**.

| Field            | Meaning                                                |
| ---------------- | ------------------------------------------------------ |
| `minTemp`        | Lowest temperature in the range.                       |
| `maxTemp`        | Highest whole-degree temperature in the range.         |
| `minUpperWarmth` | Minimum combined warmth score for upper-body clothing. |
| `minLowerWarmth` | Minimum combined warmth score for lower-body clothing. |

For example, a rule with `minTemp: 41`, `maxTemp: 50`, `minUpperWarmth: 3`, and `minLowerWarmth: 2` means that when the feels-like temperature is between 41°F and 50°F, the outfit should provide at least 3 upper-body warmth points and 2 lower-body warmth points. Keep the temperature ranges in order and make sure they cover the temperatures you want to support without gaps or overlaps.

### Weather Rules

Each `weatherRules` entry adds a rule when its `condition` text appears in the weather description returned by the API.

| Field                   | Meaning                                                                     |
| ----------------------- | --------------------------------------------------------------------------- |
| `condition`             | Text to look for, such as `rain` or `snow`.                                 |
| `upperRainProtection`   | Set to `true` if this condition requires a rain-protection upper-body item. |
| `additionalUpperWarmth` | Extra warmth added to the upper-body requirement.                           |
| `accessories`           | Accessories to add when the condition matches.                              |

For example, the included rain rule requires a rain-protection item and adds an umbrella. The snow rule adds warmth and accessories.

### Clothing Items

Each entry in `clothing` represents an item the recommender can choose.

| Field            | Meaning                                                                         |
| ---------------- | ------------------------------------------------------------------------------- |
| `name`           | Name displayed in the recommendation.                                           |
| `category`       | Must be `upper` or `lower`.                                                     |
| `layers`         | Number of clothing layers represented by the item.                              |
| `warmth`         | Relative warmth score assigned by you.                                          |
| `priority`       | Final preference used to break ties; lower numbers are preferred.               |
| `rainProtection` | Set to `true` for an item reserved for conditions that require rain protection. |
| `baseLayer`      | Marks an item that can be the starting garment for its category.                |

Warmth scores are not real-world measurements. They are a scale you set for your own clothes. In the included example, a T-shirt has warmth 1, a crewneck 2, a hoodie 3, and a winter coat 4. The recommender adds the scores together. For example, a T-shirt plus a hoodie has an upper-body warmth score of 4.

Set `baseLayer` to `true` for items that can be worn as the starting layer, such as a T-shirt or crewneck. Set it to `false` for additional layers such as hoodies and coats. The current algorithm requires exactly one base-layer item in each category, so make sure both `upper` and `lower` have at least one suitable base-layer option.

Use `rainProtection: true` only for clothing that should be selected when a matching weather rule requires rain protection. In the included example, the rain jacket is `true`, while the winter coat is `false`. This field does not simply mean that an item is water-resistant.

### How the Outfit Is Selected

The recommender compares possible clothing combinations in this order:

1. Meet the required warmth score.
2. If multiple combinations meet it, choose the one with the least extra warmth. If none meet it, choose the warmest available combination and display a warning.
3. Prefer fewer total layers.
4. Prefer fewer clothing items.
5. If there is still a tie, prefer the lower total priority value.

Priority does not override warmth. It is only used as the final tie-breaker after warmth, layers, and item count have been considered.

Weather conditions are matched against the API's text description. The current project does not use numerical wind speed or measured precipitation amounts. For example, a `wind` rule only matches when the returned description contains the word `wind`.

## Tech Stack

- **Language:** Java 25. The project uses `IO.readln`, `IO.println`, and an instance `main()` method, so JDK 25 is required. See the [JDK 25 downloads page](https://www.oracle.com/java/technologies/downloads/#java25).
- **Library:** [Gson 2.15.0](https://github.com/google/gson) for loading the clothing-rules JSON file. The JAR is included in `lib/`.
- **External API:** [OpenWeatherMap Current Weather API](https://openweathermap.org/api/current) for current weather data.
- **Java standard library:** `HttpClient` for API requests, file I/O for the JSON file, and `java.time` plus `Thread.sleep()` for the scheduled check.
- **Data storage:** `data/clothingRules.json`, a local configuration file. The project does not use a database server.
- **Version control:** Git and GitHub.

## Setup and Run

These steps run the project from a terminal. No IDE, Maven, or Gradle is required.

### Requirements

1. **JDK 25** (not just a JRE). Check that both commands work and report version 25:
   ```bash
   java -version
   javac -version
   ```
2. **Git**, to clone the repository.
3. **An OpenWeatherMap API key**, which you will create using the steps below.

### Get an OpenWeatherMap API Key

1. Go to the [OpenWeatherMap API page](https://openweathermap.org/api) and create an account, or use the [sign-up page](https://home.openweathermap.org/users/sign_up).
2. Verify your email address.
3. Sign in and open the **API keys** section of your account dashboard.
4. Copy the default key or create a new one.
5. Keep the key private. A new key may take some time to activate before API requests work.

Do not put your key directly in the Java source code or commit it to GitHub. The next step sets it as an environment variable.

### 1. Clone the Repository

```bash
git clone https://github.com/StevenRosner/CS193-Final-Project.git
cd CS193-Final-Project
```

Run the remaining commands from the project root. The program loads `data/clothingRules.json` using a relative path.

### 2. Set Your API Key

Replace `YOUR_API_KEY` with the key from your OpenWeatherMap account.

**Ubuntu / WSL / macOS / Linux:**

```bash
export OPENWEATHER_API_KEY="YOUR_API_KEY"
```

**Windows PowerShell:**

```powershell
$env:OPENWEATHER_API_KEY = "YOUR_API_KEY"
```

This sets the variable for the current terminal session. Set it again whenever you open a new terminal.

### 3. Compile the Java Files

The Gson JAR is included in `lib/`. These commands compile the source files into `bin/`.

**Ubuntu / WSL / macOS / Linux:**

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

### 4. Run the Application

**Ubuntu / WSL / macOS / Linux:**

```bash
java -cp "bin:lib/gson-2.15.0.jar" main.java.Main
```

**Windows PowerShell:**

```powershell
java -cp "bin;lib\gson-2.15.0.jar" main.java.Main
```

Enter a U.S. city and state in the format `City, ST`, such as `Boston, MA`.

### Example Run

The values below are an example. Weather readings and outfit recommendations will vary with the location and current conditions.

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

Schedule another weather check? (y/n): y
Enter the time for the weather check (HH:mm, 24-hour format): 15:30

Weather check scheduled for Nov 29 at 3:30 PM
Keep the application running.
Press Ctrl+C to stop.

[At the scheduled time]
Scheduled weather check starting...
No outfit changes detected.
```

## Roadmap

- [x] Retrieve current weather for a user-entered U.S. location.
- [x] Display temperature, feels-like temperature, humidity, and condition description.
- [x] Load clothing, temperature, and weather rules from a local JSON file using Gson.
- [x] Let users customize clothing items and recommendation rules.
- [x] Recommend upper-body and lower-body clothing based on feels-like temperature and weather conditions.
- [x] Compare clothing combinations to avoid unnecessary warmth and layers.
- [x] Add accessories defined by matching weather rules.
- [x] Validate location input and handle common API and JSON loading errors.
- [x] Let users schedule one additional weather check at a chosen time and compare the new outfit with the original recommendation.
- [ ] Make the program run off average daily temperature, not just current temperature.

## Demo

[Watch the video walkthrough](https://drive.google.com/file/d/1ufz-oo3hVaRc69KHTd2i9MKC0RFaeLKL/view?usp=sharing)

## Notes and Limitations

- The program retrieves **current weather**, not a multi-day forecast.
- The scheduled check runs once at the time entered by the user. If that time has already passed for the day, it is scheduled for the next day.
- The application must remain open and the computer must stay awake until the scheduled check. It does not run as a background service or send notifications after the program closes.
- Weather rules are matched against the API's text description, not numerical wind speed or precipitation amounts.
- The API key must be set as `OPENWEATHER_API_KEY` in each new terminal session.

## Author

[StevenRosner on GitHub](https://github.com/StevenRosner)
