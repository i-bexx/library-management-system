package com.library.pattern.factory;

import com.library.model.user.AbstractUser;
import com.library.model.user.Member;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Concrete Factory Method creator: produces a library Member with an MBR-... user number.
 */
public class MemberFactory extends UserFactory {

    @Override
    protected AbstractUser createUser(String id, String userNumber, String username,
                                      String email, String passwordHash,
                                      String fullName, String phone) {
        return new Member(id, userNumber, username, email, passwordHash, fullName, phone, true, LocalDateTime.now());
    }

    @Override
    protected String generateUserNumber() {
        int num = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "MBR-" + num;
    }
}
