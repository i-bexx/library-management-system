package com.library.ui.member;

import com.library.model.system.Notification;
import com.library.model.user.AbstractUser;
import com.library.service.LibraryContext;
import com.library.ui.UiUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Observer (MemberNotificationObserver & ReservationQueueObserver) tarafindan uretilen
 * kullanici bildirimlerini goruntuleme ve okundu isaretleme ekrani.
 */
public class MemberNotificationsPane extends VBox {

    private final LibraryContext context;
    private final AbstractUser currentUser;
    private final Runnable onBadgeChanged;
    private final TableView<Notification> table = new TableView<>();

    public MemberNotificationsPane(LibraryContext context, AbstractUser currentUser, Runnable onBadgeChanged) {
        this.context = context;
        this.currentUser = currentUser;
        this.onBadgeChanged = onBadgeChanged;
        setSpacing(14);

        Label header = new Label("Bildirimlerim");
        header.getStyleClass().add("section-title");

        buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        Button markReadBtn = new Button("Seciliyi Okundu Isaretle");
        markReadBtn.getStyleClass().add("btn-primary");
        markReadBtn.setOnAction(e -> {
            Notification sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) {
                context.getNotificationRepository().markAsRead(sel.getId(), currentUser.getId());
                refresh();
            }
        });

        Button markAllBtn = new Button("Tumunu Okundu Isaretle");
        markAllBtn.getStyleClass().add("btn-secondary");
        markAllBtn.setOnAction(e -> {
            context.getNotificationRepository().markAllAsRead(currentUser.getId());
            refresh();
        });

        HBox bar = new HBox(10, markReadBtn, markAllBtn);
        bar.setAlignment(Pos.CENTER_RIGHT);

        getChildren().addAll(header, table, bar);
        refresh();
    }

    private void buildTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Notification, String> statusCol = new TableColumn<>("Durum");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isRead() ? "Okundu" : "YENI"));
        statusCol.setMaxWidth(90);

        TableColumn<Notification, String> titleCol = new TableColumn<>("Baslik");
        titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));

        TableColumn<Notification, String> msgCol = new TableColumn<>("Mesaj");
        msgCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMessage()));

        TableColumn<Notification, String> dateCol = new TableColumn<>("Tarih");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatDateTime(c.getValue().getCreatedAt())));
        dateCol.setMaxWidth(150);

        table.getColumns().addAll(List.of(statusCol, titleCol, msgCol, dateCol));
    }

    private void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(
                    context.getNotificationRepository().findByUserId(currentUser.getId())
            ));
            if (onBadgeChanged != null) {
                onBadgeChanged.run();
            }
        } catch (Exception ex) {
            UiUtil.showError("Hata", ex.getMessage());
        }
    }
}
