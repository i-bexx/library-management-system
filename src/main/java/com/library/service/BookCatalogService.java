package com.library.service;

import com.library.model.book.Book;
import com.library.model.book.BookCopy;
import com.library.model.book.BookSearchResult;
import com.library.model.enums.CopyStatus;
import com.library.model.enums.EventType;
import com.library.model.enums.Permission;
import com.library.model.user.AbstractUser;
import com.library.pattern.observer.LibraryEvent;
import com.library.pattern.observer.LibraryEventManager;
import com.library.repository.BookCopyRepository;
import com.library.repository.BookRepository;

import java.util.List;
import java.util.UUID;

/**
 * Book catalog (CRUD + search) and physical book copy inventory management service.
 */
public class BookCatalogService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final AuthService authService;
    private final LibraryEventManager eventManager;

    public BookCatalogService(BookRepository bookRepository,
                              BookCopyRepository bookCopyRepository,
                              AuthService authService,
                              LibraryEventManager eventManager) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.authService = authService;
        this.eventManager = eventManager;
    }

    public List<BookSearchResult> searchBooks(String title, String author, String isbn, String category) {
        return bookRepository.searchWithCopyCounts(title, author, isbn, category);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public List<String> getAllCategories() {
        return bookRepository.findAllCategories();
    }

    public Book createBook(AbstractUser actor, String isbn, String title, String author, String publisher,
                           int publicationYear, String category, String shelfLocation, String description) {
        authService.requirePermission(actor, Permission.MANAGE_BOOKS);
        Book book = new Book(
                UUID.randomUUID().toString(),
                isbn != null ? isbn.trim() : "",
                title != null ? title.trim() : "",
                author != null ? author.trim() : "",
                publisher != null ? publisher.trim() : "",
                publicationYear,
                category != null ? category.trim() : "",
                shelfLocation != null ? shelfLocation.trim() : "",
                description != null ? description.trim() : ""
        );
        book.validate();
        bookRepository.save(book);

        eventManager.notifyObservers(new LibraryEvent(
                EventType.BOOK_CREATED, actor.getId(), null, "BOOK", book.getId(), book.getId(), null,
                "Yeni Kitap", "Kataloga yeni kitap eklendi: " + book.getTitle() + " (" + book.getIsbn() + ")"
        ));
        return book;
    }

    public void updateBook(AbstractUser actor, Book book) {
        authService.requirePermission(actor, Permission.MANAGE_BOOKS);
        book.validate();
        bookRepository.update(book);

        eventManager.notifyObservers(new LibraryEvent(
                EventType.BOOK_UPDATED, actor.getId(), null, "BOOK", book.getId(), book.getId(), null,
                "Kitap Guncellendi", "Kitap bilgileri guncellendi: " + book.getTitle()
        ));
    }

    public void deleteBook(AbstractUser actor, String bookId) {
        authService.requirePermission(actor, Permission.MANAGE_BOOKS);
        List<BookCopy> copies = bookCopyRepository.findByBookId(bookId);
        boolean hasBusyCopy = copies.stream().anyMatch(
                c -> c.getStatus() == CopyStatus.LOANED || c.getStatus() == CopyStatus.RESERVED
        );
        if (hasBusyCopy) {
            throw new IllegalStateException("Oduncte veya rezerve kopyasi bulunan kitap silinemez.");
        }
        bookRepository.delete(bookId);
        eventManager.notifyObservers(new LibraryEvent(
                EventType.BOOK_DELETED, actor.getId(), null, "BOOK", bookId, bookId, null,
                "Kitap Silindi", "Kitap kaydi silindi (ID: " + bookId + ")"
        ));
    }

    public List<BookCopy> getAllCopies() {
        return bookCopyRepository.findAll();
    }

    public List<BookCopy> getCopiesByBook(String bookId) {
        return bookCopyRepository.findByBookId(bookId);
    }

    public List<BookCopy> getAvailableCopiesByBook(String bookId) {
        return bookCopyRepository.findAvailableCopiesByBookId(bookId);
    }

    public List<BookCopy> getLoanableCopies() {
        return bookCopyRepository.findLoanableCopies();
    }

    public BookCopy addCopy(AbstractUser actor, String bookId, String barcode, String conditionNotes) {
        authService.requirePermission(actor, Permission.MANAGE_BOOK_COPIES);
        if (bookId == null || bookId.isBlank()) {
            throw new IllegalArgumentException("Kopya eklemek icin kitap secmelisiniz.");
        }
        if (barcode == null || barcode.isBlank()) {
            throw new IllegalArgumentException("Fiziksel kopya barkodu bos olamaz.");
        }
        BookCopy copy = new BookCopy(
                UUID.randomUUID().toString(),
                bookId,
                barcode.trim(),
                CopyStatus.AVAILABLE,
                conditionNotes != null ? conditionNotes.trim() : ""
        );
        bookCopyRepository.save(copy);

        eventManager.notifyObservers(new LibraryEvent(
                EventType.COPY_STATE_CHANGED, actor.getId(), null, "BOOK_COPY", copy.getId(), bookId, copy.getId(),
                "Yeni Kopya", "Yeni fiziksel kopya eklendi: " + copy.getBarcode() + " [AVAILABLE]"
        ));
        return copy;
    }

    public void markCopyDamaged(AbstractUser actor, String copyId, String note) {
        authService.requirePermission(actor, Permission.MANAGE_BOOK_COPIES);
        BookCopy copy = bookCopyRepository.findById(copyId)
                .orElseThrow(() -> new IllegalArgumentException("Kopya bulunamadi."));
        CopyStatus oldStatus = copy.getStatus();
        copy.markDamaged();
        if (note != null && !note.isBlank()) {
            copy.setConditionNotes(note.trim());
        }
        bookCopyRepository.update(copy);
        logStateChange(actor, copy, oldStatus);
    }

    public void markCopyLost(AbstractUser actor, String copyId, String note) {
        authService.requirePermission(actor, Permission.MANAGE_BOOK_COPIES);
        BookCopy copy = bookCopyRepository.findById(copyId)
                .orElseThrow(() -> new IllegalArgumentException("Kopya bulunamadi."));
        CopyStatus oldStatus = copy.getStatus();
        copy.markLost();
        if (note != null && !note.isBlank()) {
            copy.setConditionNotes(note.trim());
        }
        bookCopyRepository.update(copy);
        logStateChange(actor, copy, oldStatus);
    }

    public void restoreCopyToShelf(AbstractUser actor, String copyId, String note) {
        authService.requirePermission(actor, Permission.MANAGE_BOOK_COPIES);
        BookCopy copy = bookCopyRepository.findById(copyId)
                .orElseThrow(() -> new IllegalArgumentException("Kopya bulunamadi."));
        CopyStatus oldStatus = copy.getStatus();
        copy.restoreToShelf();
        if (note != null && !note.isBlank()) {
            copy.setConditionNotes(note.trim());
        }
        bookCopyRepository.update(copy);
        logStateChange(actor, copy, oldStatus);
    }

    public void deleteCopy(AbstractUser actor, String copyId) {
        authService.requirePermission(actor, Permission.MANAGE_BOOK_COPIES);
        BookCopy copy = bookCopyRepository.findById(copyId)
                .orElseThrow(() -> new IllegalArgumentException("Kopya bulunamadi."));
        if (copy.getStatus() == CopyStatus.LOANED || copy.getStatus() == CopyStatus.RESERVED) {
            throw new IllegalStateException("Oduncte veya rezerve durumundaki kopya silinemez.");
        }
        bookCopyRepository.delete(copyId);
    }

    private void logStateChange(AbstractUser actor, BookCopy copy, CopyStatus oldStatus) {
        eventManager.notifyObservers(new LibraryEvent(
                EventType.COPY_STATE_CHANGED, actor.getId(), null, "BOOK_COPY", copy.getId(), copy.getBookId(), copy.getId(),
                "Kopya Durumu Guncellendi",
                copy.getBarcode() + " durumu degisti: " + oldStatus.name() + " -> " + copy.getStatus().name()
        ));
    }
}
