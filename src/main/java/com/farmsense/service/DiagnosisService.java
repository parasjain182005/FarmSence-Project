package com.farmsense.service;

// ─────────────────────────────────────────────────────────────
//  DiagnosisService.java — Diagnosis CRUD with JPA Repository
//
//  BEFORE: Read/write diagnoses.json file
//  AFTER:  Use DiagnosisRepository (database)
// ─────────────────────────────────────────────────────────────

import com.farmsense.model.DiagnosisEntry;
import com.farmsense.repository.DiagnosisRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class DiagnosisService {

    private final DiagnosisRepository diagnosisRepository;

    public DiagnosisService(DiagnosisRepository diagnosisRepository) {
        this.diagnosisRepository = diagnosisRepository;
    }

    /** Get the last 20 diagnoses for a user (newest first). */
    public List<DiagnosisEntry> getByUser(String uid) {
        return diagnosisRepository.findTop20ByUidOrderByCreatedAtDesc(uid);
        // JPA generates: SELECT * FROM diagnoses WHERE uid = ? ORDER BY created_at DESC LIMIT 20
    }

    /** Save a new diagnosis entry. */
    public DiagnosisEntry save(String uid, String crop, String diagnosis,
                                String severity, String imageThumb) {
        DiagnosisEntry entry = new DiagnosisEntry();
        entry.setId(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        entry.setUid(uid);
        entry.setCrop(crop != null ? crop : "Unknown");
        entry.setDiagnosis(diagnosis);
        entry.setSeverity(severity != null ? severity : "Unknown");
        entry.setImageThumb(imageThumb);
        entry.setCreatedAt(Instant.now().toString());

        return diagnosisRepository.save(entry);
    }

    /** Delete a diagnosis by ID (only if owned by user). */
    public boolean delete(String id, String uid) {
        Optional<DiagnosisEntry> entry = diagnosisRepository.findById(id);

        if (entry.isPresent() && entry.get().getUid().equals(uid)) {
            diagnosisRepository.deleteById(id);
            return true;
        }

        return false;
    }
}
