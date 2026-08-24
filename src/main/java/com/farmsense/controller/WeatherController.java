package com.farmsense.controller;

// ─────────────────────────────────────────────────────────────
//  WeatherController.java — Weather Data Endpoint
//
//  GET /weather?lat=...&lon=...  — weather by coordinates
//  GET /weather?city=...         — weather by city name
//
//  PUBLIC endpoint (no JWT needed).
//
//  @RequestParam — reads query parameters from the URL
//    e.g., /weather?city=Delhi → city = "Delhi"
//    required = false means the parameter is optional
// ─────────────────────────────────────────────────────────────

import com.farmsense.service.WeatherService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    /**
     * GET /weather — get current weather data.
     *
     * Query parameters (pick one):
     *   - lat & lon (coordinates)
     *   - city (city name)
     */
    @GetMapping
    public ResponseEntity<?> getWeather(
            @RequestParam(required = false) String lat,
            @RequestParam(required = false) String lon,
            @RequestParam(required = false) String city) {

        // Check if API key is configured
        if (!weatherService.isConfigured()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "Weather API key not configured"));
        }

        try {
            Map<String, Object> weather;

            if (lat != null && lon != null) {
                // Search by coordinates
                weather = weatherService.getByCoordinates(lat, lon);
            } else if (city != null) {
                // Search by city name
                weather = weatherService.getByCity(city);
            } else {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "lat/lon or city required"));
            }

            return ResponseEntity.ok(weather);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
