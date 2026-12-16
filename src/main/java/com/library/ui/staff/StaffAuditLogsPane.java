package com.library.ui.staff;

import com.library.model.system.AuditLog;
import com.library.model.user.AbstractUser;
import com.library.service.LibraryContext;
import com.library.ui.UiUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Audit Log View displaying system activity persisted to PostgreSQL by AuditLogObserver.
 */
public class StaffAuditLogsPane extends VBox {

    private final LibraryContext context;
    private final TableView<AuditLog> table = new TableView<>();

    public StaffAuditLogsPane(LibraryContext context, AbstractUser staffUser) {
        this.context = context;
        setSpacing(14);

        Label header = new Label("Islem ve Denetim Gunlugu (AuditLogObserver)");
        header.getStyleClass().add("section-title");

        Button refreshBtn = new Button("Yenile");
        refreshBtn.getStyleClass().add("btn-secondary");
        refreshBtn.setOnAction(e -> refresh());

        buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(header, refreshBtn, table);
        refresh();
    }

    private void buildTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<AuditLog, String> dateCol = new TableColumn<>("Tarih");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatDateTime(c.getValue().getCreatedAt())));

        TableColumn<AuditLog, String> actorCol = new TableColumn<>("Islemi Yapan");
        actorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getActorName()));

        TableColumn<AuditLog, String> actionCol = new TableColumn<>("Olay Turu");
        actionCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getActionType()));

        TableColumn<AuditLog, String> entityCol = new TableColumn<>("Varlik");
        entityCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEntityType()));

        TableColumn<AuditLog, String> descCol = new TableColumn<>("Aciklama");
        descCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription()));

        table.getColumns().addAll(List.of(dateCol, actorCol, actionCol, entityCol, descCol));
    }

    private void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(context.getAuditLogRepository().findRecent(150)));
        } catch (Exception ex) {
            UiUtil.showError("Hata", ex.getMessage());
        }
    }
}
