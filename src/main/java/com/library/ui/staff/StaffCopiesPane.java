package com.library.ui.staff;

import com.library.model.book.Book;
import com.library.model.book.BookCopy;
import com.library.model.user.AbstractUser;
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

import java.util.List;

/**
 * Physical Book Copy Inventory and State Pattern Lifecycle Management View.
 */
public class StaffCopiesPane extends VBox {

    private final LibraryContext context;
    private final AbstractUser staffUser;
    private final ComboBox<Book> bookBox = new ComboBox<>();
    private final TextField barcodeField = new TextField();
    private final TextField noteField = new TextField();
    private final TableView<BookCopy> table = new TableView<>();

    public StaffCopiesPane(LibraryContext context, AbstractUser staffUser) {
        this.context = context;
        this.staffUser = staffUser;
        setSpacing(14);

        Label header = new Label("Fiziksel Kitap Kopyalari ve State Yonetimi");
        header.getStyleClass().add("section-title");

        VBox addCard = new VBox(10);
        addCard.getStyleClass().add("card");
        addCard.setPadding(new Insets(14));

        bookBox.setPromptText("Kitap secin...");
        bookBox.setPrefWidth(270);
        barcodeField.setPromptText("Barkod (orn: CPY-2001)");
        noteField.setPromptText("Fiziksel durum notu (opsiyonel)");

        Button addBtn = new Button("+ Kopya Ekle");
        addBtn.getStyleClass().add("btn-success");
        addBtn.setOnAction(e -> handleAddCopy());

        HBox addRow = new HBox(8, bookBox, barcodeField, noteField, addBtn);
        addRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(noteField, Priority.ALWAYS);
        addCard.getChildren().addAll(new Label("Yeni Fiziksel Kopya Ekle"), addRow);

        buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        Button damagedBtn = new Button("Hasarli Isaretle (DAMAGED)");
        damagedBtn.getStyleClass().add("btn-warning");
        damagedBtn.setOnAction(e -> applyStateAction("DAMAGED"));

        Button lostBtn = new Button("Kayip Isaretle (LOST)");
        lostBtn.getStyleClass().add("btn-danger");
        lostBtn.setOnAction(e -> applyStateAction("LOST"));

        Button restoreBtn = new Button("Rafa Geri Koy (AVAILABLE)");
        restoreBtn.getStyleClass().add("btn-success");
        restoreBtn.setOnAction(e -> applyStateAction("RESTORE"));

        Button deleteBtn = new Button("Kopyayi Sil");
        deleteBtn.getStyleClass().add("btn-secondary");
        deleteBtn.setOnAction(e -> handleDelete());

        HBox stateBar = new HBox(8, damagedBtn, lostBtn, restoreBtn, deleteBtn);
        stateBar.setAlignment(Pos.CENTER_RIGHT);

        getChildren().addAll(header, addCard, table, stateBar);
        refresh();
    }

    private void buildTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<BookCopy, String> barcodeCol = new TableColumn<>("Barkod");
        barcodeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBarcode()));

        TableColumn<BookCopy, String> bookCol = new TableColumn<>("Kitap Adi");
        bookCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookTitle()));

        TableColumn<BookCopy, String> shelfCol = new TableColumn<>("Raf");
        shelfCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getShelfLocation()));

        TableColumn<BookCopy, String> statusCol = new TableColumn<>("Durum (State)");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getStatus().name() + " (" + c.getValue().getStatus().getDisplayName() + ")"));

        TableColumn<BookCopy, String> noteCol = new TableColumn<>("Not");
        noteCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getConditionNotes() != null ? c.getValue().getConditionNotes() : ""));

        table.getColumns().addAll(List.of(barcodeCol, bookCol, shelfCol, statusCol, noteCol));
    }

    private void refresh() {
        try {
            bookBox.setItems(FXCollections.observableArrayList(context.getBookCatalogService().getAllBooks()));
            table.setItems(FXCollections.observableArrayList(context.getBookCatalogService().getAllCopies()));
        } catch (Exception ex) {
            UiUtil.showError("Hata", ex.getMessage());
        }
    }

    private void handleAddCopy() {
        Book selectedBook = bookBox.getValue();
        if (selectedBook == null) {
            UiUtil.showWarning("Secim Gerekli", "Lutfen bir kitap secin.");
            return;
        }
        try {
            context.getBookCatalogService().addCopy(
                    staffUser, selectedBook.getId(), barcodeField.getText(), noteField.getText()
            );
            barcodeField.clear();
            noteField.clear();
            UiUtil.showInfo("Eklendi", "Fiziksel kitap kopyasi eklendi (AVAILABLE).");
            refresh();
        } catch (Exception ex) {
            UiUtil.showError("Ekleme Hatasi", ex.getMessage());
        }
    }

    private void applyStateAction(String action) {
        BookCopy sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            UiUtil.showWarning("Secim Gerekli", "Lutfen durumunu guncellemek istediginiz kopyayi secin.");
            return;
        }
        try {
            switch (action) {
                case "DAMAGED" -> context.getBookCatalogService().markCopyDamaged(staffUser, sel.getId(), "Personel tarafindan hasarli isaretlendi");
                case "LOST" -> context.getBookCatalogService().markCopyLost(staffUser, sel.getId(), "Personel tarafindan kayip isaretlendi");
                case "RESTORE" -> context.getBookCatalogService().restoreCopyToShelf(staffUser, sel.getId(), "Rafa geri konuldu");
            }
            UiUtil.showInfo("Durum Guncellendi", "Kopya durumu State makinesi uzerinden basariyla guncellendi.");
            refresh();
        } catch (Exception ex) {
            UiUtil.showError("Gecersiz Durum Gecisi (State)", ex.getMessage());
        }
    }

    private void handleDelete() {
        BookCopy sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            UiUtil.showWarning("Secim Gerekli", "Silmek icin bir kopya secin.");
            return;
        }
        try {
            context.getBookCatalogService().deleteCopy(staffUser, sel.getId());
            UiUtil.showInfo("Silindi", "Kopya silindi.");
            refresh();
        } catch (Exception ex) {
            UiUtil.showError("Silme Hatasi", ex.getMessage());
        }
    }
}
