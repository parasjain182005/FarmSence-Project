package com.farmsense.controller;

import com.farmsense.dto.SoilRequest;
import com.farmsense.service.GroqAiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/soil")
public class SoilController {

    private final GroqAiService groqAiService;

    public SoilController(GroqAiService groqAiService) {
        this.groqAiService = groqAiService;
    }

    /** POST /soil/analyze — uses SoilRequest DTO */
    @PostMapping("/analyze")
    public ResponseEntity<?> analyze(@RequestBody SoilRequest request) {

        if (request.getNitrogen() == null || request.getPhosphorus() == null || request.getPotassium() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "N, P, K values required"));
        }

        String crop = request.getCrop() != null ? request.getCrop() : "general farming";
        String hindi = "hi".equals(request.getLang()) ? "\nPlease respond entirely in Hindi (Devanagari script)." : "";

        String prompt = String.format(
            "You are an expert soil scientist and agronomist. Analyze this soil report for %s in India:\n"
            + "- Nitrogen (N): %s kg/ha\n- Phosphorus (P): %s kg/ha\n- Potassium (K): %s kg/ha\n"
            + "- pH: %s\n- Moisture: %s%%\n\n"
            + "Give: 1) Overall soil health score out of 100, 2) Key deficiencies or excesses, "
            + "3) Specific amendments needed (with quantities), 4) Recommended fertilizers available in India, "
            + "5) Expected impact on yield. Be specific and practical.%s",
            crop, request.getNitrogen(), request.getPhosphorus(), request.getPotassium(),
            request.getPh() != null ? request.getPh() : "unknown",
            request.getMoisture() != null ? request.getMoisture() : "unknown", hindi);

        String analysis = groqAiService.chat(prompt, 0.4, 1024);
        return ResponseEntity.ok(Map.of("analysis", analysis));
    }
}
