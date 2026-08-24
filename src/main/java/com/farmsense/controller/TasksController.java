package com.farmsense.controller;

import com.farmsense.dto.TasksRequest;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.farmsense.service.GroqAiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/tasks")
public class TasksController {

    private final GroqAiService groqAiService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public TasksController(GroqAiService groqAiService) {
        this.groqAiService = groqAiService;
    }

    /** POST /tasks — uses TasksRequest DTO */
    @PostMapping
    public ResponseEntity<?> generateTasks(@RequestBody TasksRequest request) {

        if (request.getCrop() == null || request.getCrop().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "`crop` is required"));
        }

        String stageCtx = (request.getStage() != null && !request.getStage().isEmpty())
                ? " currently in the " + request.getStage() + " stage" : "";
        String langInst = "hi".equals(request.getLang())
                ? "Write the task strings in Hindi (Devanagari script), but keep JSON keys in English." : "";
        String t1 = "hi".equals(request.getLang()) ? "मिट्टी की नमी जांचें" : "Check soil moisture levels";
        String t2 = "hi".equals(request.getLang()) ? "यूरिया खाद डालें" : "Apply urea fertilizer";

        String prompt = String.format(
            "You are an expert agricultural planner. Generate a practical 7-day task calendar\n"
            + "for a farmer growing %s%s in India.\n\n"
            + "CRITICAL: Return ONLY a valid JSON array. No explanation, no markdown.\n%s\n"
            + "Each element: {\"day\": number(1-7), \"tasks\": [2-3 task strings]}\n"
            + "Example: [{\"day\":1,\"tasks\":[\"%s\",\"%s\"]}]\nGenerate for %s:",
            request.getCrop().trim(), stageCtx, langInst, t1, t2, request.getCrop());

        String raw = groqAiService.chat(prompt, 0.4, 1024);
        String clean = raw.replaceAll("```json|```", "").trim();

        Pattern p = Pattern.compile("\\[.*\\]", Pattern.DOTALL);
        Matcher m = p.matcher(clean);
        if (m.find()) clean = m.group();

        Map<String, Object> response = new HashMap<>();
        response.put("crop", request.getCrop());

        try {
            List<Object> tasks = objectMapper.readValue(clean, new TypeReference<>() {});
            response.put("tasks", tasks);
        } catch (Exception e) {
            response.put("tasks", null);
            response.put("raw", clean);
        }

        return ResponseEntity.ok(response);
    }
}
