package com.library.model.user;

import com.library.model.enums.Permission;
import com.library.model.enums.UserRole;
import com.library.util.PasswordUtil;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * ABSTRACT CLASS 1: Base abstract superclass for all system users (Member and Staff).
 * Defines shared identity fields, contact info updates, and password verification,
 * while delegating roles and permissions polymorphically to concrete subclasses.
 */
public abstract class AbstractUser {

    protected String id;
    protected String userNumber;
    protected String username;
    protected String email;
    protected String passwordHash;
    protected String fullName;
    protected String phone;
    protected boolean active;
    protected LocalDateTime createdAt;

    protected AbstractUser() {
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    protected AbstractUser(String id, String userNumber, String username, String email,
                           String passwordHash, String fullName, String phone,
                           boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.userNumber = userNumber;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.phone = phone;
        this.active = active;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    public void updateContactInfo(String email, String phone) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("Gecerli bir e-posta adresi giriniz.");
        }
        this.email = email.trim();
        this.phone = phone != null ? phone.trim() : "";
    }

    public boolean verifyPassword(String rawPassword) {
        return PasswordUtil.verify(rawPassword, this.passwordHash);
    }

    public boolean hasPermission(Permission permission) {
        return getPermissions().contains(permission);
    }

    public abstract UserRole getRole();

    public abstract Set<Permission> getPermissions();

    public abstract String getRoleDisplayName();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserNumber() {
        return userNumber;
    }

    public void setUserNumber(String userNumber) {
        this.userNumber = userNumber;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return fullName + " (" + userNumber + ")";
    }
}
