package com.library.service;

import com.library.model.enums.Permission;
import com.library.model.user.AbstractUser;
import com.library.repository.UserRepository;
import com.library.util.PasswordUtil;

/**
 * Kimlik dogrulama, rol bazli yetkilendirme (RBAC) ve kullanici profil guncelleme servisi.
 */
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AbstractUser login(String identifier, String rawPassword) {
        if (identifier == null || identifier.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Kullanici bilgisi ve sifre bos birakilamaz.");
        }
        AbstractUser user = userRepository.findByLoginIdentifier(identifier.trim())
                .orElseThrow(() -> new IllegalArgumentException("Kullanici adi, e-posta veya kullanici numarasi hatali."));

        if (!user.isActive()) {
            throw new IllegalStateException("Hesabiniz pasif durumda. Lutfen kutuphane personeli ile iletisime gecin.");
        }
        if (!user.verifyPassword(rawPassword)) {
            throw new IllegalArgumentException("Sifre hatali.");
        }
        return user;
    }

    public void requirePermission(AbstractUser user, Permission permission) {
        if (user == null || !user.hasPermission(permission)) {
            throw new SecurityException("Bu islem icin yetkiniz bulunmuyor: " + permission);
        }
    }

    public void updateOwnProfile(AbstractUser user, String newEmail, String newPhone, String newPasswordOrBlank) {
        requirePermission(user, Permission.UPDATE_OWN_PROFILE);
        user.updateContactInfo(newEmail, newPhone);
        if (newPasswordOrBlank != null && !newPasswordOrBlank.isBlank()) {
            if (newPasswordOrBlank.length() < 4) {
                throw new IllegalArgumentException("Yeni sifre en az 4 karakter olmalidir.");
            }
            user.setPasswordHash(PasswordUtil.hash(newPasswordOrBlank));
        }
        userRepository.update(user);
    }
}
