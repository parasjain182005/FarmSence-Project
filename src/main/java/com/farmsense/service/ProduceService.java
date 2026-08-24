package com.farmsense.service;

// ─────────────────────────────────────────────────────────────
//  ProduceService.java — Produce CRUD with JPA Repository
//
//  BEFORE: Read/write produce.json file
//  AFTER:  Use ProduceRepository (database)
// ─────────────────────────────────────────────────────────────

import com.farmsense.model.ProduceItem;
import com.farmsense.repository.ProduceRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProduceService {

    private final ProduceRepository produceRepository;

    public ProduceService(ProduceRepository produceRepository) {
        this.produceRepository = produceRepository;
    }

    /** Get all produce listings for a user. */
    public List<ProduceItem> getByUser(String uid) {
        return produceRepository.findByUid(uid);
        // JPA generates: SELECT * FROM produce WHERE uid = ?
    }

    /** Add a new produce listing. */
    public ProduceItem add(String uid, String name, double quantity) {
        ProduceItem item = new ProduceItem();
        item.setId(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        item.setUid(uid);
        item.setName(name.trim());
        item.setQuantity(quantity);
        item.setCreatedAt(Instant.now().toString());

        return produceRepository.save(item);
        // JPA generates: INSERT INTO produce (id, uid, name, quantity, created_at) VALUES (...)
    }

    /** Delete a produce listing by ID (only if owned by user). */
    public boolean delete(String id, String uid) {
        Optional<ProduceItem> item = produceRepository.findById(id);

        // Check if item exists AND belongs to this user
        if (item.isPresent() && item.get().getUid().equals(uid)) {
            produceRepository.deleteById(id);
            // JPA generates: DELETE FROM produce WHERE id = ?
            return true;
        }

        return false;
    }
}
