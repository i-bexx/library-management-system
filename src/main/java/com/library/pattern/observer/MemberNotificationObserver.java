package com.library.pattern.observer;

import com.library.model.enums.EventType;
import com.library.model.enums.NotificationType;
import com.library.model.system.Notification;
import com.library.repository.NotificationRepository;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * OBSERVER 2: Persists in-app notifications for the target member into the PostgreSQL
 * 'notifications' table whenever relevant library events occur.
 */
public class MemberNotificationObserver implements LibraryEventObserver {

    private final NotificationRepository notificationRepository;

    public MemberNotificationObserver(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void onEvent(LibraryEvent event) {
        if (event.getTargetUserId() == null || event.getTargetUserId().isBlank()) {
            return;
        }

        NotificationType notifType = switch (event.getType()) {
            case RESERVATION_READY -> NotificationType.RESERVATION_READY;
            case LOAN_CREATED, BOOK_RETURNED -> NotificationType.LOAN_INFO;
            case RESERVATION_CREATED, RESERVATION_CANCELLED -> NotificationType.GENERAL;
            default -> null;
        };

        if (notifType == null) {
            return;
        }

        String title = event.getTitle() != null && !event.getTitle().isBlank()
                ? event.getTitle()
                : "Kutuphane Bildirimi";

        Notification notification = new Notification(
                UUID.randomUUID().toString(),
                event.getTargetUserId(),
                title,
                event.getDescription(),
                notifType,
                false,
                LocalDateTime.now()
        );
        notificationRepository.save(notification);
    }
}
