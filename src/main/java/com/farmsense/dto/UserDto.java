package com.farmsense.dto;

import com.farmsense.model.User;

/**
 * UserDto — public user info sent in API responses.
 *
 * This is what we send to the frontend — it does NOT include
 * sensitive fields like password hash or salt.
 *
 * This is the DTO equivalent of publicUser() from the old code.
 */
public class UserDto {
    private String uid;
    private String email;
    private String firstName;
    private String lastName;
    private String displayName;
    private String state;
    private String createdAt;
    private String lastLogin;

    // Default constructor
    public UserDto() {}

    /**
     * Create a UserDto from a User entity.
     * This is a static factory method — a clean way to convert Entity → DTO.
     */
    public static UserDto fromEntity(User user) {
        UserDto dto = new UserDto();
        dto.uid = user.getUid();
        dto.email = user.getEmail();
        dto.firstName = user.getFirstName() != null ? user.getFirstName() : "";
        dto.lastName = user.getLastName() != null ? user.getLastName() : "";
        dto.displayName = user.getDisplayName();
        dto.state = user.getState() != null ? user.getState() : "";
        dto.createdAt = user.getCreatedAt();
        dto.lastLogin = user.getLastLogin();
        return dto;
    }

    // Getters
    public String getUid() { return uid; }
    public String getEmail() { return email; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getDisplayName() { return displayName; }
    public String getState() { return state; }
    public String getCreatedAt() { return createdAt; }
    public String getLastLogin() { return lastLogin; }
}
