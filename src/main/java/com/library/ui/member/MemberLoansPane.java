package com.library.ui.member;

import com.library.config.LibraryConfigManager;
import com.library.model.transaction.LoanTransaction;
import com.library.model.user.AbstractUser;
import com.library.pattern.strategy.FineCalculationStrategy;
import com.library.service.LibraryContext;
import com.library.ui.UiUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Uyenin mevcut aktif odunc kitaplari, gecikme gunleri ve tahmini gecikme cezalari.
 */
public class MemberLoansPane extends VBox {

    private final LibraryContext context;
    private final AbstractUser currentUser;
    private final TableView<LoanTransaction> table = new TableView<>();
    private final HBox statsBar = new HBox(12);

    public MemberLoansPane(LibraryContext context, AbstractUser currentUser) {
        this.context = context;
        this.currentUser = currentUser;
        setSpacing(14);

        Label header = new Label("Aktif Odunc Kitaplarim ve Gecikme Cezalari");
        header.getStyleClass().add("section-title");

        Button refreshBtn = new Button("Yenile");
        refreshBtn.getStyleClass().add("btn-secondary");
        refreshBtn.setOnAction(e -> refresh());

        buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(header, statsBar, refreshBtn, table);
        refresh();
    }

    private void buildTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<LoanTransaction, String> bookCol = new TableColumn<>("Kitap Adi");
        bookCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookTitle()));

        TableColumn<LoanTransaction, String> barcodeCol = new TableColumn<>("Kopya Barkodu");
        barcodeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCopyBarcode()));

        TableColumn<LoanTransaction, String> loanDateCol = new TableColumn<>("Odunc Tarihi");
        loanDateCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatDate(c.getValue().getLoanDate())));

        TableColumn<LoanTransaction, String> dueDateCol = new TableColumn<>("Son Iade Tarihi");
        dueDateCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatDate(c.getValue().getDueDate())));

        TableColumn<LoanTransaction, String> statusCol = new TableColumn<>("Durum");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusName()));

        TableColumn<LoanTransaction, String> lateCol = new TableColumn<>("Gecikme (Gun)");
        lateCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(c.getValue().calculateCurrentLateDays(LocalDateTime.now()))));

        TableColumn<LoanTransaction, String> fineCol = new TableColumn<>("Guncel Ceza");
        fineCol.setCellValueFactory(c -> {
            int lateDays = c.getValue().calculateCurrentLateDays(LocalDateTime.now());
            LibraryConfigManager cfg = LibraryConfigManager.getInstance();
            FineCalculationStrategy strategy = cfg.getFineStrategy();
            BigDecimal fine = strategy.calculateFine(lateDays, cfg.getDailyFineAmount());
            return new SimpleStringProperty(UiUtil.formatMoney(fine));
        });

        table.getColumns().addAll(List.of(bookCol, barcodeCol, loanDateCol, dueDateCol, statusCol, lateCol, fineCol));
    }

    private void refresh() {
        try {
            List<LoanTransaction> loans = context.getLoanRepository().findActiveLoansByMember(currentUser.getId());
            table.setItems(FXCollections.observableArrayList(loans));

            LocalDateTime now = LocalDateTime.now();
            LibraryConfigManager cfg = LibraryConfigManager.getInstance();
            long overdueCount = loans.stream().filter(l -> l.isOverdue(now)).count();
            BigDecimal totalFine = loans.stream()
                    .map(l -> cfg.getFineStrategy().calculateFine(l.calculateCurrentLateDays(now), cfg.getDailyFineAmount()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            statsBar.getChildren().setAll(
                    UiUtil.createStatCard("Aktif Odunc / Limit", loans.size() + " / " + cfg.getMaxLoanBooks()),
                    UiUtil.createStatCard("Gecikmis Kitap", String.valueOf(overdueCount)),
                    UiUtil.createStatCard("Tahmini Gecikme Cezasi", UiUtil.formatMoney(totalFine))
            );
        } catch (Exception ex) {
            UiUtil.showError("Hata", ex.getMessage());
        }
    }
}
