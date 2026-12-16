package com.library.pattern.facade;

import com.library.config.LibraryConfigManager;
import com.library.model.book.Book;
import com.library.model.book.BookCopy;
import com.library.model.enums.CopyStatus;
import com.library.model.enums.EventType;
import com.library.model.enums.ReservationStatus;
import com.library.model.transaction.LoanTransaction;
import com.library.model.transaction.ReservationTransaction;
import com.library.model.user.AbstractUser;
import com.library.model.user.Member;
import com.library.pattern.observer.LibraryEvent;
import com.library.pattern.observer.LibraryEventManager;
import com.library.pattern.strategy.FineCalculationStrategy;
import com.library.repository.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

/**
 * FACADE DESIGN PATTERN (Additional Pattern 2 - Structural):
 * Coordinates repositories, Singleton config, State, Strategy, and Observer subsystems behind
 * a single clean high-level API for borrowing, returning, fine calculation, and reservations.
 */
public class LibraryCirculationFacade {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;
    private final LibraryConfigManager configManager;
    private final LibraryEventManager eventManager;

    public LibraryCirculationFacade(UserRepository userRepository,
                                    BookRepository bookRepository,
                                    BookCopyRepository bookCopyRepository,
                                    LoanRepository loanRepository,
                                    ReservationRepository reservationRepository,
                                    LibraryConfigManager configManager,
                                    LibraryEventManager eventManager) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.loanRepository = loanRepository;
        this.reservationRepository = reservationRepository;
        this.configManager = configManager;
        this.eventManager = eventManager;
    }

    /**
     * Issues a loan for a member on behalf of a staff user.
     */
    public LoanTransaction borrowBook(String memberId, String bookCopyId, String staffId) {
        AbstractUser user = userRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Secilen uye bulunamadi."));
        if (!(user instanceof Member)) {
            throw new IllegalArgumentException("Odunc islemi yalnizca uye hesaplari icin yapilabilir.");
        }
        if (!user.isActive()) {
            throw new IllegalStateException("Pasif durumdaki uyeye odunc verilemez.");
        }

        int maxBooks = configManager.getMaxLoanBooks();
        int activeLoans = loanRepository.countActiveLoansByMember(memberId);
        if (activeLoans >= maxBooks) {
            throw new IllegalStateException("Uye maksimum odunc kitap limitine (" + maxBooks + ") ulasmis.");
        }

        BookCopy copy = bookCopyRepository.findById(bookCopyId)
                .orElseThrow(() -> new IllegalArgumentException("Secilen kitap kopyasi bulunamadi."));

        if (loanRepository.hasActiveLoanForBook(memberId, copy.getBookId())) {
            throw new IllegalStateException("Uyenin elinde bu kitabin baska bir kopyasi zaten oduncte bulunuyor.");
        }

        // If the copy is RESERVED, only the reservation owner can borrow it
        Optional<ReservationTransaction> matchedReservation = Optional.empty();
        if (copy.getStatus() == CopyStatus.RESERVED) {
            Optional<ReservationTransaction> readyRes = reservationRepository.findReadyByAssignedCopyId(copy.getId());
            if (readyRes.isPresent() && !readyRes.get().getMemberId().equals(memberId)) {
                throw new IllegalStateException("Bu kopya baska bir uye (" + readyRes.get().getMemberName() + ") icin rezerve edilmis.");
            }
            matchedReservation = readyRes;
        }

        // STATE PATTERN: throws IllegalStateException if copy is LOANED/DAMAGED/LOST
        copy.loan();
        bookCopyRepository.update(copy);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dueDate = now.plusDays(configManager.getLoanDurationDays());

        LoanTransaction loan = new LoanTransaction(
                UUID.randomUUID().toString(),
                memberId,
                staffId,
                bookCopyId,
                now,
                dueDate,
                "Personel tarafindan odunc verildi."
        );
        loan.validate();
        loanRepository.save(loan);

        if (matchedReservation.isPresent()) {
            ReservationTransaction res = matchedReservation.get();
            res.markFulfilled();
            reservationRepository.update(res);
        }

        String bookLabel = copy.getBookTitle() != null ? copy.getBookTitle() : copy.getBarcode();
        eventManager.notifyObservers(new LibraryEvent(
                EventType.LOAN_CREATED,
                staffId,
                memberId,
                "LOAN",
                loan.getId(),
                copy.getBookId(),
                copy.getId(),
                "Yeni Odunc Islemi",
                "'" + bookLabel + "' (" + copy.getBarcode() + ") odunc verildi. Son iade tarihi: " + dueDate.format(DATE_FMT)
        ));

        return loan;
    }

    /**
     * Matches Sequence Diagram 1:
     * Processes book return, Strategy fine calculation, State transition, and Observer notifications.
     */
    public ReturnResult returnBook(String loanId, String staffId, boolean isDamaged) {
        LoanTransaction loan = loanRepository.findActiveLoanById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Aktif odunc kaydi bulunamadi."));

        LocalDateTime now = LocalDateTime.now();
        int lateDays = loan.calculateCurrentLateDays(now);
        BigDecimal fineAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        String strategyCode = null;

        if (lateDays > 0) {
            BigDecimal dailyRate = configManager.getDailyFineAmount();
            FineCalculationStrategy strategy = configManager.getFineStrategy();
            fineAmount = strategy.calculateFine(lateDays, dailyRate);
            strategyCode = strategy.getStrategyCode();
        }

        BookCopy copy = bookCopyRepository.findById(loan.getBookCopyId())
                .orElseThrow(() -> new IllegalStateException("Ilgili fiziksel kopya bulunamadi."));

        boolean hasPendingReservation = !isDamaged && reservationRepository.hasPendingReservationForBook(copy.getBookId());

        // STATE PATTERN transition
        if (isDamaged) {
            copy.markDamaged();
        } else {
            copy.returnCopy(hasPendingReservation);
        }
        bookCopyRepository.update(copy);

        loan.markReturned(now, lateDays, fineAmount, strategyCode);
        if (isDamaged) {
            loan.setNotes((loan.getNotes() != null ? loan.getNotes() + " | " : "") + "Hasarli iade alindi.");
        }
        loanRepository.update(loan);

        String fineInfo = lateDays > 0
                ? " (" + lateDays + " gun gecikme, " + fineAmount + " TL ceza)"
                : " (Zamaninda iade)";

        // OBSERVER PATTERN: triggers ReservationQueueObserver, MemberNotificationObserver, and AuditLogObserver
        eventManager.notifyObservers(new LibraryEvent(
                EventType.BOOK_RETURNED,
                staffId,
                loan.getMemberId(),
                "LOAN",
                loan.getId(),
                copy.getBookId(),
                isDamaged ? null : copy.getId(),
                "Kitap Iade Edildi",
                "'" + loan.getBookTitle() + "' (" + copy.getBarcode() + ") iade alindi" + fineInfo
                        + ". Yeni kopya durumu: " + copy.getStatus().getDisplayName()
        ));

        return new ReturnResult(loan, lateDays, fineAmount, copy.getStatus(), hasPendingReservation);
    }

    /**
     * Creates a FIFO reservation request for an eligible book on behalf of a member.
     */
    public ReservationTransaction createReservation(String memberId, String bookId) {
        AbstractUser user = userRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Uye bulunamadi."));
        if (!user.isActive()) {
            throw new IllegalStateException("Pasif uyeler rezervasyon talebi olusturamaz.");
        }

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Secilen kitap bulunamadi."));

        if (loanRepository.hasActiveLoanForBook(memberId, bookId)) {
            throw new IllegalStateException("Bu kitap su an zaten odunc listenizde bulunuyor.");
        }
        if (reservationRepository.hasActiveReservationByMemberAndBook(memberId, bookId)) {
            throw new IllegalStateException("Bu kitap icin zaten aktif bir rezervasyon talebiniz var.");
        }

        ReservationTransaction reservation = new ReservationTransaction(
                UUID.randomUUID().toString(),
                memberId,
                bookId,
                LocalDateTime.now(),
                "Uye tarafindan rezervasyon talebi olusturuldu."
        );
        reservation.validate();
        reservationRepository.save(reservation);

        eventManager.notifyObservers(new LibraryEvent(
                EventType.RESERVATION_CREATED,
                memberId,
                memberId,
                "RESERVATION",
                reservation.getId(),
                bookId,
                null,
                "Rezervasyon Talebi Alindi",
                "'" + book.getTitle() + "' kitabi icin rezervasyon talebiniz siraya alindi."
        ));

        return reservation;
    }

    /**
     * Assigns an AVAILABLE physical copy to a pending reservation (staff operation).
     */
    public ReservationTransaction assignCopyToReservation(String reservationId, String bookCopyId, String staffId) {
        ReservationTransaction reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Rezervasyon bulunamadi."));
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new IllegalStateException("Yalnizca sirada bekleyen (PENDING) rezervasyonlara kopya atanabilir.");
        }

        BookCopy copy = bookCopyRepository.findById(bookCopyId)
                .orElseThrow(() -> new IllegalArgumentException("Kitap kopyasi bulunamadi."));
        if (!copy.getBookId().equals(reservation.getBookId())) {
            throw new IllegalArgumentException("Secilen kopya rezervasyondaki kitaba ait degil.");
        }

        // STATE PATTERN: AVAILABLE -> RESERVED
        copy.reserve();
        bookCopyRepository.update(copy);

        int holdDays = configManager.getReservationHoldDays();
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(holdDays);
        reservation.assignCopy(copy.getId(), expiresAt);
        reservationRepository.update(reservation);

        eventManager.notifyObservers(new LibraryEvent(
                EventType.RESERVATION_READY,
                staffId,
                reservation.getMemberId(),
                "RESERVATION",
                reservation.getId(),
                reservation.getBookId(),
                copy.getId(),
                "Rezervasyonunuz Icin Kopya Ayrildi",
                "'" + reservation.getBookTitle() + "' kitabi icin " + copy.getBarcode()
                        + " barkodlu kopya ayrildi. Son teslim alma tarihi: " + expiresAt.format(DATE_FMT)
        ));

        return reservation;
    }

    /**
     * Cancels a reservation: if a copy was assigned, hands it to the next waiting member or returns it to AVAILABLE.
     */
    public void cancelReservation(String reservationId, String actorId, boolean isStaff) {
        ReservationTransaction reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Rezervasyon bulunamadi."));
        if (!isStaff && !reservation.getMemberId().equals(actorId)) {
            throw new SecurityException("Yalnizca kendi rezervasyonunuzu iptal edebilirsiniz.");
        }

        String freedCopyId = reservation.getAssignedCopyId();
        reservation.markCancelled();
        reservation.setAssignedCopyId(null);
        reservationRepository.update(reservation);

        if (freedCopyId != null) {
            Optional<BookCopy> copyOpt = bookCopyRepository.findById(freedCopyId);
            if (copyOpt.isPresent()) {
                BookCopy copy = copyOpt.get();
                boolean hasNext = reservationRepository.hasPendingReservationForBook(copy.getBookId());
                copy.cancelReservation(hasNext);
                bookCopyRepository.update(copy);
            }
        }

        eventManager.notifyObservers(new LibraryEvent(
                EventType.RESERVATION_CANCELLED,
                actorId,
                reservation.getMemberId(),
                "RESERVATION",
                reservation.getId(),
                reservation.getBookId(),
                freedCopyId,
                "Rezervasyon Iptal Edildi",
                "'" + reservation.getBookTitle() + "' kitabi icin rezervasyon iptal edildi."
        ));
    }

    public record ReturnResult(
            LoanTransaction loan,
            int lateDays,
            BigDecimal fineAmount,
            CopyStatus newCopyStatus,
            boolean assignedToWaitingReservation
    ) {
    }
}
