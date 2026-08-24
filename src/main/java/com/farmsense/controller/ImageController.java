package com.farmsense.controller;

import com.farmsense.dto.ImageRequest;
import com.farmsense.service.GroqAiService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.Map;

@RestController
@RequestMapping("/image")
public class ImageController {

    private final GroqAiService groqAiService;

    private static final String DIAGNOSIS_PROMPT =
        "You are a professional plant pathologist and agricultural expert.\n"
        + "Analyze this crop image carefully and provide:\n\n"
        + "1. **Crop Identification** – What crop is this?\n"
        + "2. **Health Status** – Is the crop healthy or showing signs of stress/disease?\n"
        + "3. **Diagnosis** – Identify specific diseases, pests, or nutrient deficiencies.\n"
        + "4. **Severity** – Rate: Mild / Moderate / Severe\n"
        + "5. **Treatment Plan** – 3-5 concrete action steps.\n\n"
        + "Use simple, practical language. Mention affordable treatments.";

    public ImageController(GroqAiService groqAiService) {
        this.groqAiService = groqAiService;
    }

    /** POST /image/analyze — JSON body with base64, uses ImageRequest DTO */
    @PostMapping(value = "/analyze", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> analyzeJson(@RequestBody ImageRequest request) {

        if (request.getImage() == null || request.getImage().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "`image` (base64 string) is required"));
        }

        String mimeType = request.getMimeType() != null ? request.getMimeType() : "image/jpeg";
        return doAnalyze(request.getImage(), mimeType, request.getLang());
    }

    /** POST /image/analyze — multipart file upload */
    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> analyzeMultipart(
            @RequestPart("image") MultipartFile file,
            @RequestParam(value = "lang", required = false) String lang) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "No image file uploaded"));
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Only image files are allowed"));
        }

        try {
            String base64 = Base64.getEncoder().encodeToString(file.getBytes());
            return doAnalyze(base64, contentType, lang);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to process image: " + e.getMessage()));
        }
    }

    private ResponseEntity<?> doAnalyze(String base64, String mimeType, String lang) {
        String prompt = DIAGNOSIS_PROMPT;
        if ("hi".equals(lang)) {
            prompt += "\n\nPlease respond entirely in Hindi (Devanagari script).";
        }
        try {
            String diagnosis = groqAiService.vision(base64, mimeType, prompt, 0.3, 1024);
            return ResponseEntity.ok(Map.of("diagnosis", diagnosis, "mimeType", mimeType));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Image analysis failed: " + e.getMessage()));
        }
    }
}
