package com.library;

import com.library.config.LibraryConfigManager;
import com.library.model.book.BookCopy;
import com.library.model.enums.CopyStatus;
import com.library.model.enums.EventType;
import com.library.model.enums.Permission;
import com.library.model.enums.UserRole;
import com.library.model.transaction.AbstractLibraryTransaction;
import com.library.model.transaction.LoanTransaction;
import com.library.model.transaction.ReservationTransaction;
import com.library.model.user.AbstractUser;
import com.library.model.user.Member;
import com.library.model.user.Staff;
import com.library.pattern.factory.MemberFactory;
import com.library.pattern.factory.StaffFactory;
import com.library.pattern.factory.UserFactory;
import com.library.pattern.observer.LibraryEvent;
import com.library.pattern.observer.LibraryEventManager;
import com.library.pattern.strategy.FineCalculationStrategy;
import com.library.pattern.strategy.GracePeriodFineStrategy;
import com.library.pattern.strategy.ProgressiveFineStrategy;
import com.library.pattern.strategy.StandardDailyFineStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DesignPatternsTest {

    @BeforeEach
    void resetSingleton() {
        LibraryConfigManager.getInstance().resetToDefaults();
    }

    @Test
    @DisplayName("Abstract Class 1 & Factory Method: MemberFactory ve StaffFactory dogru alt siniflari uretir")
    void testFactoryMethodAndAbstractUser() {
        UserFactory memberFactory = new MemberFactory();
        UserFactory staffFactory = new StaffFactory("Katalog ve Odunc");

        AbstractUser member = memberFactory.registerUser("ali_uye", "ali@mail.com", "123456", "Ali Yilmaz", "05551112233");
        AbstractUser staff = staffFactory.registerUser("ayse_per", "ayse@mail.com", "123456", "Ayse Demir", "05559998877");

        assertInstanceOf(Member.class, member);
        assertInstanceOf(Staff.class, staff);
        assertEquals(UserRole.MEMBER, member.getRole());
        assertEquals(UserRole.STAFF, staff.getRole());
        assertTrue(member.getUserNumber().startsWith("MBR-"));
        assertTrue(staff.getUserNumber().startsWith("STF-"));
        assertTrue(member.verifyPassword("123456"));
        assertFalse(member.verifyPassword("yanlis"));

        // Polymorphic RBAC permission check
        assertTrue(member.hasPermission(Permission.SEARCH_BOOKS));
        assertFalse(member.hasPermission(Permission.MANAGE_BOOKS));
        assertTrue(staff.hasPermission(Permission.MANAGE_BOOKS));
        assertTrue(staff.hasPermission(Permission.MANAGE_SETTINGS));
    }

    @Test
    @DisplayName("Abstract Class 2: LoanTransaction ve ReservationTransaction ortak ust sinif davranislari")
    void testAbstractLibraryTransaction() {
        LocalDateTime now = LocalDateTime.now();
        AbstractLibraryTransaction loan = new LoanTransaction("ln-1", "mem-1", "stf-1", "cpy-1", now, now.plusDays(14), null);
        AbstractLibraryTransaction res = new ReservationTransaction("res-1", "mem-1", "bk-1", now, null);

        assertDoesNotThrow(loan::validate);
        assertDoesNotThrow(res::validate);
        assertTrue(loan.getTransactionSummary().contains("Odunc"));
        assertTrue(res.getTransactionSummary().contains("Rezervasyon"));

        // Invalid due date rule
        LoanTransaction invalidLoan = new LoanTransaction("ln-2", "mem-1", "stf-1", "cpy-1", now, now.minusDays(1), null);
        assertThrows(IllegalArgumentException.class, invalidLoan::validate);
    }

    @Test
    @DisplayName("Singleton: LibraryConfigManager tek ornek doner ve ayarlari dogrular")
    void testSingletonConfigManager() {
        LibraryConfigManager c1 = LibraryConfigManager.getInstance();
        LibraryConfigManager c2 = LibraryConfigManager.getInstance();

        assertSame(c1, c2);

        c1.applySettings(5, 21, new BigDecimal("7.50"), 4, ProgressiveFineStrategy.CODE);
        assertEquals(5, c2.getMaxLoanBooks());
        assertEquals(21, c2.getLoanDurationDays());
        assertEquals(new BigDecimal("7.50"), c2.getDailyFineAmount());
        assertInstanceOf(ProgressiveFineStrategy.class, c2.getFineStrategy());

        assertThrows(IllegalArgumentException.class,
                () -> c1.applySettings(0, 14, new BigDecimal("5.00"), 3, StandardDailyFineStrategy.CODE));
    }

    @Test
    @DisplayName("State: BookCopy 5 durumlu gecisler ve gecersiz islem engelleri")
    void testBookCopyStateTransitions() {
        BookCopy copy = new BookCopy("cpy-1", "bk-1", "CPY-1001", CopyStatus.AVAILABLE, "");
        assertEquals(CopyStatus.AVAILABLE, copy.getStatus());

        // AVAILABLE -> LOANED
        copy.loan();
        assertEquals(CopyStatus.LOANED, copy.getStatus());

        // A loaned copy cannot be loaned again
        assertThrows(IllegalStateException.class, copy::loan);

        // LOANED -> RESERVED (when a pending reservation exists)
        copy.returnCopy(true);
        assertEquals(CopyStatus.RESERVED, copy.getStatus());

        // RESERVED -> AVAILABLE (reservation cancelled with no next member in queue)
        copy.cancelReservation(false);
        assertEquals(CopyStatus.AVAILABLE, copy.getStatus());

        // AVAILABLE -> DAMAGED -> cannot be loaned -> restoreToShelf -> AVAILABLE
        copy.markDamaged();
        assertEquals(CopyStatus.DAMAGED, copy.getStatus());
        assertThrows(IllegalStateException.class, copy::loan);
        copy.restoreToShelf();
        assertEquals(CopyStatus.AVAILABLE, copy.getStatus());

        // AVAILABLE -> LOST -> cannot be loaned -> restoreToShelf -> AVAILABLE
        copy.markLost();
        assertEquals(CopyStatus.LOST, copy.getStatus());
        assertThrows(IllegalStateException.class, copy::loan);
        copy.restoreToShelf();
        assertEquals(CopyStatus.AVAILABLE, copy.getStatus());
    }

    @Test
    @DisplayName("Strategy: 3 farkli gecikme cezasi stratejisi dogru tutar hesaplar")
    void testFineCalculationStrategies() {
        BigDecimal dailyRate = new BigDecimal("10.00");

        FineCalculationStrategy standard = new StandardDailyFineStrategy();
        FineCalculationStrategy progressive = new ProgressiveFineStrategy();
        FineCalculationStrategy grace = new GracePeriodFineStrategy();

        // 10 overdue days:
        // Standard: 10 * 10 = 100.00
        assertEquals(new BigDecimal("100.00"), standard.calculateFine(10, dailyRate));
        // Progressive: 7 * 10 + 3 * 15 = 115.00
        assertEquals(new BigDecimal("115.00"), progressive.calculateFine(10, dailyRate));
        // GracePeriod: (10 - 2) * 10 = 80.00; 2 overdue days = 0.00
        assertEquals(new BigDecimal("80.00"), grace.calculateFine(10, dailyRate));
        assertEquals(new BigDecimal("0.00"), grace.calculateFine(2, dailyRate));
    }

    @Test
    @DisplayName("Observer: LibraryEventManager tum kayitli gozlemcileri bilgilendirir")
    void testObserverEventManager() {
        LibraryEventManager manager = new LibraryEventManager();
        List<String> received = new ArrayList<>();

        manager.subscribe(event -> received.add("OBS1:" + event.getType()));
        manager.subscribe(event -> received.add("OBS2:" + event.getDescription()));

        manager.notifyObservers(new LibraryEvent(
                EventType.BOOK_RETURNED, "stf-1", "mem-1", "LOAN", "ln-1", "bk-1", "cpy-1",
                "Iade", "Kitap iade edildi"
        ));

        assertEquals(2, received.size());
        assertEquals("OBS1:BOOK_RETURNED", received.get(0));
        assertEquals("OBS2:Kitap iade edildi", received.get(1));
    }
}
