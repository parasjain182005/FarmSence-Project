package com.farmsense.controller;

import com.farmsense.dto.*;
import com.farmsense.model.User;
import com.farmsense.security.JwtUtil;
import com.farmsense.service.UserService;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * POST /auth/signup
     * BEFORE: @RequestBody Map<String, String> body
     * AFTER:  @RequestBody SignupRequest request  ← clean DTO!
     */
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {

        if (request.getEmail() == null || request.getPassword() == null
                || request.getEmail().isEmpty() || request.getPassword().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Email and password are required"));
        }
        if (request.getPassword().length() < 8) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Password must be at least 8 characters"));
        }

        User user = userService.signup(
                request.getEmail(), request.getPassword(),
                request.getFirstName(), request.getLastName(), request.getState());

        if (user == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "An account with this email already exists"));
        }

        String token = jwtUtil.generateToken(user.getUid(), user.getEmail(), user.getDisplayName());
        // Return AuthResponse DTO instead of raw Map
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse(token, UserDto.fromEntity(user)));
    }

    /**
     * POST /auth/login
     * Uses LoginRequest DTO and returns AuthResponse DTO.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        if (request.getEmail() == null || request.getPassword() == null
                || request.getEmail().isEmpty() || request.getPassword().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Email and password are required"));
        }

        User user = userService.login(request.getEmail(), request.getPassword());

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid email or password"));
        }

        String token = jwtUtil.generateToken(user.getUid(), user.getEmail(), user.getDisplayName());
        return ResponseEntity.ok(new AuthResponse(token, UserDto.fromEntity(user)));
    }

    /** GET /auth/me — returns UserDto */
    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        Claims claims = (Claims) authentication.getPrincipal();
        String email = claims.get("email", String.class);

        User user = userService.findByEmail(email);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "User not found"));
        }

        return ResponseEntity.ok(Map.of("user", UserDto.fromEntity(user)));
    }

    /** GET /auth/status */
    @GetMapping("/status")
    public ResponseEntity<?> status() {
        return ResponseEntity.ok(Map.of(
                "auth", "local-jwt",
                "storage", "jpa-database",
                "database", "h2/mysql"
        ));
    }

    /** POST /auth/change-password — uses ChangePasswordRequest DTO */
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request,
                                             Authentication authentication) {
        Claims claims = (Claims) authentication.getPrincipal();
        String uid = claims.get("uid", String.class);

        if (request.getCurrentPassword() == null || request.getNewPassword() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Both passwords are required"));
        }
        if (request.getNewPassword().length() < 8) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "New password must be at least 8 characters"));
        }

        boolean success = userService.changePassword(uid, request.getCurrentPassword(), request.getNewPassword());

        if (!success) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Current password is incorrect"));
        }

        return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
    }
}
