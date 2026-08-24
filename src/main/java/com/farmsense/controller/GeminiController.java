package com.farmsense.controller;

// ─────────────────────────────────────────────────────────────
//  GeminiController.java — Generic AI Proxy Endpoint
//
//  POST /gemini — forwards raw messages to Groq AI
//
//  The frontend sends a contents[] array (Gemini format),
//  and we proxy it to Groq and return the response in
//  Gemini-compatible format.
//
//  This is equivalent to routes/gemini.js
// ─────────────────────────────────────────────────────────────

import com.farmsense.service.GroqAiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/gemini")
public class GeminiController {

    private final GroqAiService groqAiService;

    public GeminiController(GroqAiService groqAiService) {
        this.groqAiService = groqAiService;
    }

    /**
     * POST /gemini — generic AI proxy.
     *
     * Request body: { contents: [{ role: "user", parts: [{ text: "..." }] }] }
     * Response:     { candidates: [{ content: { parts: [{ text: "..." }] } }] }
     *
     * The response mirrors the Gemini API format so the frontend works unchanged.
     */
    @SuppressWarnings("unchecked")
    @PostMapping
    public ResponseEntity<?> proxy(@RequestBody Map<String, Object> body) {

        Object contentsObj = body.get("contents");

        if (contentsObj == null || !(contentsObj instanceof List)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "`contents` array is required"));
        }

        List<Map<String, Object>> contents = (List<Map<String, Object>>) contentsObj;

        String text = groqAiService.chatWithMessages(contents);

        // Mirror Gemini response format
        return ResponseEntity.ok(Map.of(
            "candidates", List.of(
                Map.of("content", Map.of(
                    "parts", List.of(
                        Map.of("text", text)
                    )
                ))
            )
        ));
    }
}
