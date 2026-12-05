package model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Abstract base class representing a system user.
 * Demonstrates abstraction, encapsulation, and inheritance.
 */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String fullName;
    private String email;
    private String passwordHash;
    private String passwordSalt;
    private boolean active;
    private boolean mustChangePassword;
    private final LocalDateTime registeredAt;

    protected User(String id, String fullName, String email, String passwordHash, String passwordSalt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email.toLowerCase().trim();
        this.passwordHash = passwordHash;
        this.passwordSalt = passwordSalt;
        this.active = true;
        this.mustChangePassword = false;
        this.registeredAt = LocalDateTime.now();
    }

    public abstract Role getRole();

    public abstract String getDashboardTitle();

    public abstract String getRoleDescription();

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        this.fullName = fullName.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }
        this.email = email.toLowerCase().trim();
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getPasswordSalt() {
        return passwordSalt;
    }

    public void updatePassword(String newHash, String newSalt) {
        this.passwordHash = newHash;
        this.passwordSalt = newSalt;
        this.mustChangePassword = false;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    @Override
    public String toString() {
        return fullName + " (" + email + ")";
    }
}
