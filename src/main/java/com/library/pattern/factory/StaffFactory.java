package com.library.pattern.factory;

import com.library.model.user.AbstractUser;
import com.library.model.user.Staff;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Concrete Factory Method creator: produces a library Staff member with an STF-... user number.
 */
public class StaffFactory extends UserFactory {

    private final String department;

    public StaffFactory(String department) {
        this.department = (department == null || department.isBlank()) ? "Genel Kutuphane" : department.trim();
    }

    @Override
    protected AbstractUser createUser(String id, String userNumber, String username,
                                      String email, String passwordHash,
                                      String fullName, String phone) {
        return new Staff(id, userNumber, username, email, passwordHash, fullName, phone, true, LocalDateTime.now(), department);
    }

    @Override
    protected String generateUserNumber() {
        int num = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "STF-" + num;
    }
}
