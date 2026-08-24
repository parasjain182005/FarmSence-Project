package com.farmsense.service;

// ─────────────────────────────────────────────────────────────
//  GroqAiService.java — Groq AI (LLM) Client
//
//  WHAT IS THIS?
//  This service calls the Groq API to get AI responses.
//  Groq provides free access to LLMs (Large Language Models)
//  like Llama 3.3.
//
//  In the Node.js version, this was geminiClient.js
//  We use RestTemplate to make HTTP calls (like fetch() in JS).
//
//  KEY CONCEPT: RestTemplate
//  RestTemplate is Spring's HTTP client for making API calls.
//  It's like fetch() in JavaScript but for Java.
// ─────────────────────────────────────────────────────────────

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class GroqAiService {

    // Groq API base URL
    private static final String GROQ_BASE = "https://api.groq.com/openai/v1";

    // Model names
    private static final String TEXT_MODEL = "llama-3.3-70b-versatile";
    private static final String VISION_MODEL = "meta-llama/llama-4-scout-17b-16e-instruct";

    // API key from application.properties
    @Value("${groq.api.key}")
    private String apiKey;

    // RestTemplate — Spring's HTTP client (like fetch in JavaScript)
    private final RestTemplate restTemplate = new RestTemplate();

    // ObjectMapper — for building JSON
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Send a text prompt to Groq AI and get a response.
     *
     * This is the equivalent of generateContent() in geminiClient.js
     *
     * @param prompt      — the text prompt to send
     * @param temperature — creativity level (0.0 = focused, 1.0 = creative)
     * @param maxTokens   — maximum length of the response
     * @return the AI's response text
     */
    public String chat(String prompt, double temperature, int maxTokens) {

        // Build the request body (same structure as the Node.js version)
        // This is like: { model: "...", messages: [{role: "user", content: "..."}], ... }
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", TEXT_MODEL);
        requestBody.put("temperature", temperature);
        requestBody.put("max_tokens", maxTokens);

        // Messages array with one user message
        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);
        messages.add(userMessage);
        requestBody.put("messages", messages);

        // Make the API call and return the response text
        return callGroqApi(requestBody);
    }

    /**
     * Send a text prompt with a raw messages array to Groq AI.
     * Used by the Gemini proxy endpoint.
     *
     * @param messages — list of message maps with "role" and "content"
     * @return the AI's response text
     */
    public String chatWithMessages(List<Map<String, Object>> messages) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", TEXT_MODEL);
        requestBody.put("temperature", 0.7);
        requestBody.put("max_tokens", 1024);
        requestBody.put("messages", normaliseMessages(messages));
        return callGroqApi(requestBody);
    }

    /**
     * Send an image to Groq Vision AI for analysis.
     *
     * This is the equivalent of generateVisionContent() in geminiClient.js
     *
     * @param base64Image — the image as a base64 string
     * @param mimeType    — e.g., "image/jpeg"
     * @param prompt      — what to analyze about the image
     * @param temperature — creativity level
     * @param maxTokens   — max response length
     * @return the AI's analysis text
     */
    public String vision(String base64Image, String mimeType, String prompt,
                         double temperature, int maxTokens) {

        // Build the vision request — image + text in one message
        // The image is sent as a data URL: "data:image/jpeg;base64,..."
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", VISION_MODEL);
        requestBody.put("temperature", temperature);
        requestBody.put("max_tokens", maxTokens);

        // Build the content array: [image_url, text]
        List<Map<String, Object>> contentParts = new ArrayList<>();

        // Part 1: The image
        Map<String, Object> imagePart = new HashMap<>();
        imagePart.put("type", "image_url");
        Map<String, String> imageUrl = new HashMap<>();
        imageUrl.put("url", "data:" + mimeType + ";base64," + base64Image);
        imagePart.put("image_url", imageUrl);
        contentParts.add(imagePart);

        // Part 2: The text prompt
        Map<String, Object> textPart = new HashMap<>();
        textPart.put("type", "text");
        textPart.put("text", prompt);
        contentParts.add(textPart);

        // Build the message
        List<Map<String, Object>> messages = new ArrayList<>();
        Map<String, Object> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", contentParts);
        messages.add(userMessage);

        requestBody.put("messages", messages);

        return callGroqApi(requestBody);
    }

    // ── Private Helper ──────────────────────────────────────

    /**
     * Make the actual HTTP call to Groq API.
     *
     * This is like the fetch() call in geminiClient.js
     */
    private String callGroqApi(Map<String, Object> requestBody) {

        // Check API key
        if (apiKey == null || apiKey.isEmpty() || apiKey.startsWith("YOUR_")) {
            throw new RuntimeException(
                "GROQ_API_KEY is not set. Get a free key at https://console.groq.com/keys"
            );
        }

        // Set HTTP headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);  // Authorization: Bearer <apiKey>

        // Create the HTTP request
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            // Send POST request to Groq API
            ResponseEntity<String> response = restTemplate.exchange(
                    GROQ_BASE + "/chat/completions",
                    HttpMethod.POST,
                    request,
                    String.class
            );

            // Parse the response JSON
            JsonNode root = objectMapper.readTree(response.getBody());

            // Extract the text: response.choices[0].message.content
            String text = root.path("choices").path(0)
                             .path("message").path("content").asText();

            if (text == null || text.isEmpty()) {
                throw new RuntimeException("Groq returned an empty response.");
            }

            return text;

        } catch (org.springframework.web.client.HttpClientErrorException e) {
            throw new RuntimeException("Groq API error " + e.getStatusCode() + ": " + e.getResponseBodyAsString());
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Groq API error: " + e.getMessage());
        }
    }

    /**
     * Normalise messages from Gemini format to OpenAI format.
     * Same logic as normaliseMessages() in geminiClient.js
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> normaliseMessages(List<Map<String, Object>> input) {
        if (input == null || input.isEmpty()) {
            return new ArrayList<>();
        }

        List<Map<String, Object>> normalised = new ArrayList<>();

        for (Map<String, Object> msg : input) {
            Map<String, Object> normalized = new HashMap<>();

            // Check if it has "parts" (Gemini format)
            if (msg.containsKey("parts")) {
                String role = "user";
                if ("model".equals(msg.get("role"))) {
                    role = "assistant";
                }
                normalized.put("role", role);

                // Extract text from parts
                List<Map<String, Object>> parts = (List<Map<String, Object>>) msg.get("parts");
                StringBuilder text = new StringBuilder();
                for (Map<String, Object> part : parts) {
                    if (part.containsKey("text")) {
                        text.append(part.get("text").toString());
                    }
                }
                normalized.put("content", text.toString());
            } else {
                // Already in OpenAI format
                normalized.put("role", msg.getOrDefault("role", "user"));
                normalized.put("content", msg.getOrDefault("content", ""));
            }

            normalised.add(normalized);
        }

        return normalised;
    }
}
