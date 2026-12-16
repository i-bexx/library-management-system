package com.library.repository;

import com.library.config.DatabaseConnection;
import com.library.model.book.Book;
import com.library.model.book.BookSearchResult;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookRepository {

    public List<BookSearchResult> searchWithCopyCounts(String title, String author, String isbn, String category) {
        StringBuilder sql = new StringBuilder(
                "SELECT b.*, "
                        + "COUNT(c.id) AS total_copies, "
                        + "COUNT(CASE WHEN c.status = 'LOANED' THEN 1 END) AS loaned_copies, "
                        + "COUNT(CASE WHEN c.status = 'AVAILABLE' THEN 1 END) AS available_copies, "
                        + "COUNT(CASE WHEN c.status = 'RESERVED' THEN 1 END) AS reserved_copies "
                        + "FROM books b "
                        + "LEFT JOIN book_copies c ON b.id = c.book_id "
                        + "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();
        if (title != null && !title.isBlank()) {
            sql.append("AND LOWER(b.title) LIKE LOWER(?) ");
            params.add("%" + title.trim() + "%");
        }
        if (author != null && !author.isBlank()) {
            sql.append("AND LOWER(b.author) LIKE LOWER(?) ");
            params.add("%" + author.trim() + "%");
        }
        if (isbn != null && !isbn.isBlank()) {
            sql.append("AND LOWER(b.isbn) LIKE LOWER(?) ");
            params.add("%" + isbn.trim() + "%");
        }
        if (category != null && !category.isBlank() && !"Tumu".equalsIgnoreCase(category.trim())) {
            sql.append("AND LOWER(b.category) LIKE LOWER(?) ");
            params.add("%" + category.trim() + "%");
        }
        sql.append("GROUP BY b.id ORDER BY b.title ASC");

        List<BookSearchResult> results = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Book book = mapRow(rs);
                    results.add(new BookSearchResult(
                            book,
                            rs.getInt("total_copies"),
                            rs.getInt("loaned_copies"),
                            rs.getInt("available_copies"),
                            rs.getInt("reserved_copies")
                    ));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new RuntimeException("Kitap aramasi sirasinda hata: " + e.getMessage(), e);
        }
    }

    public List<Book> findAll() {
        String sql = "SELECT * FROM books ORDER BY title ASC";
        List<Book> books = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                books.add(mapRow(rs));
            }
            return books;
        } catch (SQLException e) {
            throw new RuntimeException("Kitaplar listelenemedi: " + e.getMessage(), e);
        }
    }

    public List<String> findAllCategories() {
        String sql = "SELECT DISTINCT category FROM books ORDER BY category ASC";
        List<String> categories = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
            return categories;
        } catch (SQLException e) {
            throw new RuntimeException("Kategoriler okunamadi: " + e.getMessage(), e);
        }
    }

    public Optional<Book> findById(String id) {
        String sql = "SELECT * FROM books WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Kitap bulunamadi: " + e.getMessage(), e);
        }
    }

    public void save(Book book) {
        String sql = "INSERT INTO books (id, isbn, title, author, publisher, publication_year, category, shelf_location, description, created_at, updated_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        LocalDateTime now = LocalDateTime.now();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getId());
            ps.setString(2, book.getIsbn());
            ps.setString(3, book.getTitle());
            ps.setString(4, book.getAuthor());
            ps.setString(5, book.getPublisher());
            ps.setInt(6, book.getPublicationYear());
            ps.setString(7, book.getCategory());
            ps.setString(8, book.getShelfLocation());
            ps.setString(9, book.getDescription());
            ps.setTimestamp(10, Timestamp.valueOf(now));
            ps.setTimestamp(11, Timestamp.valueOf(now));
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException("Bu ISBN numarasi zaten kayitli.");
            }
            throw new RuntimeException("Kitap kaydedilemedi: " + e.getMessage(), e);
        }
    }

    public void update(Book book) {
        String sql = "UPDATE books SET isbn = ?, title = ?, author = ?, publisher = ?, publication_year = ?, "
                + "category = ?, shelf_location = ?, description = ?, updated_at = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setString(4, book.getPublisher());
            ps.setInt(5, book.getPublicationYear());
            ps.setString(6, book.getCategory());
            ps.setString(7, book.getShelfLocation());
            ps.setString(8, book.getDescription());
            ps.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(10, book.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException("Bu ISBN baska bir kitaba ait.");
            }
            throw new RuntimeException("Kitap guncellenemedi: " + e.getMessage(), e);
        }
    }

    public void delete(String bookId) {
        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bookId);
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new IllegalStateException("Fiziksel kopyasi veya rezervasyonu bulunan kitap silinemez.");
            }
            throw new RuntimeException("Kitap silinemedi: " + e.getMessage(), e);
        }
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getString("id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setPublisher(rs.getString("publisher"));
        book.setPublicationYear(rs.getInt("publication_year"));
        book.setCategory(rs.getString("category"));
        book.setShelfLocation(rs.getString("shelf_location"));
        book.setDescription(rs.getString("description"));
        Timestamp created = rs.getTimestamp("created_at");
        Timestamp updated = rs.getTimestamp("updated_at");
        if (created != null) book.setCreatedAt(created.toLocalDateTime());
        if (updated != null) book.setUpdatedAt(updated.toLocalDateTime());
        return book;
    }
}
