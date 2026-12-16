package com.library.ui;

import com.library.model.enums.UserRole;
import com.library.model.user.AbstractUser;
import com.library.service.LibraryContext;
import com.library.ui.member.*;
import com.library.ui.staff.*;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Rol Bazli Ana Kabuk (RBAC):
 * Giris yapan kullanicinin AbstractUser.getRole() degerine gore yalnizca yetkili sekmeleri gosterir.
 */
public class MainShellView extends BorderPane {

    private final LibraryContext context;
    private final AbstractUser currentUser;
    private final StackPane contentArea = new StackPane();
    private final List<Button> navButtons = new ArrayList<>();
    private Button notificationNavButton;

    public MainShellView(LibraryContext context, AbstractUser currentUser, Runnable onLogout) {
        this.context = context;
        this.currentUser = currentUser;

        VBox sidebar = new VBox(6);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(245);

        Label brand = new Label("Kutuphane Sistemi");
        brand.getStyleClass().add("sidebar-brand");

        Label userInfo = new Label(currentUser.getFullName() + "\n"
                + currentUser.getUserNumber() + " • " + currentUser.getRoleDisplayName());
        userInfo.getStyleClass().add("sidebar-role");
        userInfo.setWrapText(true);

        sidebar.getChildren().addAll(brand, userInfo);

        if (currentUser.getRole() == UserRole.MEMBER) {
            Button defaultBtn = addNav(sidebar, "Kitap Ara", () -> new MemberBookSearchPane(context, currentUser));
            addNav(sidebar, "Aktif Odunclerim & Ceza", () -> new MemberLoansPane(context, currentUser));
            addNav(sidebar, "Rezervasyonlarim", () -> new MemberReservationsPane(context, currentUser));
            addNav(sidebar, "Odunc & Iade Gecmisim", () -> new MemberHistoryPane(context, currentUser));
            notificationNavButton = addNav(sidebar, buildNotifLabel(), () -> new MemberNotificationsPane(context, currentUser, this::refreshNotificationBadge));
            addNav(sidebar, "Profilim", () -> new ProfilePane(context, currentUser));
            selectNav(defaultBtn, () -> new MemberBookSearchPane(context, currentUser));
        } else {
            Button defaultBtn = addNav(sidebar, "Odunc & Iade Masasi", () -> new StaffCirculationPane(context, currentUser));
            addNav(sidebar, "Kitap Katalogu", () -> new StaffBooksPane(context, currentUser));
            addNav(sidebar, "Fiziksel Kopya Envanteri", () -> new StaffCopiesPane(context, currentUser));
            addNav(sidebar, "Uye Yonetimi", () -> new StaffMembersPane(context, currentUser));
            addNav(sidebar, "Rezervasyon Yonetimi", () -> new StaffReservationsPane(context, currentUser));
            addNav(sidebar, "Sistem Ayarlari", () -> new StaffSettingsPane(context, currentUser));
            addNav(sidebar, "Islem Gunlugu", () -> new StaffAuditLogsPane(context, currentUser));
            notificationNavButton = addNav(sidebar, buildNotifLabel(), () -> new MemberNotificationsPane(context, currentUser, this::refreshNotificationBadge));
            addNav(sidebar, "Profilim", () -> new ProfilePane(context, currentUser));
            selectNav(defaultBtn, () -> new StaffCirculationPane(context, currentUser));
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Cikis Yap");
        logoutBtn.getStyleClass().add("nav-button-logout");
        logoutBtn.setOnAction(e -> onLogout.run());

        sidebar.getChildren().addAll(spacer, logoutBtn);

        contentArea.setPadding(new Insets(22));
        contentArea.getStyleClass().add("root-container");

        setLeft(sidebar);
        setCenter(contentArea);
    }

    private Button addNav(VBox sidebar, String text, Supplier<Node> viewFactory) {
        Button btn = new Button(text);
        btn.getStyleClass().add("nav-button");
        btn.setOnAction(e -> selectNav(btn, viewFactory));
        navButtons.add(btn);
        sidebar.getChildren().add(btn);
        return btn;
    }

    private void selectNav(Button activeBtn, Supplier<Node> viewFactory) {
        for (Button b : navButtons) {
            b.getStyleClass().remove("nav-button-active");
        }
        if (!activeBtn.getStyleClass().contains("nav-button-active")) {
            activeBtn.getStyleClass().add("nav-button-active");
        }
        refreshNotificationBadge();
        contentArea.getChildren().setAll(viewFactory.get());
    }

    private String buildNotifLabel() {
        try {
            int unread = context.getNotificationRepository().countUnreadByUserId(currentUser.getId());
            return unread > 0 ? "Bildirimler (" + unread + ")" : "Bildirimler";
        } catch (Exception e) {
            return "Bildirimler";
        }
    }

    private void refreshNotificationBadge() {
        if (notificationNavButton != null) {
            notificationNavButton.setText(buildNotifLabel());
        }
    }
}
