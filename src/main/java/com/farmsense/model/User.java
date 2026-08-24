package com.farmsense.model;

// ─────────────────────────────────────────────────────────────
//  User.java — User Entity (JPA)
//
//  WHAT IS AN ENTITY?
//  An @Entity class maps directly to a database table.
//  Each field becomes a column. Each object = one row.
//
//  Before (JSON file):  { "uid": "abc", "email": "..." }
//  After (Database):    Row in the "users" table
//
//  KEY ANNOTATIONS:
//  @Entity  — "this class maps to a database table"
//  @Table   — "the table name is 'users'"
//  @Id      — "this field is the primary key"
//  @Column  — "this field maps to a column" (optional but good practice)
// ─────────────────────────────────────────────────────────────

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity                          // JPA: This class = a database table
@Table(name = "users")           // JPA: Table name is "users"
public class User {

    // ── Primary Key ─────────────────────────────────────────
    @Id                          // JPA: This is the primary key
    @Column(length = 64)         // JPA: Column max length = 64 chars
    private String uid;

    // ── Columns ─────────────────────────────────────────────
    @Column(nullable = false, unique = true)  // email must be unique and not null
    private String email;

    @Column(name = "first_name")  // Column name in DB = "first_name"
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    private String state;

    @Column(nullable = false)
    private String hash;          // BCrypt hashed password

    private String salt;          // null for BCrypt (used for legacy SHA-256)

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "last_login")
    private String lastLogin;

    // ── Default Constructor (JPA needs this) ────────────────
    public User() {
    }

    // ── Getters and Setters ─────────────────────────────────

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(String lastLogin) {
        this.lastLogin = lastLogin;
    }

    // ── Helper: Get display name ────────────────────────────
    @JsonIgnore   // Don't write this to JSON (it's computed, not stored)
    @Transient    // JPA: Don't create a column for this (it's not a real field)
    public String getDisplayName() {
        String name = ((firstName != null ? firstName : "") + " "
                     + (lastName != null ? lastName : "")).trim();
        return name.isEmpty() ? email : name;
    }
}
