// 43-WeatherApiClient.java
// Author: Furkan Yavuz Genç
// Description: A weather application that retrieves current weather data using an API.

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Scanner;

public class WeatherApiClient {

    private static final Scanner scanner = new Scanner(System.in);

    private static final String API_KEY =
            System.getenv("OPENWEATHER_API_KEY");

    private static final String GEOCODING_URL =
            "https://api.openweathermap.org/geo/1.0/direct";

    private static final String WEATHER_URL =
            "https://api.openweathermap.org/data/2.5/weather";

    private static final HttpClient httpClient =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

    public static void main(String[] args) {

        System.out.println("====================================");
        System.out.println("          WEATHER API CLIENT");
        System.out.println("====================================");

        if (API_KEY == null || API_KEY.isBlank()) {
            System.out.println("API key not found!");
            System.out.println(
                    "Please set the OPENWEATHER_API_KEY environment variable."
            );
            return;
        }

        boolean running = true;

        while (running) {

            System.out.println("\n========== MENU ==========");
            System.out.println("1. Check Weather");
            System.out.println("2. Exit");
            System.out.println("==========================");

            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    checkWeather();
                    break;

                case "2":
                    running = false;
                    System.out.println("Application closed.");
                    break;

                default:
                    System.out.println("Invalid option!");
            }
        }

        scanner.close();
    }

    // Get weather information for a city
    private static void checkWeather() {

        System.out.println("\n--- Check Weather ---");

        System.out.print("Enter city name: ");
        String city = scanner.nextLine().trim();

        if (city.isEmpty()) {
            System.out.println("City name cannot be empty.");
            return;
        }

        try {

            // First, find the geographic coordinates
            JsonObject location = getCoordinates(city);

            if (location == null) {
                System.out.println("City not found.");
                return;
            }

            double latitude = location.get("lat").getAsDouble();
            double longitude = location.get("lon").getAsDouble();

            String cityName = location.get("name").getAsString();

            String country = location.has("country")
                    ? location.get("country").getAsString()
                    : "";

            // Then, retrieve the current weather
            JsonObject weatherData =
                    getWeather(latitude, longitude);

            if (weatherData != null) {
                displayWeather(weatherData, cityName, country);
            }

        } catch (IOException e) {

            System.out.println("Network error: " + e.getMessage());

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println("Request was interrupted.");

        } catch (Exception e) {

            System.out.println("Unexpected error: " + e.getMessage());
        }
    }

    // Convert city name into geographic coordinates
    private static JsonObject getCoordinates(String city)
            throws IOException, InterruptedException {

        String encodedCity = URLEncoder.encode(
                city,
                StandardCharsets.UTF_8
        );

        String url = GEOCODING_URL
                + "?q=" + encodedCity
                + "&limit=1"
                + "&appid=" + API_KEY;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            handleApiError(response);
            return null;
        }

        JsonArray locations = JsonParser
                .parseString(response.body())
                .getAsJsonArray();

        if (locations.isEmpty()) {
            return null;
        }

        return locations.get(0).getAsJsonObject();
    }

    // Retrieve current weather using coordinates
    private static JsonObject getWeather(
            double latitude,
            double longitude)
            throws IOException, InterruptedException {

        String url = WEATHER_URL
                + "?lat=" + latitude
                + "&lon=" + longitude
                + "&appid=" + API_KEY
                + "&units=metric"
                + "&lang=tr";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            handleApiError(response);
            return null;
        }

        return JsonParser
                .parseString(response.body())
                .getAsJsonObject();
    }

    // Display weather information
    private static void displayWeather(
            JsonObject data,
            String cityName,
            String country) {

        JsonObject main = data.getAsJsonObject("main");

        JsonObject wind = data.getAsJsonObject("wind");

        JsonObject system = data.getAsJsonObject("sys");

        JsonObject weather = data
                .getAsJsonArray("weather")
                .get(0)
                .getAsJsonObject();

        double temperature = main.get("temp").getAsDouble();

        double feelsLike = main.get("feels_like").getAsDouble();

        int humidity = main.get("humidity").getAsInt();

        int pressure = main.get("pressure").getAsInt();

        double windSpeed = wind.get("speed").getAsDouble();

        String description =
                weather.get("description").getAsString();

        String countryCode = system.has("country")
                ? system.get("country").getAsString()
                : country;

        System.out.println("\n====================================");
        System.out.println("           WEATHER REPORT");
        System.out.println("====================================");

        System.out.println("City          : " + cityName);
        System.out.println("Country       : " + countryCode);
        System.out.println("Weather       : " + description);
        System.out.printf("Temperature   : %.1f °C%n", temperature);
        System.out.printf("Feels Like    : %.1f °C%n", feelsLike);
        System.out.println("Humidity      : " + humidity + "%");
        System.out.println("Pressure      : " + pressure + " hPa");
        System.out.printf("Wind Speed    : %.1f m/s%n", windSpeed);

        if (data.has("visibility")) {

            double visibility =
                    data.get("visibility").getAsDouble() / 1000.0;

            System.out.printf(
                    "Visibility    : %.1f km%n",
                    visibility
            );
        }

        if (data.has("clouds")) {

            int clouds = data.getAsJsonObject("clouds")
                    .get("all")
                    .getAsInt();

            System.out.println("Cloudiness    : " + clouds + "%");
        }

        System.out.println("====================================");
    }

    // Handle API error responses
    private static void handleApiError(
            HttpResponse<String> response) {

        System.out.println(
                "API request failed. HTTP status: "
                        + response.statusCode()
        );

        switch (response.statusCode()) {

            case 401:
                System.out.println(
                        "Invalid API key or API key is not activated."
                );
                break;

            case 404:
                System.out.println("Requested location was not found.");
                break;

            case 429:
                System.out.println("API request limit exceeded.");
                break;

            default:
                System.out.println(
                        "Please check your internet connection and try again."
                );
        }
    }
}