package com.farmsense.repository;

// ─────────────────────────────────────────────────────────────
//  ProduceRepository.java — Produce Database Operations
//
//  Custom query methods:
//    findByUid(uid)           → get all produce for a user
//    deleteByIdAndUid(id,uid) → delete only if user owns it
// ─────────────────────────────────────────────────────────────

import com.farmsense.model.ProduceItem;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProduceRepository extends CrudRepository<ProduceItem, String> {

    /**
     * Find all produce listings for a specific user.
     *
     * Spring generates: SELECT * FROM produce WHERE uid = ?
     */
    List<ProduceItem> findByUid(String uid);
}
