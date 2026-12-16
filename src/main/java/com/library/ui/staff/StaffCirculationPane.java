package com.library.ui.staff;

import com.library.model.book.BookCopy;
import com.library.model.transaction.LoanTransaction;
import com.library.model.user.AbstractUser;
import com.library.model.user.Member;
import com.library.pattern.facade.LibraryCirculationFacade;
import com.library.service.LibraryContext;
import com.library.ui.UiUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Staff Loan & Return Desk (coordinates Facade, Singleton, State, Strategy, and Observer).
 */
public class StaffCirculationPane extends VBox {

    private final LibraryContext context;
    private final AbstractUser staffUser;

    private final ComboBox<Member> memberBox = new ComboBox<>();
    private final ComboBox<BookCopy> copyBox = new ComboBox<>();
    private final TableView<LoanTransaction> activeLoansTable = new TableView<>();

    public StaffCirculationPane(LibraryContext context, AbstractUser staffUser) {
        this.context = context;
        this.staffUser = staffUser;
        setSpacing(16);

        Label header = new Label("Odunc Verme ve Iade Masasi");
        header.getStyleClass().add("section-title");

        // 1. Borrow Book Card
        VBox borrowCard = new VBox(10);
        borrowCard.getStyleClass().add("card");
        borrowCard.setPadding(new Insets(16));

        Label borrowTitle = new Label("Yeni Odunc Ver");
        borrowTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

        memberBox.setPromptText("Uye secin...");
        memberBox.setPrefWidth(260);
        copyBox.setPromptText("Mevcut / Rezerve kopya secin...");
        copyBox.setPrefWidth(360);

        Button borrowBtn = new Button("Odunc Ver");
        borrowBtn.getStyleClass().add("btn-primary");
        borrowBtn.setOnAction(e -> handleBorrow());

        Button refreshBtn = new Button("Yenile");
        refreshBtn.getStyleClass().add("btn-secondary");
        refreshBtn.setOnAction(e -> refresh());

        HBox borrowRow = new HBox(10, memberBox, copyBox, borrowBtn, refreshBtn);
        borrowRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(copyBox, Priority.ALWAYS);

        borrowCard.getChildren().addAll(borrowTitle, borrowRow);

        // 2. Active Loans and Return Section
        Label activeTitle = new Label("Aktif Odunc Kayitlari");
        activeTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

        buildTable();
        VBox.setVgrow(activeLoansTable, Priority.ALWAYS);

        Button normalReturnBtn = new Button("Normal Iade Al");
        normalReturnBtn.getStyleClass().add("btn-success");
        normalReturnBtn.setOnAction(e -> handleReturn(false));

        Button damagedReturnBtn = new Button("Hasarli Iade Al");
        damagedReturnBtn.getStyleClass().add("btn-warning");
        damagedReturnBtn.setOnAction(e -> handleReturn(true));

        HBox returnActions = new HBox(10, normalReturnBtn, damagedReturnBtn);
        returnActions.setAlignment(Pos.CENTER_RIGHT);

        getChildren().addAll(header, borrowCard, activeTitle, activeLoansTable, returnActions);
        refresh();
    }

    private void buildTable() {
        activeLoansTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<LoanTransaction, String> memberCol = new TableColumn<>("Uye");
        memberCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMemberName() + " (" + c.getValue().getMemberNumber() + ")"));

        TableColumn<LoanTransaction, String> bookCol = new TableColumn<>("Kitap");
        bookCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookTitle()));

        TableColumn<LoanTransaction, String> barcodeCol = new TableColumn<>("Barkod");
        barcodeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCopyBarcode()));

        TableColumn<LoanTransaction, String> loanCol = new TableColumn<>("Odunc Tarihi");
        loanCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatDate(c.getValue().getLoanDate())));

        TableColumn<LoanTransaction, String> dueCol = new TableColumn<>("Son Iade Tarihi");
        dueCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatDate(c.getValue().getDueDate())));

        TableColumn<LoanTransaction, String> lateCol = new TableColumn<>("Gecikme");
        lateCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().calculateCurrentLateDays(LocalDateTime.now()) + " gun"));

        TableColumn<LoanTransaction, String> statusCol = new TableColumn<>("Durum");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusName()));

        activeLoansTable.getColumns().addAll(List.of(memberCol, bookCol, barcodeCol, loanCol, dueCol, lateCol, statusCol));
    }

    private void refresh() {
        try {
            memberBox.setItems(FXCollections.observableArrayList(
                    context.getMemberManagementService().getAllMembers(staffUser).stream()
                            .filter(AbstractUser::isActive).toList()
            ));
            copyBox.setItems(FXCollections.observableArrayList(
                    context.getBookCatalogService().getLoanableCopies()
            ));
            activeLoansTable.setItems(FXCollections.observableArrayList(
                    context.getLoanRepository().findActiveLoans()
            ));
        } catch (Exception ex) {
            UiUtil.showError("Yukleme Hatasi", ex.getMessage());
        }
    }

    private void handleBorrow() {
        Member member = memberBox.getValue();
        BookCopy copy = copyBox.getValue();
        if (member == null || copy == null) {
            UiUtil.showWarning("Eksik Secim", "Lutfen bir uye ve odunc verilecek kitap kopyasini secin.");
            return;
        }
        try {
            LoanTransaction loan = context.getCirculationFacade().borrowBook(
                    member.getId(), copy.getId(), staffUser.getId()
            );
            UiUtil.showInfo("Odunc Verildi",
                    member.getFullName() + " adina '" + copy.getBarcode() + "' kopyasi odunc verildi.\n"
                            + "Son iade tarihi: " + UiUtil.formatDate(loan.getDueDate()));
            refresh();
        } catch (Exception ex) {
            UiUtil.showError("Odunc Verme Hatasi", ex.getMessage());
        }
    }

    private void handleReturn(boolean isDamaged) {
        LoanTransaction selected = activeLoansTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtil.showWarning("Secim Gerekli", "Lutfen iade alinacak aktif odunc kaydini secin.");
            return;
        }
        try {
            LibraryCirculationFacade.ReturnResult res = context.getCirculationFacade()
                    .returnBook(selected.getId(), staffUser.getId(), isDamaged);

            StringBuilder msg = new StringBuilder();
            msg.append("Kitap basariyla iade alindi.\n");
            msg.append("Yeni Kopya Durumu: ").append(res.newCopyStatus().getDisplayName()).append("\n");
            msg.append("Gecikme: ").append(res.lateDays()).append(" gun\n");
            msg.append("Hesaplanan Ceza: ").append(UiUtil.formatMoney(res.fineAmount()));
            if (res.assignedToWaitingReservation()) {
                msg.append("\n\nBilgi: Bekleme listesindeki ilk uyeye otomatik rezerve ayrildi ve bildirim gonderildi!");
            }
            UiUtil.showInfo("Iade Tamamlandi", msg.toString());
            refresh();
        } catch (Exception ex) {
            UiUtil.showError("Iade Hatasi", ex.getMessage());
        }
    }
}
