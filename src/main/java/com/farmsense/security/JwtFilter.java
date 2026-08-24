package com.farmsense.security;

// ─────────────────────────────────────────────────────────────
//  JwtFilter.java — JWT Authentication Filter
//
//  WHAT IS A FILTER?
//  A filter is code that runs BEFORE every HTTP request reaches
//  your controller. It's like Express middleware.
//
//  In Express.js, we had:
//    function requireAuth(req, res, next) { ... }
//
//  This filter does the same thing:
//    1. Check if the request has an "Authorization: Bearer <token>" header
//    2. If yes, validate the token
//    3. If valid, set the user info so controllers can access it
//    4. If no token or invalid, let Spring Security decide (block or allow)
// ─────────────────────────────────────────────────────────────

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

@Component  // Spring manages this filter
public class JwtFilter extends OncePerRequestFilter {
    // OncePerRequestFilter = runs exactly once per HTTP request

    private final JwtUtil jwtUtil;

    // Constructor injection — Spring gives us the JwtUtil
    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /**
     * This method runs for EVERY HTTP request.
     * It checks for a JWT token in the Authorization header.
     *
     * Think of it as the Express middleware:
     *   const header = req.headers['authorization'];
     *   const token = header.startsWith('Bearer ') ? header.slice(7) : null;
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // Step 1: Get the Authorization header
        String authHeader = request.getHeader("Authorization");

        // Step 2: Check if it starts with "Bearer "
        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            // Step 3: Extract the token (remove "Bearer " prefix)
            String token = authHeader.substring(7);

            // Step 4: Validate the token
            Claims claims = jwtUtil.validateToken(token);

            if (claims != null) {
                // Step 5: Token is valid! Set the user info in Spring Security context
                // This is like setting req.user in Express
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(
                                claims,       // The user's data (uid, email, name)
                                null,         // No password needed (already authenticated)
                                new ArrayList<>()  // No special roles/authorities
                        );

                // Store it so controllers can access the current user
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }

        // Step 6: Continue to the next filter or controller
        // This is like calling next() in Express middleware
        filterChain.doFilter(request, response);
    }
}
