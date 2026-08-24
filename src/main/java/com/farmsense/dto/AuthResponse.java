package com.farmsense.dto;

/**
 * AuthResponse — sent back after successful login or signup.
 *
 * JSON: { "token": "eyJhbG...", "user": { "uid": "...", ... } }
 */
public class AuthResponse {
    private String token;
    private UserDto user;

    public AuthResponse(String token, UserDto user) {
        this.token = token;
        this.user = user;
    }

    public String getToken() { return token; }
    public UserDto getUser() { return user; }
}
