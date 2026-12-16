package com.library.ui;

import com.library.config.DatabaseConnection;
import com.library.model.user.AbstractUser;
import com.library.service.LibraryContext;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * Ortak Giris Ekrani (Uye ve Personel: kullanici adi, e-posta veya kullanici no + sifre).
 */
public class LoginView extends VBox {

    public LoginView(LibraryContext context, Consumer<AbstractUser> onLoginSuccess) {
        setAlignment(Pos.CENTER);
        setPadding(new Insets(36));
        getStyleClass().add("root-container");

        VBox card = new VBox(14);
        card.getStyleClass().add("card");
        card.setMaxWidth(420);
        card.setPadding(new Insets(30));

        Label title = new Label("Kutuphane Yonetim Sistemi");
        title.getStyleClass().add("app-title");

        Label subtitle = new Label("Kullanici adi, e-posta veya uye/personel numarasi ile giris yapin.");
        subtitle.getStyleClass().add("subtitle");
        subtitle.setWrapText(true);

        boolean dbOk = DatabaseConnection.testConnection();
        Label dbBadge = new Label(dbOk
                ? "PostgreSQL Baglantisi: Aktif"
                : "PostgreSQL Baglantisi Yok (config.properties kontrol edin)");
        dbBadge.getStyleClass().add(dbOk ? "badge-available" : "badge-lost");

        Label userLabel = new Label("Kullanici Adi / E-posta / Kullanici No");
        TextField identifierField = new TextField();
        identifierField.setPromptText("orn: personel1, uye1, MBR-1001 veya e-posta");

        Label passLabel = new Label("Sifre");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Sifrenizi girin");

        Label feedbackLabel = new Label();
        feedbackLabel.setWrapText(true);
        feedbackLabel.setVisible(false);
        feedbackLabel.setManaged(false);

        Button loginBtn = new Button("Giris Yap");
        loginBtn.getStyleClass().add("btn-primary");
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        Runnable doLogin = () -> {
            feedbackLabel.setVisible(false);
            feedbackLabel.setManaged(false);
            try {
                AbstractUser user = context.getAuthService().login(identifierField.getText(), passwordField.getText());
                onLoginSuccess.accept(user);
            } catch (Exception ex) {
                feedbackLabel.setText(ex.getMessage());
                feedbackLabel.getStyleClass().setAll("msg-error");
                feedbackLabel.setVisible(true);
                feedbackLabel.setManaged(true);
            }
        };

        loginBtn.setOnAction(e -> doLogin.run());
        passwordField.setOnAction(e -> doLogin.run());
        identifierField.setOnAction(e -> passwordField.requestFocus());

        Label hint = new Label("Demo Hesaplar (seed.sql):\nPersonel: personel1 / 123456  |  Uye: uye1 / 123456");
        hint.getStyleClass().add("subtitle");
        hint.setStyle("-fx-font-size: 11px; -fx-padding: 8 0 0 0;");

        card.getChildren().addAll(
                title, subtitle, dbBadge,
                userLabel, identifierField,
                passLabel, passwordField,
                feedbackLabel, loginBtn, hint
        );

        getChildren().add(card);
    }
}
