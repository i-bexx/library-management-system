package com.library.repository;

import com.library.config.DatabaseConnection;
import com.library.model.book.BookCopy;
import com.library.model.enums.CopyStatus;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookCopyRepository {

    public Optional<BookCopy> findById(String id) {
        String sql = "SELECT c.*, b.title AS book_title, b.author AS book_author, b.shelf_location "
                + "FROM book_copies c JOIN books b ON c.book_id = b.id WHERE c.id = ?";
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
            throw new RuntimeException("Kitap kopyasi bulunamadi: " + e.getMessage(), e);
        }
    }

    public List<BookCopy> findAll() {
        String sql = "SELECT c.*, b.title AS book_title, b.author AS book_author, b.shelf_location "
                + "FROM book_copies c JOIN books b ON c.book_id = b.id ORDER BY b.title ASC, c.barcode ASC";
        return queryList(sql, null);
    }

    public List<BookCopy> findByBookId(String bookId) {
        String sql = "SELECT c.*, b.title AS book_title, b.author AS book_author, b.shelf_location "
                + "FROM book_copies c JOIN books b ON c.book_id = b.id WHERE c.book_id = ? ORDER BY c.barcode ASC";
        return queryList(sql, bookId);
    }

    public List<BookCopy> findAvailableCopiesByBookId(String bookId) {
        String sql = "SELECT c.*, b.title AS book_title, b.author AS book_author, b.shelf_location "
                + "FROM book_copies c JOIN books b ON c.book_id = b.id "
                + "WHERE c.book_id = ? AND c.status = 'AVAILABLE' ORDER BY c.barcode ASC";
        return queryList(sql, bookId);
    }

    public List<BookCopy> findLoanableCopies() {
        String sql = "SELECT c.*, b.title AS book_title, b.author AS book_author, b.shelf_location "
                + "FROM book_copies c JOIN books b ON c.book_id = b.id "
                + "WHERE c.status IN ('AVAILABLE', 'RESERVED') ORDER BY b.title ASC, c.barcode ASC";
        return queryList(sql, null);
    }

    public void save(BookCopy copy) {
        String sql = "INSERT INTO book_copies (id, book_id, barcode, status, condition_notes, created_at, updated_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        LocalDateTime now = LocalDateTime.now();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, copy.getId());
            ps.setString(2, copy.getBookId());
            ps.setString(3, copy.getBarcode());
            ps.setString(4, copy.getStatus().name());
            ps.setString(5, copy.getConditionNotes());
            ps.setTimestamp(6, Timestamp.valueOf(now));
            ps.setTimestamp(7, Timestamp.valueOf(now));
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException("Bu barkod numarasi zaten kayitli.");
            }
            throw new RuntimeException("Kitap kopyasi kaydedilemedi: " + e.getMessage(), e);
        }
    }

    public void update(BookCopy copy) {
        String sql = "UPDATE book_copies SET status = ?, condition_notes = ?, updated_at = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, copy.getStatus().name());
            ps.setString(2, copy.getConditionNotes());
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(4, copy.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Kitap kopyasi guncellenemedi: " + e.getMessage(), e);
        }
    }

    public void delete(String copyId) {
        String sql = "DELETE FROM book_copies WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, copyId);
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new IllegalStateException("Odunc gecmisi bulunan fiziksel kopya silinemez.");
            }
            throw new RuntimeException("Kopya silinemedi: " + e.getMessage(), e);
        }
    }

    private List<BookCopy> queryList(String sql, String param) {
        List<BookCopy> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Kopyalar listelenemedi: " + e.getMessage(), e);
        }
    }

    private BookCopy mapRow(ResultSet rs) throws SQLException {
        BookCopy copy = new BookCopy(
                rs.getString("id"),
                rs.getString("book_id"),
                rs.getString("barcode"),
                CopyStatus.valueOf(rs.getString("status")),
                rs.getString("condition_notes")
        );
        copy.setBookTitle(rs.getString("book_title"));
        copy.setBookAuthor(rs.getString("book_author"));
        copy.setShelfLocation(rs.getString("shelf_location"));
        Timestamp created = rs.getTimestamp("created_at");
        Timestamp updated = rs.getTimestamp("updated_at");
        if (created != null) copy.setCreatedAt(created.toLocalDateTime());
        if (updated != null) copy.setUpdatedAt(updated.toLocalDateTime());
        return copy;
    }
}
