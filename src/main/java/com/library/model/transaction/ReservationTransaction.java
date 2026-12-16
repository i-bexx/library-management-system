package com.library.model.transaction;

import com.library.model.enums.ReservationStatus;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Concrete subclass representing a book reservation transaction (extends AbstractLibraryTransaction).
 */
public class ReservationTransaction extends AbstractLibraryTransaction {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private String bookId;
    private String assignedCopyId;
    private LocalDateTime requestDate;
    private LocalDateTime expiresAt;
    private ReservationStatus status;

    // Transient joined fields for UI display
    private String memberName;
    private String memberNumber;
    private String bookTitle;
    private String assignedCopyBarcode;

    public ReservationTransaction() {
        super();
        this.requestDate = LocalDateTime.now();
        this.status = ReservationStatus.PENDING;
    }

    public ReservationTransaction(String id, String memberId, String bookId,
                                  LocalDateTime requestDate, String notes) {
        super(id, memberId, requestDate, notes);
        this.bookId = bookId;
        this.requestDate = requestDate != null ? requestDate : LocalDateTime.now();
        this.status = ReservationStatus.PENDING;
    }

    public void assignCopy(String copyId, LocalDateTime expiresAt) {
        if (copyId == null || copyId.isBlank()) {
            throw new IllegalArgumentException("Atanacak kopya ID bos olamaz.");
        }
        if (this.status != ReservationStatus.PENDING && this.status != ReservationStatus.READY) {
            throw new IllegalStateException("Yalnizca bekleyen rezervasyona kopya atanabilir.");
        }
        this.assignedCopyId = copyId;
        this.expiresAt = expiresAt;
        this.status = ReservationStatus.READY;
    }

    public void markFulfilled() {
        if (this.status != ReservationStatus.READY && this.status != ReservationStatus.PENDING) {
            throw new IllegalStateException("Gecersiz rezervasyon durumu: tamamlanamaz.");
        }
        this.status = ReservationStatus.FULFILLED;
    }

    public void markCancelled() {
        if (this.status == ReservationStatus.FULFILLED || this.status == ReservationStatus.CANCELLED) {
            throw new IllegalStateException("Tamamlanmis veya zaten iptal edilmis rezervasyon iptal edilemez.");
        }
        this.status = ReservationStatus.CANCELLED;
    }

    @Override
    public void validate() {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Rezervasyon icin uye bilgisi zorunludur.");
        }
        if (bookId == null || bookId.isBlank()) {
            throw new IllegalArgumentException("Rezervasyon icin kitap bilgisi zorunludur.");
        }
        if (requestDate == null) {
            throw new IllegalArgumentException("Talep tarihi bos olamaz.");
        }
    }

    @Override
    public String getTransactionSummary() {
        String title = bookTitle != null ? bookTitle : bookId;
        String dateText = requestDate != null ? requestDate.format(FMT) : "-";
        return "Rezervasyon [" + title + "] - " + dateText + " (" + getStatusName() + ")";
    }

    @Override
    public String getStatusName() {
        return status != null ? status.getDisplayName() : "-";
    }

    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = bookId; }

    public String getAssignedCopyId() { return assignedCopyId; }
    public void setAssignedCopyId(String assignedCopyId) { this.assignedCopyId = assignedCopyId; }

    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime requestDate) {
        this.requestDate = requestDate;
        this.createdAt = requestDate;
    }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }

    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getMemberNumber() { return memberNumber; }
    public void setMemberNumber(String memberNumber) { this.memberNumber = memberNumber; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public String getAssignedCopyBarcode() { return assignedCopyBarcode; }
    public void setAssignedCopyBarcode(String assignedCopyBarcode) { this.assignedCopyBarcode = assignedCopyBarcode; }
}
