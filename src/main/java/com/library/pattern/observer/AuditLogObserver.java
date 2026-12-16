package com.library.pattern.observer;

import com.library.model.system.AuditLog;
import com.library.repository.AuditLogRepository;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * OBSERVER 3: Persists all critical system actions into the PostgreSQL 'audit_logs' table.
 */
public class AuditLogObserver implements LibraryEventObserver {

    private final AuditLogRepository auditLogRepository;

    public AuditLogObserver(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public void onEvent(LibraryEvent event) {
        AuditLog log = new AuditLog(
                UUID.randomUUID().toString(),
                event.getActorUserId(),
                event.getType().name(),
                event.getEntityType() != null ? event.getEntityType() : "SYSTEM",
                event.getEntityId(),
                event.getDescription(),
                LocalDateTime.now()
        );
        auditLogRepository.save(log);
    }
}
