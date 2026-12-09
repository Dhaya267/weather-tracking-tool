package com.codtech.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class WeatherTrackingApp {
    private static final String GEOCODING_URL =
            "https://geocoding-api.open-meteo.com/v1/search";
    private static final String FORECAST_URL =
            "https://api.open-meteo.com/v1/forecast";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public static void main(String[] args) {
        new WeatherTrackingApp().start();
    }

    private void start() {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("==================================");
            System.out.println("       WEATHER TRACKING TOOL");
            System.out.println("==================================");

            boolean continueSearch = true;
            while (continueSearch) {
                System.out.print("\nEnter city name: ");
                String city = scanner.nextLine().trim();

                if (city.isEmpty()) {
                    System.out.println("Please enter a city name.");
                } else {
                    try {
                        showWeather(city);
                    } catch (IOException e) {
                        System.out.println("Unable to retrieve weather data: " + e.getMessage());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        System.out.println("Request was interrupted. Please try again.");
                    }
                }

                System.out.print("\nSearch another city? (yes/no): ");
                continueSearch = scanner.nextLine().trim().equalsIgnoreCase("yes");
            }

            System.out.println("\nThank you for using Weather Tracking Tool!");
        }
    }

    private void showWeather(String city) throws IOException, InterruptedException {
        JsonNode location = findLocation(city);

        if (location == null) {
            System.out.println("City not found. Check the spelling and try again.");
            return;
        }

        double latitude = location.path("latitude").asDouble();
        double longitude = location.path("longitude").asDouble();
        String cityName = location.path("name").asText(city);
        String country = location.path("country").asText("");

        String url = FORECAST_URL
                + "?latitude=" + latitude
                + "&longitude=" + longitude
                + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m"
                + "&temperature_unit=celsius"
                + "&wind_speed_unit=kmh"
                + "&timezone=auto";

        JsonNode root = getJson(url);
        JsonNode current = root.path("current");
        JsonNode units = root.path("current_units");

        if (current.isMissingNode() || current.isEmpty()) {
            System.out.println("Weather information is currently unavailable.");
            return;
        }

        int weatherCode = current.path("weather_code").asInt(-1);

        System.out.println("\n----------- CURRENT WEATHER -----------");
        System.out.println("Location       : " + cityName
                + (country.isBlank() ? "" : ", " + country));
        System.out.println("Date and time  : " + current.path("time").asText("N/A"));
        System.out.printf("Temperature    : %.1f %s%n",
                current.path("temperature_2m").asDouble(),
                units.path("temperature_2m").asText("°C"));
        System.out.printf("Feels like     : %.1f %s%n",
                current.path("apparent_temperature").asDouble(),
                units.path("apparent_temperature").asText("°C"));
        System.out.printf("Humidity       : %.0f %s%n",
                current.path("relative_humidity_2m").asDouble(),
                units.path("relative_humidity_2m").asText("%"));
        System.out.printf("Wind speed     : %.1f %s%n",
                current.path("wind_speed_10m").asDouble(),
                units.path("wind_speed_10m").asText("km/h"));
        System.out.println("Condition      : " + describeWeatherCode(weatherCode));
        System.out.println("---------------------------------------");
    }

    private JsonNode findLocation(String city) throws IOException, InterruptedException {
        String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8);
        String url = GEOCODING_URL + "?name=" + encodedCity
                + "&count=1&language=en&format=json";

        JsonNode root = getJson(url);
        JsonNode results = root.path("results");

        if (!results.isArray() || results.isEmpty()) {
            return null;
        }
        return results.get(0);
    }

    private JsonNode getJson(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Weather service returned HTTP " + response.statusCode());
        }
        return mapper.readTree(response.body());
    }

    private String describeWeatherCode(int code) {
        return switch (code) {
            case 0 -> "Clear sky";
            case 1 -> "Mainly clear";
            case 2 -> "Partly cloudy";
            case 3 -> "Overcast";
            case 45, 48 -> "Fog";
            case 51, 53, 55 -> "Drizzle";
            case 56, 57 -> "Freezing drizzle";
            case 61, 63, 65 -> "Rain";
            case 66, 67 -> "Freezing rain";
            case 71, 73, 75, 77 -> "Snow";
            case 80, 81, 82 -> "Rain showers";
            case 85, 86 -> "Snow showers";
            case 95 -> "Thunderstorm";
            case 96, 99 -> "Thunderstorm with hail";
            default -> "Unknown weather condition";
        };
    }
}
