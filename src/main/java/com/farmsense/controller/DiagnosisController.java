package com.farmsense.controller;

import com.farmsense.dto.DiagnosisRequest;
import com.farmsense.model.DiagnosisEntry;
import com.farmsense.service.DiagnosisService;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/diagnoses")
public class DiagnosisController {

    private final DiagnosisService diagnosisService;

    public DiagnosisController(DiagnosisService diagnosisService) {
        this.diagnosisService = diagnosisService;
    }

    @GetMapping
    public ResponseEntity<?> list(Authentication authentication) {
        String uid = getUid(authentication);
        List<DiagnosisEntry> items = diagnosisService.getByUser(uid);
        return ResponseEntity.ok(Map.of("diagnoses", items));
    }

    /** POST /diagnoses — uses DiagnosisRequest DTO */
    @PostMapping
    public ResponseEntity<?> save(@RequestBody DiagnosisRequest request,
                                   Authentication authentication) {
        String uid = getUid(authentication);

        if (request.getDiagnosis() == null || request.getDiagnosis().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "diagnosis required"));
        }

        DiagnosisEntry entry = diagnosisService.save(
                uid, request.getCrop(), request.getDiagnosis(),
                request.getSeverity(), request.getImageThumb());

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("entry", entry));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id, Authentication authentication) {
        String uid = getUid(authentication);
        boolean deleted = diagnosisService.delete(id, uid);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Not found"));
        }
        return ResponseEntity.ok(Map.of("message", "Deleted"));
    }

    private String getUid(Authentication auth) {
        Claims claims = (Claims) auth.getPrincipal();
        return claims.get("uid", String.class);
    }
}
