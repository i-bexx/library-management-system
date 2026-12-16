package com.library.repository;

import com.library.config.DatabaseConnection;
import com.library.model.enums.ReservationStatus;
import com.library.model.transaction.ReservationTransaction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReservationRepository {

    private static final String BASE_SELECT =
            "SELECT r.*, u.full_name AS member_name, u.user_number AS member_number, "
                    + "b.title AS book_title, c.barcode AS assigned_copy_barcode "
                    + "FROM reservations r "
                    + "JOIN users u ON r.member_id = u.id "
                    + "JOIN books b ON r.book_id = b.id "
                    + "LEFT JOIN book_copies c ON r.assigned_copy_id = c.id ";

    public Optional<ReservationTransaction> findById(String id) {
        String sql = BASE_SELECT + "WHERE r.id = ?";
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
            throw new RuntimeException("Rezervasyon bulunamadi: " + e.getMessage(), e);
        }
    }

    public Optional<ReservationTransaction> findNextPendingByBookId(String bookId) {
        String sql = BASE_SELECT + "WHERE r.book_id = ? AND r.status = 'PENDING' ORDER BY r.request_date ASC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Bekleyen rezervasyon sorgulanamadi: " + e.getMessage(), e);
        }
    }

    public Optional<ReservationTransaction> findReadyByAssignedCopyId(String copyId) {
        String sql = BASE_SELECT + "WHERE r.assigned_copy_id = ? AND r.status = 'READY' LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, copyId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Ayrilan kopya rezervasyonu okunamadi: " + e.getMessage(), e);
        }
    }

    public boolean hasPendingReservationForBook(String bookId) {
        return findNextPendingByBookId(bookId).isPresent();
    }

    public boolean hasActiveReservationByMemberAndBook(String memberId, String bookId) {
        String sql = "SELECT COUNT(*) FROM reservations WHERE member_id = ? AND book_id = ? AND status IN ('PENDING', 'READY')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, memberId);
            ps.setString(2, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Rezervasyon kontrolu yapilamadi: " + e.getMessage(), e);
        }
    }

    public List<ReservationTransaction> findByMemberId(String memberId) {
        String sql = BASE_SELECT + "WHERE r.member_id = ? ORDER BY r.request_date DESC";
        return queryList(sql, memberId);
    }

    public List<ReservationTransaction> findAll() {
        String sql = BASE_SELECT + "ORDER BY CASE WHEN r.status IN ('PENDING', 'READY') THEN 0 ELSE 1 END, r.request_date ASC";
        return queryList(sql, null);
    }

    public void save(ReservationTransaction res) {
        String sql = "INSERT INTO reservations (id, member_id, book_id, assigned_copy_id, request_date, expires_at, status, notes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, res.getId());
            ps.setString(2, res.getMemberId());
            ps.setString(3, res.getBookId());
            if (res.getAssignedCopyId() != null) {
                ps.setString(4, res.getAssignedCopyId());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            ps.setTimestamp(5, Timestamp.valueOf(res.getRequestDate()));
            if (res.getExpiresAt() != null) {
                ps.setTimestamp(6, Timestamp.valueOf(res.getExpiresAt()));
            } else {
                ps.setNull(6, Types.TIMESTAMP);
            }
            ps.setString(7, res.getStatus().name());
            ps.setString(8, res.getNotes());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Rezervasyon olusturulamadi: " + e.getMessage(), e);
        }
    }

    public void update(ReservationTransaction res) {
        String sql = "UPDATE reservations SET assigned_copy_id = ?, expires_at = ?, status = ?, notes = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (res.getAssignedCopyId() != null) {
                ps.setString(1, res.getAssignedCopyId());
            } else {
                ps.setNull(1, Types.VARCHAR);
            }
            if (res.getExpiresAt() != null) {
                ps.setTimestamp(2, Timestamp.valueOf(res.getExpiresAt()));
            } else {
                ps.setNull(2, Types.TIMESTAMP);
            }
            ps.setString(3, res.getStatus().name());
            ps.setString(4, res.getNotes());
            ps.setString(5, res.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Rezervasyon guncellenemedi: " + e.getMessage(), e);
        }
    }

    private List<ReservationTransaction> queryList(String sql, String param) {
        List<ReservationTransaction> list = new ArrayList<>();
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
            throw new RuntimeException("Rezervasyonlar listelenemedi: " + e.getMessage(), e);
        }
    }

    private ReservationTransaction mapRow(ResultSet rs) throws SQLException {
        ReservationTransaction r = new ReservationTransaction();
        r.setId(rs.getString("id"));
        r.setMemberId(rs.getString("member_id"));
        r.setBookId(rs.getString("book_id"));
        r.setAssignedCopyId(rs.getString("assigned_copy_id"));
        r.setRequestDate(rs.getTimestamp("request_date").toLocalDateTime());
        Timestamp exp = rs.getTimestamp("expires_at");
        if (exp != null) r.setExpiresAt(exp.toLocalDateTime());
        r.setStatus(ReservationStatus.valueOf(rs.getString("status")));
        r.setNotes(rs.getString("notes"));
        r.setMemberName(rs.getString("member_name"));
        r.setMemberNumber(rs.getString("member_number"));
        r.setBookTitle(rs.getString("book_title"));
        r.setAssignedCopyBarcode(rs.getString("assigned_copy_barcode"));
        return r;
    }
}
