package com.library.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * BCrypt tabanli guvenli sifre hashleme ve dogrulama yardimcisi.
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Sifre bos olamaz.");
        }
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(10));
    }

    public static boolean verify(String rawPassword, String passwordHash) {
        if (rawPassword == null || passwordHash == null || passwordHash.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(rawPassword, passwordHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
