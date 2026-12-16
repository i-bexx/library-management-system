package com.library.model.user;

import com.library.model.enums.Permission;
import com.library.model.enums.UserRole;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;

/**
 * Concrete subclass representing a library staff member (extends AbstractUser).
 */
public class Staff extends AbstractUser {

    private String department;

    private static final Set<Permission> STAFF_PERMISSIONS = EnumSet.allOf(Permission.class);

    public Staff() {
        super();
    }

    public Staff(String id, String userNumber, String username, String email,
                 String passwordHash, String fullName, String phone,
                 boolean active, LocalDateTime createdAt, String department) {
        super(id, userNumber, username, email, passwordHash, fullName, phone, active, createdAt);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public UserRole getRole() {
        return UserRole.STAFF;
    }

    @Override
    public Set<Permission> getPermissions() {
        return Set.copyOf(STAFF_PERMISSIONS);
    }

    @Override
    public String getRoleDisplayName() {
        return department != null && !department.isBlank()
                ? "Personel (" + department + ")"
                : "Kutuphane Personeli";
    }
}
