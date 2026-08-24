package com.farmsense.repository;

// ─────────────────────────────────────────────────────────────
//  UserRepository.java — User Database Operations
//
//  WHAT IS A REPOSITORY?
//  A Repository is an interface that provides database operations.
//  You DON'T write SQL — Spring Data JPA generates it for you!
//
//  CrudRepository gives you these methods FOR FREE:
//    save(user)       — INSERT or UPDATE
//    findById(uid)    — SELECT WHERE uid = ?
//    findAll()        — SELECT * FROM users
//    deleteById(uid)  — DELETE WHERE uid = ?
//    count()          — SELECT COUNT(*)
//
//  You can also define custom methods by naming convention:
//    findByEmail(email)  → SELECT * FROM users WHERE email = ?
//    findByEmailIgnoreCase(email) → case-insensitive search
//
//  Spring reads the method name and auto-generates the SQL!
// ─────────────────────────────────────────────────────────────

import com.farmsense.model.User;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository  // Marks this as a database repository
public interface UserRepository extends CrudRepository<User, String> {
    //                                     ↑ Entity  ↑ ID type

    /**
     * Find a user by email (case-insensitive).
     *
     * Spring auto-generates: SELECT * FROM users WHERE LOWER(email) = LOWER(?)
     *
     * Returns Optional<User> — either contains the user or is empty.
     * Optional is Java's way of handling "might be null" safely.
     */
    Optional<User> findByEmailIgnoreCase(String email);
}
