package com.farmsense.security;

// ─────────────────────────────────────────────────────────────
//  JwtUtil.java — JWT Token Helper
//
//  WHAT IS JWT?
//  JWT = JSON Web Token. It's like a digital ID card.
//  When a user logs in, we give them a token (a long string).
//  They send this token with every request to prove who they are.
//
//  This class has 2 main jobs:
//    1. generateToken() — create a new token after login
//    2. validateToken() — check if a token is valid
//
//  In the Node.js version, this was jwtHelper.js
// ─────────────────────────────────────────────────────────────

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component  // Tells Spring: "Create one instance of this class and manage it"
public class JwtUtil {

    // These values come from application.properties
    // @Value reads a property and puts it into the variable
    @Value("${jwt.secret}")
    private String secretString;

    @Value("${jwt.expiration}")
    private long expirationMs;  // 7 days in milliseconds

    /**
     * Creates the secret key used for signing tokens.
     * The key must be at least 256 bits (32 bytes) for HS256 algorithm.
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secretString.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Generate a JWT token for a user.
     *
     * @param uid   — the user's unique ID
     * @param email — the user's email
     * @param name  — the user's display name
     * @return a JWT token string (like: "eyJhbGci...")
     *
     * This is equivalent to signToken() in jwtHelper.js
     */
    public String generateToken(String uid, String email, String name) {

        Date now = new Date();                           // Current time
        Date expiry = new Date(now.getTime() + expirationMs); // Expiry time

        return Jwts.builder()
                .subject(email)                // "sub" claim — who the token is for
                .claim("uid", uid)             // Custom claim — user ID
                .claim("email", email)         // Custom claim — email
                .claim("name", name)           // Custom claim — display name
                .issuedAt(now)                 // "iat" claim — when was it created
                .expiration(expiry)            // "exp" claim — when does it expire
                .signWith(getSigningKey())     // Sign with our secret key
                .compact();                    // Build the token string
    }

    /**
     * Validate a JWT token and return the claims (data inside the token).
     *
     * @param token — the JWT token string
     * @return Claims object with uid, email, name — or null if invalid
     *
     * This is equivalent to verifyToken() in jwtHelper.js
     */
    public Claims validateToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())   // Use same secret to verify
                    .build()
                    .parseSignedClaims(token)      // Parse and verify the token
                    .getPayload();                 // Get the data (claims) inside
        } catch (Exception e) {
            // Token is invalid or expired
            return null;
        }
    }
}
