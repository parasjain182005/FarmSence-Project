package com.farmsense.controller;

import com.farmsense.dto.YieldRequest;
import com.farmsense.service.GroqAiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/yield")
public class YieldController {

    private final GroqAiService groqAiService;

    public YieldController(GroqAiService groqAiService) {
        this.groqAiService = groqAiService;
    }

    /** POST /yield/predict — uses YieldRequest DTO */
    @PostMapping("/predict")
    public ResponseEntity<?> predict(@RequestBody YieldRequest request) {

        if (request.getCrop() == null || request.getArea() == null
                || request.getCrop().isEmpty() || request.getArea().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "crop and area required"));
        }

        String soilType = request.getSoilType() != null ? request.getSoilType() : "loamy";
        String irrigation = request.getIrrigationType() != null ? request.getIrrigationType() : "canal";
        String season = request.getSeason() != null ? request.getSeason() : "Kharif";
        String state = request.getState() != null ? request.getState() : "India";
        String hindi = "hi".equals(request.getLang()) ? "\nPlease respond entirely in Hindi (Devanagari script)." : "";

        String prompt = String.format(
            "You are an expert agricultural data scientist. Predict yield for:\n"
            + "- Crop: %s\n- Area: %s acres\n- Soil Type: %s\n- Irrigation: %s\n- Season: %s\n- State: %s\n\n"
            + "Provide: 1) Predicted yield without FarmSense (t/ha), 2) Predicted yield WITH FarmSense optimization (t/ha), "
            + "3) Estimated revenue at current MSP (₹), 4) Top 3 risk factors, "
            + "5) Top 3 optimization tips. Format as concise bullet points.%s",
            request.getCrop(), request.getArea(), soilType, irrigation, season, state, hindi);

        String prediction = groqAiService.chat(prompt, 0.3, 1024);
        return ResponseEntity.ok(Map.of("prediction", prediction));
    }
}
