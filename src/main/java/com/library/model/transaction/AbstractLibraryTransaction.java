package com.library.model.transaction;

import java.time.LocalDateTime;

/**
 * ABSTRACT CLASS 2: Base abstract superclass for library transactions
 * (LoanTransaction and ReservationTransaction).
 */
public abstract class AbstractLibraryTransaction {

    protected String id;
    protected String memberId;
    protected LocalDateTime createdAt;
    protected String notes;

    protected AbstractLibraryTransaction() {
        this.createdAt = LocalDateTime.now();
    }

    protected AbstractLibraryTransaction(String id, String memberId, LocalDateTime createdAt, String notes) {
        this.id = id;
        this.memberId = memberId;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.notes = notes;
    }

    public abstract void validate();

    public abstract String getTransactionSummary();

    public abstract String getStatusName();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
