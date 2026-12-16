package com.library.pattern.observer;

import com.library.model.enums.EventType;

import java.time.LocalDateTime;

/**
 * Observer deseninde Subject'ten dinleyicilere iletilen olay nesnesi.
 */
public class LibraryEvent {

    private final EventType type;
    private final String actorUserId;
    private final String targetUserId;
    private final String entityType;
    private final String entityId;
    private final String bookId;
    private final String bookCopyId;
    private final String title;
    private final String description;
    private final LocalDateTime occurredAt;

    public LibraryEvent(EventType type, String actorUserId, String targetUserId,
                        String entityType, String entityId, String bookId, String bookCopyId,
                        String title, String description) {
        this.type = type;
        this.actorUserId = actorUserId;
        this.targetUserId = targetUserId;
        this.entityType = entityType;
        this.entityId = entityId;
        this.bookId = bookId;
        this.bookCopyId = bookCopyId;
        this.title = title;
        this.description = description;
        this.occurredAt = LocalDateTime.now();
    }

    public EventType getType() { return type; }
    public String getActorUserId() { return actorUserId; }
    public String getTargetUserId() { return targetUserId; }
    public String getEntityType() { return entityType; }
    public String getEntityId() { return entityId; }
    public String getBookId() { return bookId; }
    public String getBookCopyId() { return bookCopyId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
}
