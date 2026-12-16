package com.library.model.book;

/**
 * DTO carrying catalog book details alongside aggregated physical copy counts for search results.
 */
public class BookSearchResult {

    private final Book book;
    private final int totalCopies;
    private final int loanedCopies;
    private final int availableCopies;
    private final int reservedCopies;

    public BookSearchResult(Book book, int totalCopies, int loanedCopies, int availableCopies, int reservedCopies) {
        this.book = book;
        this.totalCopies = totalCopies;
        this.loanedCopies = loanedCopies;
        this.availableCopies = availableCopies;
        this.reservedCopies = reservedCopies;
    }

    public Book getBook() { return book; }
    public int getTotalCopies() { return totalCopies; }
    public int getLoanedCopies() { return loanedCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public int getReservedCopies() { return reservedCopies; }
}
