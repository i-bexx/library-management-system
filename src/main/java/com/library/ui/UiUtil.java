package com.library.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class UiUtil {

    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    public static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private UiUtil() {
    }

    public static String formatDate(LocalDateTime dt) {
        return dt != null ? dt.format(DATE_FMT) : "-";
    }

    public static String formatDateTime(LocalDateTime dt) {
        return dt != null ? dt.format(DATETIME_FMT) : "-";
    }

    public static String formatMoney(BigDecimal amount) {
        if (amount == null) {
            return "0.00 TL";
        }
        return String.format("%.2f TL", amount);
    }

    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static VBox createStatCard(String labelText, String valueText) {
        Label value = new Label(valueText);
        value.getStyleClass().add("stat-value");
        Label label = new Label(labelText);
        label.getStyleClass().add("stat-label");

        VBox card = new VBox(4, value, label);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(14, 18, 14, 18));
        card.setMinWidth(170);
        return card;
    }
}
