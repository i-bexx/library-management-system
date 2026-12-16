package com.library.repository;

import com.library.config.DatabaseConnection;
import com.library.model.enums.LoanStatus;
import com.library.model.transaction.LoanTransaction;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanRepository {

    private static final String BASE_SELECT =
            "SELECT l.*, u.full_name AS member_name, u.user_number AS member_number, "
                    + "b.title AS book_title, c.barcode AS copy_barcode "
                    + "FROM loans l "
                    + "JOIN users u ON l.member_id = u.id "
                    + "JOIN book_copies c ON l.book_copy_id = c.id "
                    + "JOIN books b ON c.book_id = b.id ";

    public Optional<LoanTransaction> findActiveLoanById(String loanId) {
        String sql = BASE_SELECT + "WHERE l.id = ? AND l.status IN ('ACTIVE', 'OVERDUE')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Aktif odunc kaydi bulunamadi: " + e.getMessage(), e);
        }
    }

    public int countActiveLoansByMember(String memberId) {
        String sql = "SELECT COUNT(*) FROM loans WHERE member_id = ? AND status IN ('ACTIVE', 'OVERDUE')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Aktif odunc sayisi alinamadi: " + e.getMessage(), e);
        }
    }

    public boolean hasActiveLoanForBook(String memberId, String bookId) {
        String sql = "SELECT COUNT(*) FROM loans l "
                + "JOIN book_copies c ON l.book_copy_id = c.id "
                + "WHERE l.member_id = ? AND c.book_id = ? AND l.status IN ('ACTIVE', 'OVERDUE')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, memberId);
            ps.setString(2, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Kitap odunc kontrolu yapilamadi: " + e.getMessage(), e);
        }
    }

    public List<LoanTransaction> findActiveLoans() {
        String sql = BASE_SELECT + "WHERE l.status IN ('ACTIVE', 'OVERDUE') ORDER BY l.due_date ASC";
        return queryList(sql, null);
    }

    public List<LoanTransaction> findActiveLoansByMember(String memberId) {
        String sql = BASE_SELECT + "WHERE l.member_id = ? AND l.status IN ('ACTIVE', 'OVERDUE') ORDER BY l.due_date ASC";
        return queryList(sql, memberId);
    }

    public List<LoanTransaction> findLoanHistoryByMember(String memberId) {
        String sql = BASE_SELECT + "WHERE l.member_id = ? ORDER BY l.loan_date DESC";
        return queryList(sql, memberId);
    }

    public List<LoanTransaction> findAllLoans() {
        String sql = BASE_SELECT + "ORDER BY l.loan_date DESC";
        return queryList(sql, null);
    }

    public void save(LoanTransaction loan) {
        String sql = "INSERT INTO loans (id, member_id, staff_id, book_copy_id, loan_date, due_date, "
                + "return_date, late_days, fine_amount, fine_strategy_used, status, notes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loan.getId());
            ps.setString(2, loan.getMemberId());
            ps.setString(3, loan.getStaffId());
            ps.setString(4, loan.getBookCopyId());
            ps.setTimestamp(5, Timestamp.valueOf(loan.getLoanDate()));
            ps.setTimestamp(6, Timestamp.valueOf(loan.getDueDate()));
            if (loan.getReturnDate() != null) {
                ps.setTimestamp(7, Timestamp.valueOf(loan.getReturnDate()));
            } else {
                ps.setNull(7, Types.TIMESTAMP);
            }
            ps.setInt(8, loan.getLateDays());
            ps.setBigDecimal(9, loan.getFineAmount());
            if (loan.getFineStrategyUsed() != null) {
                ps.setString(10, loan.getFineStrategyUsed());
            } else {
                ps.setNull(10, Types.VARCHAR);
            }
            ps.setString(11, loan.getStatus().name());
            ps.setString(12, loan.getNotes());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Odunc kaydi olusturulamadi: " + e.getMessage(), e);
        }
    }

    public void update(LoanTransaction loan) {
        String sql = "UPDATE loans SET return_date = ?, late_days = ?, fine_amount = ?, "
                + "fine_strategy_used = ?, status = ?, notes = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (loan.getReturnDate() != null) {
                ps.setTimestamp(1, Timestamp.valueOf(loan.getReturnDate()));
            } else {
                ps.setNull(1, Types.TIMESTAMP);
            }
            ps.setInt(2, loan.getLateDays());
            ps.setBigDecimal(3, loan.getFineAmount());
            if (loan.getFineStrategyUsed() != null) {
                ps.setString(4, loan.getFineStrategyUsed());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            ps.setString(5, loan.getStatus().name());
            ps.setString(6, loan.getNotes());
            ps.setString(7, loan.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Odunc kaydi guncellenemedi: " + e.getMessage(), e);
        }
    }

    private List<LoanTransaction> queryList(String sql, String param) {
        List<LoanTransaction> list = new ArrayList<>();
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
            throw new RuntimeException("Odunc kayitlari okunamadi: " + e.getMessage(), e);
        }
    }

    private LoanTransaction mapRow(ResultSet rs) throws SQLException {
        LoanTransaction loan = new LoanTransaction();
        loan.setId(rs.getString("id"));
        loan.setMemberId(rs.getString("member_id"));
        loan.setStaffId(rs.getString("staff_id"));
        loan.setBookCopyId(rs.getString("book_copy_id"));
        loan.setLoanDate(rs.getTimestamp("loan_date").toLocalDateTime());
        loan.setDueDate(rs.getTimestamp("due_date").toLocalDateTime());
        Timestamp ret = rs.getTimestamp("return_date");
        if (ret != null) loan.setReturnDate(ret.toLocalDateTime());
        loan.setLateDays(rs.getInt("late_days"));
        loan.setFineAmount(rs.getBigDecimal("fine_amount"));
        loan.setFineStrategyUsed(rs.getString("fine_strategy_used"));
        LoanStatus dbStatus = LoanStatus.valueOf(rs.getString("status"));
        if (dbStatus == LoanStatus.ACTIVE && loan.getDueDate().isBefore(LocalDateTime.now())) {
            loan.setStatus(LoanStatus.OVERDUE);
        } else {
            loan.setStatus(dbStatus);
        }
        loan.setNotes(rs.getString("notes"));
        loan.setMemberName(rs.getString("member_name"));
        loan.setMemberNumber(rs.getString("member_number"));
        loan.setBookTitle(rs.getString("book_title"));
        loan.setCopyBarcode(rs.getString("copy_barcode"));
        return loan;
    }
}
