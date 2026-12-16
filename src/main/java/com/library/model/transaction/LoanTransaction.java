package com.library.model.transaction;

import com.library.model.enums.LoanStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Concrete subclass representing a book loan transaction (extends AbstractLibraryTransaction).
 */
public class LoanTransaction extends AbstractLibraryTransaction {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private String staffId;
    private String bookCopyId;
    private LocalDateTime loanDate;
    private LocalDateTime dueDate;
    private LocalDateTime returnDate;
    private int lateDays;
    private BigDecimal fineAmount;
    private String fineStrategyUsed;
    private LoanStatus status;

    // Transient joined fields for UI display
    private String memberName;
    private String memberNumber;
    private String bookTitle;
    private String copyBarcode;

    public LoanTransaction() {
        super();
        this.lateDays = 0;
        this.fineAmount = BigDecimal.ZERO;
        this.status = LoanStatus.ACTIVE;
    }

    public LoanTransaction(String id, String memberId, String staffId, String bookCopyId,
                           LocalDateTime loanDate, LocalDateTime dueDate, String notes) {
        super(id, memberId, loanDate, notes);
        this.staffId = staffId;
        this.bookCopyId = bookCopyId;
        this.loanDate = loanDate != null ? loanDate : LocalDateTime.now();
        this.dueDate = dueDate;
        this.lateDays = 0;
        this.fineAmount = BigDecimal.ZERO;
        this.status = LoanStatus.ACTIVE;
    }

    public boolean isOverdue(LocalDateTime now) {
        if (status == LoanStatus.RETURNED || dueDate == null) {
            return false;
        }
        return now.isAfter(dueDate);
    }

    public int calculateCurrentLateDays(LocalDateTime now) {
        if (dueDate == null) {
            return 0;
        }
        LocalDateTime ref = returnDate != null ? returnDate : now;
        if (!ref.isAfter(dueDate)) {
            return 0;
        }
        long days = ChronoUnit.DAYS.between(dueDate.toLocalDate(), ref.toLocalDate());
        return (int) Math.max(1, days);
    }

    public void markReturned(LocalDateTime returnDate, int lateDays, BigDecimal fine, String strategyCode) {
        if (this.status == LoanStatus.RETURNED) {
            throw new IllegalStateException("Bu odunc kaydi zaten iade edilmis.");
        }
        this.returnDate = returnDate != null ? returnDate : LocalDateTime.now();
        this.lateDays = Math.max(0, lateDays);
        this.fineAmount = fine != null ? fine : BigDecimal.ZERO;
        this.fineStrategyUsed = strategyCode;
        this.status = LoanStatus.RETURNED;
    }

    @Override
    public void validate() {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Odunc isleminde uye bilgisi zorunludur.");
        }
        if (staffId == null || staffId.isBlank()) {
            throw new IllegalArgumentException("Odunc isleminde personel bilgisi zorunludur.");
        }
        if (bookCopyId == null || bookCopyId.isBlank()) {
            throw new IllegalArgumentException("Odunc isleminde fiziksel kopya zorunludur.");
        }
        if (loanDate == null || dueDate == null || dueDate.isBefore(loanDate)) {
            throw new IllegalArgumentException("Son iade tarihi odunc tarihinden once olamaz.");
        }
    }

    @Override
    public String getTransactionSummary() {
        String title = bookTitle != null ? bookTitle : bookCopyId;
        String dateText = loanDate != null ? loanDate.format(FMT) : "-";
        return "Odunc [" + title + "] - " + dateText + " (" + getStatusName() + ")";
    }

    @Override
    public String getStatusName() {
        if (status == LoanStatus.ACTIVE && isOverdue(LocalDateTime.now())) {
            return LoanStatus.OVERDUE.getDisplayName();
        }
        return status != null ? status.getDisplayName() : "-";
    }

    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }

    public String getBookCopyId() { return bookCopyId; }
    public void setBookCopyId(String bookCopyId) { this.bookCopyId = bookCopyId; }

    public LocalDateTime getLoanDate() { return loanDate; }
    public void setLoanDate(LocalDateTime loanDate) {
        this.loanDate = loanDate;
        this.createdAt = loanDate;
    }

    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }

    public LocalDateTime getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDateTime returnDate) { this.returnDate = returnDate; }

    public int getLateDays() { return lateDays; }
    public void setLateDays(int lateDays) { this.lateDays = lateDays; }

    public BigDecimal getFineAmount() { return fineAmount; }
    public void setFineAmount(BigDecimal fineAmount) { this.fineAmount = fineAmount; }

    public String getFineStrategyUsed() { return fineStrategyUsed; }
    public void setFineStrategyUsed(String fineStrategyUsed) { this.fineStrategyUsed = fineStrategyUsed; }

    public LoanStatus getStatus() { return status; }
    public void setStatus(LoanStatus status) { this.status = status; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getMemberNumber() { return memberNumber; }
    public void setMemberNumber(String memberNumber) { this.memberNumber = memberNumber; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public String getCopyBarcode() { return copyBarcode; }
    public void setCopyBarcode(String copyBarcode) { this.copyBarcode = copyBarcode; }
}
