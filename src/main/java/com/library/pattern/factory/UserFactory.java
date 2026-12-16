package com.library.pattern.factory;

import com.library.model.user.AbstractUser;
import com.library.util.PasswordUtil;

import java.util.UUID;

/**
 * FACTORY METHOD DESIGN PATTERN (Required Pattern 2):
 * Encapsulates user creation. Shared validation, UUID generation, and BCrypt password hashing
 * live here, while instantiation of the concrete AbstractUser subclass (Member or Staff)
 * is delegated to subclasses.
 */
public abstract class UserFactory {

    public AbstractUser registerUser(String username, String email, String rawPassword,
                                     String fullName, String phone) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Kullanici adi bos olamaz.");
        }
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("Gecerli bir e-posta adresi giriniz.");
        }
        if (rawPassword == null || rawPassword.length() < 4) {
            throw new IllegalArgumentException("Sifre en az 4 karakter olmalidir.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Ad soyad bos olamaz.");
        }

        String id = UUID.randomUUID().toString();
        String userNumber = generateUserNumber();
        String passwordHash = PasswordUtil.hash(rawPassword);

        return createUser(
                id,
                userNumber,
                username.trim(),
                email.trim(),
                passwordHash,
                fullName.trim(),
                phone != null ? phone.trim() : ""
        );
    }

    protected abstract AbstractUser createUser(String id, String userNumber, String username,
                                               String email, String passwordHash,
                                               String fullName, String phone);

    protected abstract String generateUserNumber();
}
