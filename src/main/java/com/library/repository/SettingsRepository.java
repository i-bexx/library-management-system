package com.library.repository;

import com.library.config.DatabaseConnection;
import com.library.config.LibraryConfigManager;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;

public class SettingsRepository {

    public void loadIntoSingleton() {
        String sql = "SELECT max_loan_books, loan_duration_days, daily_fine_amount, reservation_hold_days, active_fine_strategy "
                + "FROM system_settings WHERE id = 'DEFAULT'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                LibraryConfigManager.getInstance().applySettings(
                        rs.getInt("max_loan_books"),
                        rs.getInt("loan_duration_days"),
                        rs.getBigDecimal("daily_fine_amount"),
                        rs.getInt("reservation_hold_days"),
                        rs.getString("active_fine_strategy")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("Sistem ayarlari veritabanindan yuklenemedi: " + e.getMessage(), e);
        }
    }

    public void saveSettings(int maxLoanBooks, int loanDurationDays, BigDecimal dailyFineAmount,
                             int reservationHoldDays, String activeFineStrategy, String updatedByUserId) {
        LibraryConfigManager.getInstance().applySettings(
                maxLoanBooks, loanDurationDays, dailyFineAmount, reservationHoldDays, activeFineStrategy
        );

        String sql = "INSERT INTO system_settings (id, max_loan_books, loan_duration_days, daily_fine_amount, "
                + "reservation_hold_days, active_fine_strategy, updated_by, updated_at) "
                + "VALUES ('DEFAULT', ?, ?, ?, ?, ?, ?, ?) "
                + "ON CONFLICT (id) DO UPDATE SET "
                + "max_loan_books = EXCLUDED.max_loan_books, "
                + "loan_duration_days = EXCLUDED.loan_duration_days, "
                + "daily_fine_amount = EXCLUDED.daily_fine_amount, "
                + "reservation_hold_days = EXCLUDED.reservation_hold_days, "
                + "active_fine_strategy = EXCLUDED.active_fine_strategy, "
                + "updated_by = EXCLUDED.updated_by, "
                + "updated_at = EXCLUDED.updated_at";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maxLoanBooks);
            ps.setInt(2, loanDurationDays);
            ps.setBigDecimal(3, dailyFineAmount);
            ps.setInt(4, reservationHoldDays);
            ps.setString(5, activeFineStrategy);
            if (updatedByUserId != null) {
                ps.setString(6, updatedByUserId);
            } else {
                ps.setNull(6, Types.VARCHAR);
            }
            ps.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Sistem ayarlari kaydedilemedi: " + e.getMessage(), e);
        }
    }
}
