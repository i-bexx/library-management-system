package com.library.ui.staff;

import com.library.model.book.BookCopy;
import com.library.model.transaction.ReservationTransaction;
import com.library.model.user.AbstractUser;
import com.library.service.LibraryContext;
import com.library.ui.UiUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

/**
 * Staff Reservation Management and Available Copy Assignment View.
 */
public class StaffReservationsPane extends VBox {

    private final LibraryContext context;
    private final AbstractUser staffUser;
    private final TableView<ReservationTransaction> table = new TableView<>();

    public StaffReservationsPane(LibraryContext context, AbstractUser staffUser) {
        this.context = context;
        this.staffUser = staffUser;
        setSpacing(14);

        Label header = new Label("Rezervasyon Talepleri ve Kopya Eslestirme");
        header.getStyleClass().add("section-title");

        buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        Button refreshBtn = new Button("Yenile");
        refreshBtn.getStyleClass().add("btn-secondary");
        refreshBtn.setOnAction(e -> refresh());

        Button assignBtn = new Button("Uygun Kopya Ile Eslestir (READY)");
        assignBtn.getStyleClass().add("btn-success");
        assignBtn.setOnAction(e -> handleAssignCopy());

        Button cancelBtn = new Button("Rezervasyonu Iptal Et");
        cancelBtn.getStyleClass().add("btn-danger");
        cancelBtn.setOnAction(e -> handleCancel());

        HBox bar = new HBox(10, refreshBtn, assignBtn, cancelBtn);
        bar.setAlignment(Pos.CENTER_RIGHT);

        getChildren().addAll(header, table, bar);
        refresh();
    }

    private void buildTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<ReservationTransaction, String> memberCol = new TableColumn<>("Uye");
        memberCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMemberName() + " (" + c.getValue().getMemberNumber() + ")"));

        TableColumn<ReservationTransaction, String> bookCol = new TableColumn<>("Kitap");
        bookCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookTitle()));

        TableColumn<ReservationTransaction, String> reqCol = new TableColumn<>("Talep Tarihi (FIFO)");
        reqCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatDateTime(c.getValue().getRequestDate())));

        TableColumn<ReservationTransaction, String> statusCol = new TableColumn<>("Durum");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusName()));

        TableColumn<ReservationTransaction, String> copyCol = new TableColumn<>("Ayrilan Kopya");
        copyCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getAssignedCopyBarcode() != null ? c.getValue().getAssignedCopyBarcode() : "-"));

        TableColumn<ReservationTransaction, String> expCol = new TableColumn<>("Son Teslim Alma");
        expCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatDateTime(c.getValue().getExpiresAt())));

        table.getColumns().addAll(List.of(memberCol, bookCol, reqCol, statusCol, copyCol, expCol));
    }

    private void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(context.getReservationRepository().findAll()));
        } catch (Exception ex) {
            UiUtil.showError("Hata", ex.getMessage());
        }
    }

    private void handleAssignCopy() {
        ReservationTransaction sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            UiUtil.showWarning("Secim Gerekli", "Lutfen kopya eslestirmek istediginiz rezervasyonu secin.");
            return;
        }
        try {
            List<BookCopy> available = context.getBookCatalogService().getAvailableCopiesByBook(sel.getBookId());
            if (available.isEmpty()) {
                UiUtil.showWarning("Uygun Kopya Yok",
                        "Bu kitap icin su an rafta (AVAILABLE) bos kopya bulunmuyor. Bir kopya iade edildiginde otomatik atanacaktir.");
                return;
            }
            ChoiceDialog<BookCopy> choice = new ChoiceDialog<>(available.get(0), available);
            choice.setTitle("Rezervasyona Kopya Ata");
            choice.setHeaderText("'" + sel.getBookTitle() + "' icin uygun fiziksel kopyayi secin:");
            choice.setContentText("Kopya:");

            Optional<BookCopy> picked = choice.showAndWait();
            if (picked.isPresent()) {
                context.getCirculationFacade().assignCopyToReservation(
                        sel.getId(), picked.get().getId(), staffUser.getId()
                );
                UiUtil.showInfo("Eslestirildi",
                        picked.get().getBarcode() + " kopyasi rezervasyona ayrildi (RESERVED) ve uyeye bildirim gonderildi.");
                refresh();
            }
        } catch (Exception ex) {
            UiUtil.showError("Eslestirme Hatasi", ex.getMessage());
        }
    }

    private void handleCancel() {
        ReservationTransaction sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            UiUtil.showWarning("Secim Gerekli", "Iptal edilecek rezervasyonu secin.");
            return;
        }
        try {
            context.getCirculationFacade().cancelReservation(sel.getId(), staffUser.getId(), true);
            UiUtil.showInfo("Iptal Edildi", "Rezervasyon iptal edildi ve kopya durumu guncellendi.");
            refresh();
        } catch (Exception ex) {
            UiUtil.showError("Iptal Hatasi", ex.getMessage());
        }
    }
}
