package com.library.ui.staff;

import com.library.model.transaction.LoanTransaction;
import com.library.model.user.AbstractUser;
import com.library.model.user.Member;
import com.library.service.LibraryContext;
import com.library.service.MemberManagementService;
import com.library.ui.UiUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

/**
 * Staff Member Management View (creates members via Factory Method, search, edit, and loan/fine detail view).
 */
public class StaffMembersPane extends VBox {

    private final LibraryContext context;
    private final AbstractUser staffUser;
    private final TextField searchField = new TextField();
    private final TableView<Member> table = new TableView<>();

    public StaffMembersPane(LibraryContext context, AbstractUser staffUser) {
        this.context = context;
        this.staffUser = staffUser;
        setSpacing(14);

        Label header = new Label("Uye Yonetimi");
        header.getStyleClass().add("section-title");

        searchField.setPromptText("Ad, soyad, uye numarasi veya e-posta ara...");

        Button searchBtn = new Button("Ara");
        searchBtn.getStyleClass().add("btn-primary");
        searchBtn.setOnAction(e -> refresh());

        Button addBtn = new Button("+ Yeni Uye Kaydi");
        addBtn.getStyleClass().add("btn-success");
        addBtn.setOnAction(e -> openNewMemberDialog());

        Button editBtn = new Button("Duzenle / Aktif-Pasif");
        editBtn.getStyleClass().add("btn-secondary");
        editBtn.setOnAction(e -> openEditDialog());

        Button detailBtn = new Button("Uye Detayi (Odunc & Ceza)");
        detailBtn.getStyleClass().add("btn-primary");
        detailBtn.setOnAction(e -> openDetailDialog());

        HBox topBar = new HBox(8, searchField, searchBtn, addBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        HBox bottomBar = new HBox(8, editBtn, detailBtn);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);

        getChildren().addAll(header, topBar, table, bottomBar);
        refresh();
    }

    private void buildTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Member, String> numCol = new TableColumn<>("Uye No");
        numCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUserNumber()));

        TableColumn<Member, String> nameCol = new TableColumn<>("Ad Soyad");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));

        TableColumn<Member, String> userCol = new TableColumn<>("Kullanici Adi");
        userCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));

        TableColumn<Member, String> emailCol = new TableColumn<>("E-posta");
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));

        TableColumn<Member, String> phoneCol = new TableColumn<>("Telefon");
        phoneCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));

        TableColumn<Member, String> statusCol = new TableColumn<>("Durum");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isActive() ? "Aktif" : "Pasif"));

        table.getColumns().addAll(List.of(numCol, nameCol, userCol, emailCol, phoneCol, statusCol));
    }

    private void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(
                    context.getMemberManagementService().searchMembers(staffUser, searchField.getText())
            ));
        } catch (Exception ex) {
            UiUtil.showError("Hata", ex.getMessage());
        }
    }

    private void openNewMemberDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Yeni Uye Kaydi (MemberFactory)");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField fullNameF = new TextField();
        TextField usernameF = new TextField();
        TextField emailF = new TextField();
        TextField phoneF = new TextField();
        PasswordField passF = new PasswordField();

        grid.addRow(0, new Label("Ad Soyad*:"), fullNameF);
        grid.addRow(1, new Label("Kullanici Adi*:"), usernameF);
        grid.addRow(2, new Label("E-posta*:"), emailF);
        grid.addRow(3, new Label("Telefon:"), phoneF);
        grid.addRow(4, new Label("Baslangic Sifresi*:"), passF);
        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                Member created = context.getMemberManagementService().createMember(
                        staffUser, usernameF.getText(), emailF.getText(),
                        passF.getText(), fullNameF.getText(), phoneF.getText()
                );
                UiUtil.showInfo("Uye Olusturuldu",
                        "Yeni uye basariyla kaydedildi.\nUye Numarasi: " + created.getUserNumber());
                refresh();
            } catch (Exception ex) {
                UiUtil.showError("Kayit Hatasi", ex.getMessage());
            }
        }
    }

    private void openEditDialog() {
        Member sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            UiUtil.showWarning("Secim Gerekli", "Lutfen duzenlenecek uyeyi secin.");
            return;
        }
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Uye Duzenle: " + sel.getUserNumber());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField nameF = new TextField(sel.getFullName());
        TextField emailF = new TextField(sel.getEmail());
        TextField phoneF = new TextField(sel.getPhone() != null ? sel.getPhone() : "");
        CheckBox activeChk = new CheckBox("Aktif Uyelik");
        activeChk.setSelected(sel.isActive());

        grid.addRow(0, new Label("Ad Soyad:"), nameF);
        grid.addRow(1, new Label("E-posta:"), emailF);
        grid.addRow(2, new Label("Telefon:"), phoneF);
        grid.addRow(3, new Label("Durum:"), activeChk);
        dialog.getDialogPane().setContent(grid);

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                context.getMemberManagementService().updateMember(
                        staffUser, sel, nameF.getText(), emailF.getText(), phoneF.getText(), activeChk.isSelected()
                );
                UiUtil.showInfo("Guncellendi", "Uye bilgileri guncellendi.");
                refresh();
            } catch (Exception ex) {
                UiUtil.showError("Guncelleme Hatasi", ex.getMessage());
            }
        }
    }

    private void openDetailDialog() {
        Member sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            UiUtil.showWarning("Secim Gerekli", "Detayini gormek icin bir uye secin.");
            return;
        }
        try {
            MemberManagementService.MemberDetailSummary summary =
                    context.getMemberManagementService().getMemberDetail(staffUser, sel.getId());

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Uye Detayi - " + sel.getFullName() + " (" + sel.getUserNumber() + ")");
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

            HBox stats = new HBox(10,
                    UiUtil.createStatCard("Aktif Odunc", String.valueOf(summary.activeLoans().size())),
                    UiUtil.createStatCard("Gecikmis", String.valueOf(summary.overdueCount())),
                    UiUtil.createStatCard("Toplam Ceza", UiUtil.formatMoney(summary.totalHistoricalFines()))
            );

            TableView<LoanTransaction> histTable = new TableView<>();
            histTable.setPrefWidth(720);
            histTable.setPrefHeight(280);
            histTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

            TableColumn<LoanTransaction, String> bCol = new TableColumn<>("Kitap");
            bCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookTitle()));
            TableColumn<LoanTransaction, String> cCol = new TableColumn<>("Barkod");
            cCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCopyBarcode()));
            TableColumn<LoanTransaction, String> lCol = new TableColumn<>("Odunc");
            lCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatDate(c.getValue().getLoanDate())));
            TableColumn<LoanTransaction, String> dCol = new TableColumn<>("Son Iade");
            dCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatDate(c.getValue().getDueDate())));
            TableColumn<LoanTransaction, String> rCol = new TableColumn<>("Iade");
            rCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatDate(c.getValue().getReturnDate())));
            TableColumn<LoanTransaction, String> fCol = new TableColumn<>("Ceza");
            fCol.setCellValueFactory(c -> new SimpleStringProperty(UiUtil.formatMoney(c.getValue().getFineAmount())));
            TableColumn<LoanTransaction, String> sCol = new TableColumn<>("Durum");
            sCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatusName()));

            histTable.getColumns().addAll(List.of(bCol, cCol, lCol, dCol, rCol, fCol, sCol));
            histTable.setItems(FXCollections.observableArrayList(summary.loanHistory()));

            VBox content = new VBox(12, stats, new Label("Aktif ve Gecmis Odunc Kayitlari:"), histTable);
            content.setPadding(new Insets(12));
            dialog.getDialogPane().setContent(content);
            dialog.showAndWait();
        } catch (Exception ex) {
            UiUtil.showError("Detay Hatasi", ex.getMessage());
        }
    }
}
