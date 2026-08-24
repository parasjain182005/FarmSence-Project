package com.farmsense.model;

// ─────────────────────────────────────────────────────────────
//  DiagnosisEntry.java — Crop Diagnosis Entity (JPA)
//
//  Maps to the "diagnoses" table in the database.
//  Each row = one AI diagnosis result.
//
//  @Lob — tells JPA: "this field can hold very large text"
//         Used for diagnosis text and base64 image thumbnails.
// ─────────────────────────────────────────────────────────────

import jakarta.persistence.*;

@Entity
@Table(name = "diagnoses")
public class DiagnosisEntry {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 64)
    private String uid;

    private String crop;

    @Lob                         // JPA: Large text field (TEXT/CLOB in DB)
    @Column(columnDefinition = "TEXT")
    private String diagnosis;

    private String severity;

    @Lob                         // JPA: Large text for base64 image thumbnail
    @Column(name = "image_thumb", columnDefinition = "LONGTEXT")
    private String imageThumb;

    @Column(name = "created_at")
    private String createdAt;

    // Default constructor (JPA needs this)
    public DiagnosisEntry() {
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

    public String getCrop() {
        return crop;
    }

    public void setCrop(String crop) {
        this.crop = crop;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getImageThumb() {
        return imageThumb;
    }

    public void setImageThumb(String imageThumb) {
        this.imageThumb = imageThumb;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
