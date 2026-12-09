# Weather Tracking Tool (Java)

A simple console-based Java application that searches for a city and displays its current weather.

## Features
- Search by city name
- Current temperature and feels-like temperature
- Relative humidity
- Wind speed
- Weather condition description
- Search for multiple cities in one run

## Technology
- Java 17
- Maven
- Open-Meteo Geocoding API
- Open-Meteo Forecast API
- Jackson for JSON parsing

## Requirements
- JDK 17 or later
- Maven
- Internet connection

## Run the project
1. Extract the project folder.
2. Open a terminal in the `WeatherTrackingTool` folder.
3. Run:

   ```bash
   mvn compile
   mvn exec:java -Dexec.mainClass="com.codtech.weather.WeatherTrackingApp"
   ```

If the Maven exec command is not available in your setup, add the Maven Exec Plugin to `pom.xml`, or run the `WeatherTrackingApp` main class from an IDE after Maven has downloaded dependencies.

## API information
This project uses Open-Meteo:
- Geocoding: https://geocoding-api.open-meteo.com/v1/search
- Forecast: https://api.open-meteo.com/v1/forecast

No API key is required for the free non-commercial API. Please review Open-Meteo's current terms and attribution requirements before public or commercial use:
https://open-meteo.com/en/terms

## Note
This is a console application and does not require a database. Weather data is fetched live when a city is searched.
