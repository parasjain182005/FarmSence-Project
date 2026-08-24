package com.farmsense.dto;

/**
 * LoginRequest — what the frontend sends when logging in.
 *
 * JSON: { "email": "user@example.com", "password": "mypassword" }
 */
public class LoginRequest {
    private String email;
    private String password;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
