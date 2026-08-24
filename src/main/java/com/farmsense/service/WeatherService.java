package com.farmsense.service;

// ─────────────────────────────────────────────────────────────
//  WeatherService.java — OpenWeatherMap API Client
//
//  Calls the OpenWeatherMap API to get current weather data.
//  Supports two modes:
//    1. By coordinates: lat & lon
//    2. By city name
//
//  In Node.js, this was routes/weather.js using fetch()
//  Here we use RestTemplate.
// ─────────────────────────────────────────────────────────────

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class WeatherService {

    @Value("${openweather.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Get weather data by latitude and longitude.
     *
     * @return a Map with weather data (city, temp, humidity, etc.)
     */
    public Map<String, Object> getByCoordinates(String lat, String lon) {
        String url = String.format(
            "https://api.openweathermap.org/data/2.5/weather?lat=%s&lon=%s&appid=%s&units=metric",
            lat, lon, apiKey
        );
        return fetchWeather(url);
    }

    /**
     * Get weather data by city name.
     */
    public Map<String, Object> getByCity(String city) {
        String url = String.format(
            "https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric",
            city, apiKey
        );
        return fetchWeather(url);
    }

    /**
     * Check if the API key is configured.
     */
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isEmpty() && !apiKey.startsWith("YOUR_");
    }

    // ── Private Helper ──────────────────────────────────────

    /**
     * Fetch weather from OpenWeatherMap and transform the response.
     * Equivalent to the fetch() + response mapping in weather.js
     */
    private Map<String, Object> fetchWeather(String url) {
        try {
            // Call the weather API
            String response = restTemplate.getForObject(url, String.class);

            // Parse the JSON response
            JsonNode d = objectMapper.readTree(response);

            // Build our clean response (same structure as Node.js version)
            Map<String, Object> result = new HashMap<>();
            result.put("city", d.path("name").asText());
            result.put("country", d.path("sys").path("country").asText(null));
            result.put("temp", d.path("main").path("temp").asDouble());
            result.put("feels_like", d.path("main").path("feels_like").asDouble());
            result.put("humidity", d.path("main").path("humidity").asInt());
            result.put("pressure", d.path("main").path("pressure").asInt());
            result.put("wind_speed", d.path("wind").path("speed").asDouble());
            result.put("wind_deg", d.path("wind").path("deg").asInt());
            result.put("rain_1h", d.path("rain").path("1h").asDouble(0));
            result.put("visibility", d.path("visibility").asInt());
            result.put("uv", null);

            // Get weather description and icon
            JsonNode weather = d.path("weather");
            if (weather.isArray() && weather.size() > 0) {
                result.put("description", weather.get(0).path("description").asText());
                result.put("icon", weather.get(0).path("icon").asText());
            }

            return result;

        } catch (Exception e) {
            throw new RuntimeException("Weather fetch failed: " + e.getMessage());
        }
    }
}
