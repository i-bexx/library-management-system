package com.library.ui.member;

import com.library.model.transaction.LoanTransaction;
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
 * Uyenin tum gecmis odunc ve iade islemlerini goruntuleme ekrani.
 */
public class MemberHistoryPane extends VBox {

    private final LibraryContext context;
    private final AbstractUser currentUser;
    private final TableView<LoanTransaction> table = new TableView<>();

    public MemberHistoryPane(LibraryContext context, AbstractUser currentUser) {
        this.context = context;
        this.currentUser = currentUser;
        setSpacing(14);

        Label header = new Label("Odunc ve Iade Gecmisim");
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

        TableColumn<LoanTransaction, String> bookCol = new TableColumn<>("Kitap");
        bookCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookTitle()));

        TableColumn<LoanTransaction, String> barcodeCol = new TableColumn<>("Barkod");
        barcodeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCopyBarcode()));

        TableColumn<LoanTransaction, String> loanCol = new TableColumn<>("Odunc Tarihi");
        loanCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatDate(c.getValue().getLoanDate())));

        TableColumn<LoanTransaction, String> dueCol = new TableColumn<>("Son Iade");
        dueCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatDate(c.getValue().getDueDate())));

        TableColumn<LoanTransaction, String> retCol = new TableColumn<>("Iade Tarihi");
        retCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatDate(c.getValue().getReturnDate())));

        TableColumn<LoanTransaction, String> lateCol = new TableColumn<>("Gecikme");
        lateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLateDays() + " gun"));

        TableColumn<LoanTransaction, String> fineCol = new TableColumn<>("Ceza");
        fineCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatMoney(c.getValue().getFineAmount())));

        TableColumn<LoanTransaction, String> statusCol = new TableColumn<>("Durum");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusName()));

        table.getColumns().addAll(List.of(bookCol, barcodeCol, loanCol, dueCol, retCol, lateCol, fineCol, statusCol));
    }

    private void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(
                    context.getLoanRepository().findLoanHistoryByMember(currentUser.getId())
            ));
        } catch (Exception ex) {
            UiUtil.showError("Hata", ex.getMessage());
        }
    }
}
