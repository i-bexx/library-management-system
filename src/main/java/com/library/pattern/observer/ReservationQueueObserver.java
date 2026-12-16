package com.library.pattern.observer;

import com.library.config.LibraryConfigManager;
import com.library.model.enums.EventType;
import com.library.model.enums.NotificationType;
import com.library.model.system.Notification;
import com.library.model.transaction.ReservationTransaction;
import com.library.repository.NotificationRepository;
import com.library.repository.ReservationRepository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * OBSERVER 1: When a book is returned or a reservation is cancelled, automatically assigns
 * the freed copy to the first pending member in the FIFO queue (READY) and sends a notification.
 */
public class ReservationQueueObserver implements LibraryEventObserver {

    private final ReservationRepository reservationRepository;
    private final NotificationRepository notificationRepository;

    public ReservationQueueObserver(ReservationRepository reservationRepository,
                                    NotificationRepository notificationRepository) {
        this.reservationRepository = reservationRepository;
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void onEvent(LibraryEvent event) {
        if (event.getType() != EventType.BOOK_RETURNED && event.getType() != EventType.RESERVATION_CANCELLED) {
            return;
        }
        if (event.getBookId() == null || event.getBookCopyId() == null) {
            return;
        }

        Optional<ReservationTransaction> nextPending = reservationRepository.findNextPendingByBookId(event.getBookId());
        if (nextPending.isEmpty()) {
            return;
        }

        ReservationTransaction reservation = nextPending.get();
        int holdDays = LibraryConfigManager.getInstance().getReservationHoldDays();
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(holdDays);

        reservation.assignCopy(event.getBookCopyId(), expiresAt);
        reservationRepository.update(reservation);

        String bookTitle = reservation.getBookTitle() != null ? reservation.getBookTitle() : "Rezerve ettiginiz kitap";
        Notification notif = new Notification(
                UUID.randomUUID().toString(),
                reservation.getMemberId(),
                "Rezervasyonunuz Hazir!",
                "'" + bookTitle + "' kitabi icin kopya ayrildi. Lutfen " + holdDays + " gun icinde kutuphaneden teslim aliniz.",
                NotificationType.RESERVATION_READY,
                false,
                LocalDateTime.now()
        );
        notificationRepository.save(notif);
    }
}
