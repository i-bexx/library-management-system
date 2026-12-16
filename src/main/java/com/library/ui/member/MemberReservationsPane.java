package com.library.ui.member;

import com.library.model.transaction.ReservationTransaction;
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
 * Uyenin kendi rezervasyon taleplerini goruntuleme ve iptal etme ekrani.
 */
public class MemberReservationsPane extends VBox {

    private final LibraryContext context;
    private final AbstractUser currentUser;
    private final TableView<ReservationTransaction> table = new TableView<>();

    public MemberReservationsPane(LibraryContext context, AbstractUser currentUser) {
        this.context = context;
        this.currentUser = currentUser;
        setSpacing(14);

        Label header = new Label("Rezervasyon Taleplerim");
        header.getStyleClass().add("section-title");

        buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        Button refreshBtn = new Button("Yenile");
        refreshBtn.getStyleClass().add("btn-secondary");
        refreshBtn.setOnAction(e -> refresh());

        Button cancelBtn = new Button("Secili Rezervasyonu Iptal Et");
        cancelBtn.getStyleClass().add("btn-danger");
        cancelBtn.setOnAction(e -> handleCancel());

        HBox bar = new HBox(10, refreshBtn, cancelBtn);
        bar.setAlignment(Pos.CENTER_RIGHT);

        getChildren().addAll(header, table, bar);
        refresh();
    }

    private void buildTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<ReservationTransaction, String> bookCol = new TableColumn<>("Kitap Adi");
        bookCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookTitle()));

        TableColumn<ReservationTransaction, String> reqCol = new TableColumn<>("Talep Tarihi");
        reqCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatDateTime(c.getValue().getRequestDate())));

        TableColumn<ReservationTransaction, String> statusCol = new TableColumn<>("Durum");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusName()));

        TableColumn<ReservationTransaction, String> copyCol = new TableColumn<>("Ayrilan Kopya");
        copyCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getAssignedCopyBarcode() != null ? c.getValue().getAssignedCopyBarcode() : "-"));

        TableColumn<ReservationTransaction, String> expCol = new TableColumn<>("Son Teslim Alma");
        expCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatDateTime(c.getValue().getExpiresAt())));

        table.getColumns().addAll(List.of(bookCol, reqCol, statusCol, copyCol, expCol));
    }

    private void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(
                    context.getReservationRepository().findByMemberId(currentUser.getId())
            ));
        } catch (Exception ex) {
            UiUtil.showError("Hata", ex.getMessage());
        }
    }

    private void handleCancel() {
        ReservationTransaction selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtil.showWarning("Secim Gerekli", "Lutfen iptal etmek istediginiz rezervasyonu secin.");
            return;
        }
        try {
            context.getCirculationFacade().cancelReservation(selected.getId(), currentUser.getId(), false);
            UiUtil.showInfo("Iptal Edildi", "Rezervasyonunuz iptal edildi.");
            refresh();
        } catch (Exception ex) {
            UiUtil.showError("Iptal Hatasi", ex.getMessage());
        }
    }
}
