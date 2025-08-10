package com.gradlemedium200.webapi.model.request;

import java.util.Objects;

/**
 * Request model for password change operations.
 * Contains current password and new password information for password changes.
 */
public class PasswordChangeRequest {
    
    private String currentPassword;
    private String newPassword;
    private String confirmNewPassword;
    
    /**
     * Default constructor.
     */
    public PasswordChangeRequest() {
    }
    
    /**
     * Constructs a password change request with all required fields.
     *
     * @param currentPassword The current password
     * @param newPassword The new password
     * @param confirmNewPassword Confirmation of the new password
     */
    public PasswordChangeRequest(String currentPassword, String newPassword, String confirmNewPassword) {
        this.currentPassword = currentPassword;
        this.newPassword = newPassword;
        this.confirmNewPassword = confirmNewPassword;
    }

    /**
     * Gets the current password.
     *
     * @return The current password
     */
    public String getCurrentPassword() {
        return currentPassword;
    }

    /**
     * Sets the current password.
     *
     * @param currentPassword The current password to set
     */
    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

    /**
     * Gets the new password.
     *
     * @return The new password
     */
    public String getNewPassword() {
        return newPassword;
    }

    /**
     * Sets the new password.
     *
     * @param newPassword The new password to set
     */
    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    /**
     * Gets the confirmation of the new password.
     *
     * @return The confirmed new password
     */
    public String getConfirmNewPassword() {
        return confirmNewPassword;
    }

    /**
     * Sets the confirmation of the new password.
     *
     * @param confirmNewPassword The confirmed new password to set
     */
    public void setConfirmNewPassword(String confirmNewPassword) {
        this.confirmNewPassword = confirmNewPassword;
    }

    /**
     * Returns a string representation of the password change request.
     * Note: Password fields are excluded for security reasons.
     *
     * @return String representation of this PasswordChangeRequest
     */
    @Override
    public String toString() {
        return "PasswordChangeRequest{" +
                "currentPassword='[PROTECTED]'" +
                ", newPassword='[PROTECTED]'" +
                ", confirmNewPassword='[PROTECTED]'" +
                '}';
    }

    /**
     * Compares this password change request with another object for equality.
     *
     * @param o The object to compare with
     * @return true if objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PasswordChangeRequest that = (PasswordChangeRequest) o;
        return Objects.equals(currentPassword, that.currentPassword) &&
                Objects.equals(newPassword, that.newPassword) &&
                Objects.equals(confirmNewPassword, that.confirmNewPassword);
    }

    /**
     * Generates a hash code for this password change request.
     *
     * @return The hash code value
     */
    @Override
    public int hashCode() {
        return Objects.hash(currentPassword, newPassword, confirmNewPassword);
    }
    
    /**
     * Validates if new passwords match.
     *
     * @return true if new passwords match, false otherwise
     */
    public boolean newPasswordsMatch() {
        return newPassword != null && newPassword.equals(confirmNewPassword);
    }
    
    /**
     * Validates if new password is different from current password.
     *
     * @return true if new password is different from current password, false otherwise
     */
    public boolean newPasswordDiffersFromCurrent() {
        return newPassword != null && !newPassword.equals(currentPassword);
    }
}