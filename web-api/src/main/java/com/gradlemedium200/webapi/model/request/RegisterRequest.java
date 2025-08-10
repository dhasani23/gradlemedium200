package com.gradlemedium200.webapi.model.request;

import java.util.Objects;

/**
 * Request model for user registration operations.
 * Contains all user information required to create a new user account.
 */
public class RegisterRequest {
    
    private String username;
    private String email;
    private String password;
    private String confirmPassword;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private boolean acceptTerms;

    /**
     * Default constructor.
     */
    public RegisterRequest() {
    }

    /**
     * Constructs a register request with required fields.
     *
     * @param username The username to register
     * @param email The email address
     * @param password The password
     * @param confirmPassword Password confirmation
     */
    public RegisterRequest(String username, String email, String password, String confirmPassword) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.confirmPassword = confirmPassword;
        this.acceptTerms = false;
    }

    /**
     * Constructs a register request with all fields.
     *
     * @param username The username to register
     * @param email The email address
     * @param password The password
     * @param confirmPassword Password confirmation
     * @param firstName First name
     * @param lastName Last name
     * @param phoneNumber Phone number
     * @param acceptTerms Whether terms are accepted
     */
    public RegisterRequest(String username, String email, String password, String confirmPassword,
                           String firstName, String lastName, String phoneNumber, boolean acceptTerms) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.confirmPassword = confirmPassword;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.acceptTerms = acceptTerms;
    }

    /**
     * Gets the username.
     *
     * @return The username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the username.
     *
     * @param username The username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets the email.
     *
     * @return The email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the email.
     *
     * @param email The email address to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Gets the password.
     *
     * @return The password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the password.
     *
     * @param password The password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Gets the confirm password.
     *
     * @return The confirm password
     */
    public String getConfirmPassword() {
        return confirmPassword;
    }

    /**
     * Sets the confirm password.
     *
     * @param confirmPassword The confirm password to set
     */
    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    /**
     * Gets the first name.
     *
     * @return The first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Sets the first name.
     *
     * @param firstName The first name to set
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Gets the last name.
     *
     * @return The last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Sets the last name.
     *
     * @param lastName The last name to set
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Gets the phone number.
     *
     * @return The phone number
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * Sets the phone number.
     *
     * @param phoneNumber The phone number to set
     */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /**
     * Gets whether terms are accepted.
     *
     * @return true if terms are accepted, false otherwise
     */
    public boolean isAcceptTerms() {
        return acceptTerms;
    }

    /**
     * Sets whether terms are accepted.
     *
     * @param acceptTerms true if terms are accepted, false otherwise
     */
    public void setAcceptTerms(boolean acceptTerms) {
        this.acceptTerms = acceptTerms;
    }

    /**
     * Returns a string representation of the register request.
     * Note: Password and confirm password are excluded for security reasons.
     *
     * @return String representation of this RegisterRequest
     */
    @Override
    public String toString() {
        return "RegisterRequest{" +
                "username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", password='[PROTECTED]'" +
                ", confirmPassword='[PROTECTED]'" +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", acceptTerms=" + acceptTerms +
                '}';
    }

    /**
     * Validates if passwords match.
     *
     * @return true if passwords match, false otherwise
     */
    public boolean passwordsMatch() {
        return password != null && password.equals(confirmPassword);
    }
}