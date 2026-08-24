package com.farmsense.controller;

import com.farmsense.dto.AdvisoryRequest;
import com.farmsense.service.GroqAiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/advisory")
public class AdvisoryController {

    private final GroqAiService groqAiService;

    private static final String SYSTEM_CONTEXT =
        "You are an expert agricultural advisor with deep knowledge of Indian farming "
        + "practices, soil types, crop diseases, pest management, and government schemes. "
        + "Provide concise, practical, actionable advice. Use simple language suitable for farmers. "
        + "Where relevant, mention affordable or locally available solutions.";

    public AdvisoryController(GroqAiService groqAiService) {
        this.groqAiService = groqAiService;
    }

    /** POST /advisory — uses AdvisoryRequest DTO */
    @PostMapping
    public ResponseEntity<?> getAdvice(@RequestBody AdvisoryRequest request) {

        if (request.getQuestion() == null || request.getQuestion().trim().length() < 5) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "`question` must be a non-empty string (min 5 chars)"));
        }

        String cropContext = (request.getCrop() != null && !request.getCrop().isEmpty())
                ? "The farmer grows " + request.getCrop() + ". " : "";
        String hindi = "hi".equals(request.getLang())
                ? " Please respond entirely in Hindi (Devanagari script)." : "";

        String prompt = SYSTEM_CONTEXT + "\n\n" + cropContext
                + "Farmer's question: " + request.getQuestion().trim() + hindi;

        String advice = groqAiService.chat(prompt, 0.6, 1024);
        return ResponseEntity.ok(Map.of("advice", advice));
    }
}
