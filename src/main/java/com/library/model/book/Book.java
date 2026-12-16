package com.library.model.book;

import java.time.LocalDateTime;

/**
 * Kitap katalog kaydi. Fiziksel kopyalar BookCopy sinifi ile ayri yonetilir.
 */
public class Book {

    private String id;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private int publicationYear;
    private String category;
    private String shelfLocation;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Book() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Book(String id, String isbn, String title, String author, String publisher,
                int publicationYear, String category, String shelfLocation, String description) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.publicationYear = publicationYear;
        this.category = category;
        this.shelfLocation = shelfLocation;
        this.description = description;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void validate() {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN alani zorunludur.");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Kitap adi zorunludur.");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Yazar adi zorunludur.");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Kategori alani zorunludur.");
        }
        if (publicationYear < 1000 || publicationYear > 2100) {
            throw new IllegalArgumentException("Yayin yili 1000 ile 2100 arasinda olmalidir.");
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public int getPublicationYear() { return publicationYear; }
    public void setPublicationYear(int publicationYear) { this.publicationYear = publicationYear; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getShelfLocation() { return shelfLocation; }
    public void setShelfLocation(String shelfLocation) { this.shelfLocation = shelfLocation; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return title + " - " + author + " (" + isbn + ")";
    }
}
