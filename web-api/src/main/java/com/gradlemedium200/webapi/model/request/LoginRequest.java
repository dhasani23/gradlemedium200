package com.gradlemedium200.webapi.model.request;

import java.util.Objects;

/**
 * Request model for user login operations.
 * Contains credentials required for user authentication.
 */
public class LoginRequest {
    
    private String username;
    private String password;
    private boolean rememberMe;

    /**
     * Default constructor.
     */
    public LoginRequest() {
    }

    /**
     * Constructs a login request with username and password.
     *
     * @param username The username or email
     * @param password The password
     */
    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
        this.rememberMe = false;
    }

    /**
     * Constructs a login request with username, password, and remember me flag.
     *
     * @param username The username or email
     * @param password The password
     * @param rememberMe Whether to extend the session duration
     */
    public LoginRequest(String username, String password, boolean rememberMe) {
        this.username = username;
        this.password = password;
        this.rememberMe = rememberMe;
    }

    /**
     * Gets the username.
     *
     * @return The username or email
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the username.
     *
     * @param username The username or email to set
     */
    public void setUsername(String username) {
        this.username = username;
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
     * Gets the remember me flag.
     *
     * @return The remember me flag
     */
    public boolean isRememberMe() {
        return rememberMe;
    }

    /**
     * Sets the remember me flag.
     *
     * @param rememberMe The remember me flag to set
     */
    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }

    /**
     * Returns a string representation of the login request.
     * Note: Password is excluded for security reasons.
     *
     * @return String representation of this LoginRequest
     */
    @Override
    public String toString() {
        return "LoginRequest{" +
               "username='" + username + '\'' +
               ", password='[PROTECTED]'" +
               ", rememberMe=" + rememberMe +
               '}';
    }

    /**
     * Compares this login request with another object for equality.
     *
     * @param o The object to compare with
     * @return true if objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LoginRequest that = (LoginRequest) o;
        return rememberMe == that.rememberMe &&
               Objects.equals(username, that.username) &&
               Objects.equals(password, that.password);
    }

    /**
     * Generates a hash code for this login request.
     *
     * @return The hash code value
     */
    @Override
    public int hashCode() {
        return Objects.hash(username, password, rememberMe);
    }
}