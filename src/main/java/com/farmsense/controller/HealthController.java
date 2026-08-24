package com.farmsense.controller;

// ─────────────────────────────────────────────────────────────
//  HealthController.java — Health Check Endpoint
//
//  GET /health — returns the server status and whether Groq API
//  is configured. This is a PUBLIC endpoint (no JWT needed).
//
//  This is equivalent to routes/health.js
// ─────────────────────────────────────────────────────────────

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/health")
public class HealthController {

    // Read the Groq API key from application.properties
    @Value("${groq.api.key}")
    private String groqApiKey;

    /**
     * GET /health — health check endpoint.
     * Returns server status and whether the AI key is configured.
     */
    @GetMapping
    public ResponseEntity<?> health() {

        boolean keyConfigured = groqApiKey != null
                && !groqApiKey.isEmpty()
                && !groqApiKey.startsWith("YOUR_");

        Map<String, Object> response = new HashMap<>();
        response.put("status", "ok");
        response.put("service", "FarmSense Backend (Spring Boot)");
        response.put("timestamp", Instant.now().toString());
        response.put("provider", "Groq (llama-3.3-70b-versatile)");
        response.put("groqReady", keyConfigured);
        response.put("message", keyConfigured
                ? "All systems operational"
                : "Backend running but GROQ_API_KEY is not set — get a free key at https://console.groq.com/keys");

        return ResponseEntity.ok(response);
    }
}
