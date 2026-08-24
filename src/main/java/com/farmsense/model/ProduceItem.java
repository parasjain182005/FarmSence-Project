package com.farmsense.model;

// ─────────────────────────────────────────────────────────────
//  ProduceItem.java — Produce Listing Entity (JPA)
//
//  Maps to the "produce" table in the database.
//  Each row = one crop listing (e.g., "Rice - 200 kg")
// ─────────────────────────────────────────────────────────────

import jakarta.persistence.*;

@Entity
@Table(name = "produce")
public class ProduceItem {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 64)
    private String uid;           // Owner's user ID

    @Column(nullable = false)
    private String name;          // Crop name (e.g., "Rice")

    private double quantity;      // Amount in kg

    @Column(name = "created_at")
    private String createdAt;

    // Default constructor (JPA needs this)
    public ProduceItem() {
    }

    // ── Getters and Setters ─────────────────────────────────

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
