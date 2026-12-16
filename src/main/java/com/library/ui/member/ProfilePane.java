package com.library.ui.member;

import com.library.model.user.AbstractUser;
import com.library.service.LibraryContext;
import com.library.ui.UiUtil;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/**
 * Displays the user's own profile and allows updating contact details and password.
 */
public class ProfilePane extends VBox {

    public ProfilePane(LibraryContext context, AbstractUser currentUser) {
        setSpacing(14);

        Label header = new Label("Profil ve Iletisim Bilgilerim");
        header.getStyleClass().add("section-title");

        VBox card = new VBox(14);
        card.getStyleClass().add("card");
        card.setMaxWidth(520);
        card.setPadding(new Insets(22));

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(12);

        TextField numberField = new TextField(currentUser.getUserNumber());
        numberField.setDisable(true);
        TextField usernameField = new TextField(currentUser.getUsername());
        usernameField.setDisable(true);
        TextField fullNameField = new TextField(currentUser.getFullName());
        fullNameField.setDisable(true);
        TextField roleField = new TextField(currentUser.getRoleDisplayName());
        roleField.setDisable(true);

        TextField emailField = new TextField(currentUser.getEmail());
        TextField phoneField = new TextField(currentUser.getPhone() != null ? currentUser.getPhone() : "");
        PasswordField newPassField = new PasswordField();
        newPassField.setPromptText("Degistirmek istemiyorsaniz bos birakin");

        grid.addRow(0, new Label("Kullanici No:"), numberField);
        grid.addRow(1, new Label("Kullanici Adi:"), usernameField);
        grid.addRow(2, new Label("Ad Soyad:"), fullNameField);
        grid.addRow(3, new Label("Rol:"), roleField);
        grid.addRow(4, new Label("E-posta:"), emailField);
        grid.addRow(5, new Label("Telefon:"), phoneField);
        grid.addRow(6, new Label("Yeni Sifre:"), newPassField);

        Button saveBtn = new Button("Degisiklikleri Kaydet");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setOnAction(e -> {
            try {
                context.getAuthService().updateOwnProfile(
                        currentUser, emailField.getText(), phoneField.getText(), newPassField.getText()
                );
                newPassField.clear();
                UiUtil.showInfo("Guncellendi", "Profil ve iletisim bilgileriniz basariyla guncellendi.");
            } catch (Exception ex) {
                UiUtil.showError("Guncelleme Hatasi", ex.getMessage());
            }
        });

        card.getChildren().addAll(grid, saveBtn);
        getChildren().addAll(header, card);
    }
}
