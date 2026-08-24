package com.farmsense.dto;

/**
 * ChangePasswordRequest — for the change-password endpoint.
 *
 * JSON: { "currentPassword": "old123", "newPassword": "new456" }
 */
public class ChangePasswordRequest {
    private String currentPassword;
    private String newPassword;

    public String getCurrentPassword() { return currentPassword; }
    public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }

    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}
