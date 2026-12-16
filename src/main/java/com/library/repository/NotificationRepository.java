package com.library.repository;

import com.library.config.DatabaseConnection;
import com.library.model.enums.NotificationType;
import com.library.model.system.Notification;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificationRepository {

    public void save(Notification notification) {
        String sql = "INSERT INTO notifications (id, user_id, title, message, notification_type, is_read, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, notification.getId());
            ps.setString(2, notification.getUserId());
            ps.setString(3, notification.getTitle());
            ps.setString(4, notification.getMessage());
            ps.setString(5, notification.getNotificationType().name());
            ps.setBoolean(6, notification.isRead());
            ps.setTimestamp(7, Timestamp.valueOf(notification.getCreatedAt() != null ? notification.getCreatedAt() : LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Bildirim kaydedilemedi: " + e.getMessage(), e);
        }
    }

    public List<Notification> findByUserId(String userId) {
        String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC";
        List<Notification> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Notification(
                            rs.getString("id"),
                            rs.getString("user_id"),
                            rs.getString("title"),
                            rs.getString("message"),
                            NotificationType.valueOf(rs.getString("notification_type")),
                            rs.getBoolean("is_read"),
                            rs.getTimestamp("created_at").toLocalDateTime()
                    ));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Bildirimler okunamadi: " + e.getMessage(), e);
        }
    }

    public int countUnreadByUserId(String userId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = FALSE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Okunmamis bildirim sayisi okunamadi: " + e.getMessage(), e);
        }
    }

    public void markAsRead(String notificationId, String ownerUserId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, notificationId);
            ps.setString(2, ownerUserId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Bildirim okundu isaretlenemedi: " + e.getMessage(), e);
        }
    }

    public void markAllAsRead(String ownerUserId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ownerUserId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Bildirimler okundu isaretlenemedi: " + e.getMessage(), e);
        }
    }
}
