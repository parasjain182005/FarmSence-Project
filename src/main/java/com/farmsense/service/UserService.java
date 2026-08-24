package com.farmsense.service;

// ─────────────────────────────────────────────────────────────
//  UserService.java — User Operations with JPA Repository
//
//  BEFORE: Read/write JSON files with JsonFileService
//  AFTER:  Use UserRepository (JPA auto-generates SQL queries)
//
//  Notice how much simpler the code is now!
//  No more loadUsers(), saveUsers(), manual file I/O.
// ─────────────────────────────────────────────────────────────

import com.farmsense.model.User;
import com.farmsense.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;        // JPA Repository
    private final BCryptPasswordEncoder passwordEncoder;

    // Constructor injection
    public UserService(UserRepository userRepository,
                       BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Find a user by email (case-insensitive).
     * Returns null if not found.
     *
     * BEFORE: loadUsers().stream().filter(...).findFirst()
     * AFTER:  userRepository.findByEmailIgnoreCase(email)
     */
    public User findByEmail(String email) {
        Optional<User> user = userRepository.findByEmailIgnoreCase(email);
        return user.orElse(null);
        // Optional.orElse(null) = return the user, or null if not found
    }

    /**
     * Register a new user (signup).
     *
     * BEFORE: loadUsers() → users.add(user) → saveUsers(users)
     * AFTER:  userRepository.save(user)  ← Just one line!
     */
    public User signup(String email, String password,
                       String firstName, String lastName, String state) {

        // Check if email already exists
        if (findByEmail(email) != null) {
            return null;
        }

        // Create new user entity
        User user = new User();
        user.setUid(UUID.randomUUID().toString().replace("-", ""));
        user.setEmail(email.toLowerCase().trim());
        user.setFirstName(firstName != null ? firstName.trim() : "");
        user.setLastName(lastName != null ? lastName.trim() : "");
        user.setState(state != null ? state.trim() : "");
        user.setHash(passwordEncoder.encode(password));
        user.setSalt(null);
        user.setCreatedAt(Instant.now().toString());
        user.setLastLogin(Instant.now().toString());

        // Save to database — JPA generates: INSERT INTO users (...)
        return userRepository.save(user);
    }

    /**
     * Login — verify email and password.
     *
     * BEFORE: loadUsers(), find user, check password, save lastLogin
     * AFTER:  repository.findByEmail(), check, repository.save()
     */
    public User login(String email, String password) {
        User user = findByEmail(email);
        if (user == null) {
            return null;
        }

        if (!passwordEncoder.matches(password, user.getHash())) {
            return null;
        }

        // Update last login
        user.setLastLogin(Instant.now().toString());
        userRepository.save(user);  // JPA generates: UPDATE users SET ...

        return user;
    }

    /**
     * Change a user's password.
     */
    public boolean changePassword(String uid, String currentPassword, String newPassword) {
        Optional<User> optionalUser = userRepository.findById(uid);

        if (optionalUser.isEmpty()) {
            return false;
        }

        User user = optionalUser.get();

        if (!passwordEncoder.matches(currentPassword, user.getHash())) {
            return false;
        }

        user.setHash(passwordEncoder.encode(newPassword));
        user.setSalt(null);
        userRepository.save(user);

        return true;
    }
}
