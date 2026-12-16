package com.library.repository;

import com.library.config.DatabaseConnection;
import com.library.model.system.AuditLog;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AuditLogRepository {

    public void save(AuditLog log) {
        String sql = "INSERT INTO audit_logs (id, actor_user_id, action_type, entity_type, entity_id, description, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, log.getId());
            if (log.getActorUserId() != null) {
                ps.setString(2, log.getActorUserId());
            } else {
                ps.setNull(2, Types.VARCHAR);
            }
            ps.setString(3, log.getActionType());
            ps.setString(4, log.getEntityType());
            ps.setString(5, log.getEntityId());
            ps.setString(6, log.getDescription());
            ps.setTimestamp(7, Timestamp.valueOf(log.getCreatedAt() != null ? log.getCreatedAt() : LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Islem gunlugu kaydedilemedi: " + e.getMessage(), e);
        }
    }

    public List<AuditLog> findRecent(int limit) {
        String sql = "SELECT a.*, u.full_name AS actor_name "
                + "FROM audit_logs a LEFT JOIN users u ON a.actor_user_id = u.id "
                + "ORDER BY a.created_at DESC LIMIT ?";
        List<AuditLog> logs = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AuditLog log = new AuditLog(
                            rs.getString("id"),
                            rs.getString("actor_user_id"),
                            rs.getString("action_type"),
                            rs.getString("entity_type"),
                            rs.getString("entity_id"),
                            rs.getString("description"),
                            rs.getTimestamp("created_at").toLocalDateTime()
                    );
                    log.setActorName(rs.getString("actor_name") != null ? rs.getString("actor_name") : "Sistem");
                    logs.add(log);
                }
            }
            return logs;
        } catch (SQLException e) {
            throw new RuntimeException("Islem gunlugu okunamadi: " + e.getMessage(), e);
        }
    }
}
