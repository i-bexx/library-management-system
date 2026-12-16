package com.library.repository;

import com.library.config.DatabaseConnection;
import com.library.model.enums.UserRole;
import com.library.model.user.AbstractUser;
import com.library.model.user.Member;
import com.library.model.user.Staff;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepository {

    public Optional<AbstractUser> findByLoginIdentifier(String identifier) {
        String sql = "SELECT * FROM users WHERE LOWER(username) = LOWER(?) OR LOWER(email) = LOWER(?) OR LOWER(user_number) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, identifier);
            ps.setString(2, identifier);
            ps.setString(3, identifier);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Kullanici sorgulanirken veritabani hatasi: " + e.getMessage(), e);
        }
    }

    public Optional<AbstractUser> findById(String id) {
        String sql = "SELECT * FROM users WHERE id = ?";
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
            throw new RuntimeException("Kullanici bulunamadi: " + e.getMessage(), e);
        }
    }

    public List<Member> findAllMembers() {
        String sql = "SELECT * FROM users WHERE role = 'MEMBER' ORDER BY created_at DESC";
        List<Member> members = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                members.add((Member) mapRow(rs));
            }
            return members;
        } catch (SQLException e) {
            throw new RuntimeException("Uyeler listelenirken hata: " + e.getMessage(), e);
        }
    }

    public List<Member> searchMembers(String query) {
        if (query == null || query.isBlank()) {
            return findAllMembers();
        }
        String pattern = "%" + query.trim() + "%";
        String sql = "SELECT * FROM users WHERE role = 'MEMBER' AND ("
                + "LOWER(full_name) LIKE LOWER(?) OR "
                + "LOWER(user_number) LIKE LOWER(?) OR "
                + "LOWER(username) LIKE LOWER(?) OR "
                + "LOWER(email) LIKE LOWER(?)"
                + ") ORDER BY full_name ASC";
        List<Member> members = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    members.add((Member) mapRow(rs));
                }
            }
            return members;
        } catch (SQLException e) {
            throw new RuntimeException("Uye aramasinda hata: " + e.getMessage(), e);
        }
    }

    public void save(AbstractUser user) {
        String sql = "INSERT INTO users (id, user_number, username, email, password_hash, full_name, phone, role, department, active, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getId());
            ps.setString(2, user.getUserNumber());
            ps.setString(3, user.getUsername());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getPasswordHash());
            ps.setString(6, user.getFullName());
            ps.setString(7, user.getPhone());
            ps.setString(8, user.getRole().name());
            if (user instanceof Staff staff) {
                ps.setString(9, staff.getDepartment());
            } else {
                ps.setNull(9, Types.VARCHAR);
            }
            ps.setBoolean(10, user.isActive());
            ps.setTimestamp(11, Timestamp.valueOf(user.getCreatedAt() != null ? user.getCreatedAt() : LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException("Bu kullanici adi, e-posta veya kullanici numarasi zaten kayitli.");
            }
            throw new RuntimeException("Kullanici kaydedilemedi: " + e.getMessage(), e);
        }
    }

    public void update(AbstractUser user) {
        String sql = "UPDATE users SET email = ?, full_name = ?, phone = ?, password_hash = ?, active = ?, department = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getEmail());
            ps.setString(2, user.getFullName());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getPasswordHash());
            ps.setBoolean(5, user.isActive());
            if (user instanceof Staff staff) {
                ps.setString(6, staff.getDepartment());
            } else {
                ps.setNull(6, Types.VARCHAR);
            }
            ps.setString(7, user.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException("Bu e-posta adresi baska bir kullanici tarafindan kullaniliyor.");
            }
            throw new RuntimeException("Kullanici guncellenemedi: " + e.getMessage(), e);
        }
    }

    private AbstractUser mapRow(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String userNumber = rs.getString("user_number");
        String username = rs.getString("username");
        String email = rs.getString("email");
        String passwordHash = rs.getString("password_hash");
        String fullName = rs.getString("full_name");
        String phone = rs.getString("phone");
        UserRole role = UserRole.valueOf(rs.getString("role"));
        String department = rs.getString("department");
        boolean active = rs.getBoolean("active");
        Timestamp ts = rs.getTimestamp("created_at");
        LocalDateTime createdAt = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();

        if (role == UserRole.STAFF) {
            return new Staff(id, userNumber, username, email, passwordHash, fullName, phone, active, createdAt, department);
        }
        return new Member(id, userNumber, username, email, passwordHash, fullName, phone, active, createdAt);
    }
}
