package com.library.model.book;

import com.library.model.enums.CopyStatus;
import com.library.pattern.state.AvailableState;
import com.library.pattern.state.BookCopyState;
import com.library.pattern.state.BookCopyStateResolver;

import java.time.LocalDateTime;

/**
 * Physical book copy (STATE PATTERN Context class).
 * All state transitions are delegated to currentState without if-else or switch-case chains.
 */
public class BookCopy {

    private String id;
    private String bookId;
    private String barcode;
    private BookCopyState currentState;
    private String conditionNotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Transient joined fields for UI display
    private String bookTitle;
    private String bookAuthor;
    private String shelfLocation;

    public BookCopy() {
        this.currentState = new AvailableState();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public BookCopy(String id, String bookId, String barcode, CopyStatus status, String conditionNotes) {
        this.id = id;
        this.bookId = bookId;
        this.barcode = barcode;
        this.currentState = BookCopyStateResolver.fromStatus(status != null ? status : CopyStatus.AVAILABLE);
        this.conditionNotes = conditionNotes;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void loan() {
        currentState.loan(this);
        this.updatedAt = LocalDateTime.now();
    }

    public void returnCopy(boolean hasPendingReservation) {
        currentState.returnCopy(this, hasPendingReservation);
        this.updatedAt = LocalDateTime.now();
    }

    public void reserve() {
        currentState.reserve(this);
        this.updatedAt = LocalDateTime.now();
    }

    public void cancelReservation(boolean hasNextReservation) {
        currentState.cancelReservation(this, hasNextReservation);
        this.updatedAt = LocalDateTime.now();
    }

    public void markDamaged() {
        currentState.markDamaged(this);
        this.updatedAt = LocalDateTime.now();
    }

    public void markLost() {
        currentState.markLost(this);
        this.updatedAt = LocalDateTime.now();
    }

    public void restoreToShelf() {
        currentState.restoreToShelf(this);
        this.updatedAt = LocalDateTime.now();
    }

    public void setState(BookCopyState state) {
        if (state == null) {
            throw new IllegalArgumentException("Kopya durumu null olamaz.");
        }
        this.currentState = state;
        this.updatedAt = LocalDateTime.now();
    }

    public BookCopyState getCurrentState() {
        return currentState;
    }

    public CopyStatus getStatus() {
        return currentState.getStatus();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = bookId; }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public String getConditionNotes() { return conditionNotes; }
    public void setConditionNotes(String conditionNotes) { this.conditionNotes = conditionNotes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public String getBookAuthor() { return bookAuthor; }
    public void setBookAuthor(String bookAuthor) { this.bookAuthor = bookAuthor; }

    public String getShelfLocation() { return shelfLocation; }
    public void setShelfLocation(String shelfLocation) { this.shelfLocation = shelfLocation; }

    @Override
    public String toString() {
        String title = bookTitle != null ? bookTitle + " | " : "";
        return title + barcode + " [" + getStatus().getDisplayName() + "]";
    }
}
