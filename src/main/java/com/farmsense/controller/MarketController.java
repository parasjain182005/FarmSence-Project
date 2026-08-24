package com.farmsense.controller;

import com.farmsense.dto.MarketRequest;
import com.farmsense.service.GroqAiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/market")
public class MarketController {

    private final GroqAiService groqAiService;

    public MarketController(GroqAiService groqAiService) {
        this.groqAiService = groqAiService;
    }

    /** POST /market — uses MarketRequest DTO */
    @PostMapping
    public ResponseEntity<?> getMarketInsights(@RequestBody MarketRequest request) {

        if (request.getCrop() == null || request.getCrop().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "`crop` is required"));
        }

        String hindi = "hi".equals(request.getLang())
                ? " Please respond entirely in Hindi (Devanagari script)." : "";

        String prompt = String.format(
            "You are an agricultural market analyst specializing in Indian commodity markets.\n"
            + "Provide a focused 150-200 word market briefing for %s covering:\n"
            + "1. Current typical MSP or mandi price range in INR per quintal\n"
            + "2. Key market demand & supply factors right now\n"
            + "3. Best time/season to sell for maximum price\n"
            + "4. One practical tip to get a better price\nBe factual, concise, and practical.%s",
            request.getCrop().trim(), hindi);

        String insights = groqAiService.chat(prompt, 0.5, 512);
        return ResponseEntity.ok(Map.of("insights", insights, "crop", request.getCrop()));
    }
}
