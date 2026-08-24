package com.farmsense.dto;

// ─────────────────────────────────────────────────────────────
//  WHAT IS A DTO?
//  DTO = Data Transfer Object.
//
//  DTOs are simple classes used to send/receive data in APIs.
//  They separate the API layer from the database layer.
//
//  WHY USE DTOs?
//    1. Security — don't expose database fields (like password hash)
//    2. Validation — add @NotBlank, @Email rules (future improvement)
//    3. Flexibility — API format can differ from DB schema
//    4. Clean code — no raw Map<String, Object> everywhere
//
//  Example:
//    User entity has: uid, email, hash, salt, ...
//    UserDto exposes: uid, email, firstName, lastName (no hash!)
// ─────────────────────────────────────────────────────────────

/**
 * SignupRequest — what the frontend sends when creating an account.
 *
 * JSON: { "email": "...", "password": "...", "firstName": "...", ... }
 */
public class SignupRequest {
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private String state;

    // Getters and Setters
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
}
