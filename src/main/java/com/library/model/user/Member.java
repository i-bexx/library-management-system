package com.library.model.user;

import com.library.model.enums.Permission;
import com.library.model.enums.UserRole;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;

/**
 * Concrete subclass representing a library member (extends AbstractUser).
 */
public class Member extends AbstractUser {

    private static final Set<Permission> MEMBER_PERMISSIONS = EnumSet.of(
            Permission.SEARCH_BOOKS,
            Permission.VIEW_OWN_PROFILE,
            Permission.UPDATE_OWN_PROFILE,
            Permission.VIEW_OWN_LOANS,
            Permission.CREATE_RESERVATION,
            Permission.CANCEL_OWN_RESERVATION,
            Permission.VIEW_OWN_NOTIFICATIONS
    );

    public Member() {
        super();
    }

    public Member(String id, String userNumber, String username, String email,
                  String passwordHash, String fullName, String phone,
                  boolean active, LocalDateTime createdAt) {
        super(id, userNumber, username, email, passwordHash, fullName, phone, active, createdAt);
    }

    @Override
    public UserRole getRole() {
        return UserRole.MEMBER;
    }

    @Override
    public Set<Permission> getPermissions() {
        return Set.copyOf(MEMBER_PERMISSIONS);
    }

    @Override
    public String getRoleDisplayName() {
        return "Kutuphane Uyesi";
    }
}
