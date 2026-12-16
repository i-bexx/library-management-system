package com.library.pattern.factory;

import com.library.model.user.AbstractUser;
import com.library.util.PasswordUtil;

import java.util.UUID;

/**
 * FACTORY METHOD DESIGN PATTERN (Zorunlu Desen 2):
 * Kullanici olusturma surecini kapsuller. Ortak dogrulama, UUID ve BCrypt sifre hashleme
 * burada yapilir; somut AbstractUser alt sinifinin (Member veya Staff) uretimi alt siniflara birakilir.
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
