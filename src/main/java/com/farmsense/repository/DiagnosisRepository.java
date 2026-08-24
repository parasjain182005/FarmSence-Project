package com.farmsense.repository;

// ─────────────────────────────────────────────────────────────
//  DiagnosisRepository.java — Diagnosis Database Operations
//
//  Custom query method:
//    findTop20ByUidOrderByCreatedAtDesc(uid)
//    → Get the 20 most recent diagnoses for a user
//
//  METHOD NAMING CONVENTION:
//    find    → SELECT
//    Top20   → LIMIT 20
//    ByUid   → WHERE uid = ?
//    OrderBy → ORDER BY
//    CreatedAtDesc → created_at DESC (newest first)
//
//  Spring reads this method name and auto-generates the SQL!
// ─────────────────────────────────────────────────────────────

import com.farmsense.model.DiagnosisEntry;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiagnosisRepository extends CrudRepository<DiagnosisEntry, String> {

    /**
     * Find the 20 most recent diagnoses for a user, newest first.
     *
     * Spring generates:
     *   SELECT * FROM diagnoses
     *   WHERE uid = ?
     *   ORDER BY created_at DESC
     *   LIMIT 20
     */
    List<DiagnosisEntry> findTop20ByUidOrderByCreatedAtDesc(String uid);

    /**
     * Find all diagnoses for a specific user.
     */
    List<DiagnosisEntry> findByUid(String uid);
}
