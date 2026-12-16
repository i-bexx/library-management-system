package com.library.ui.staff;

import com.library.model.book.Book;
import com.library.model.book.BookSearchResult;
import com.library.model.user.AbstractUser;
import com.library.service.LibraryContext;
import com.library.ui.UiUtil;
import javafx.beans.property.SimpleIntegerProperty;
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
 * Personel Kitap Katalogu CRUD ve Arama Ekrani.
 */
public class StaffBooksPane extends VBox {

    private final LibraryContext context;
    private final AbstractUser staffUser;
    private final TableView<BookSearchResult> table = new TableView<>();
    private final TextField searchTitle = new TextField();
    private final TextField searchAuthor = new TextField();
    private final TextField searchIsbn = new TextField();
    private final TextField searchCategory = new TextField();

    public StaffBooksPane(LibraryContext context, AbstractUser staffUser) {
        this.context = context;
        this.staffUser = staffUser;
        setSpacing(14);

        Label header = new Label("Kitap Katalogu Yonetimi (CRUD)");
        header.getStyleClass().add("section-title");

        searchTitle.setPromptText("Kitap adi...");
        searchAuthor.setPromptText("Yazar...");
        searchIsbn.setPromptText("ISBN...");
        searchCategory.setPromptText("Kategori...");

        Button searchBtn = new Button("Ara");
        searchBtn.getStyleClass().add("btn-primary");
        searchBtn.setOnAction(e -> refresh());

        Button addBtn = new Button("+ Yeni Kitap Ekle");
        addBtn.getStyleClass().add("btn-success");
        addBtn.setOnAction(e -> openBookDialog(null));

        Button editBtn = new Button("Duzenle");
        editBtn.getStyleClass().add("btn-secondary");
        editBtn.setOnAction(e -> {
            BookSearchResult sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                UiUtil.showWarning("Secim Gerekli", "Duzenlemek icin bir kitap secin.");
            } else {
                openBookDialog(sel.getBook());
            }
        });

        Button deleteBtn = new Button("Sil");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(e -> handleDelete());

        HBox filterBar = new HBox(8, searchTitle, searchAuthor, searchIsbn, searchCategory, searchBtn);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchTitle, Priority.ALWAYS);

        HBox actionBar = new HBox(8, addBtn, editBtn, deleteBtn);
        actionBar.setAlignment(Pos.CENTER_RIGHT);

        buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(header, filterBar, table, actionBar);
        refresh();
    }

    private void buildTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<BookSearchResult, String> isbnCol = new TableColumn<>("ISBN");
        isbnCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBook().getIsbn()));

        TableColumn<BookSearchResult, String> titleCol = new TableColumn<>("Kitap Adi");
        titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBook().getTitle()));

        TableColumn<BookSearchResult, String> authorCol = new TableColumn<>("Yazar");
        authorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBook().getAuthor()));

        TableColumn<BookSearchResult, String> pubCol = new TableColumn<>("Yayinevi");
        pubCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBook().getPublisher()));

        TableColumn<BookSearchResult, Number> yearCol = new TableColumn<>("Yil");
        yearCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getBook().getPublicationYear()));

        TableColumn<BookSearchResult, String> catCol = new TableColumn<>("Kategori");
        catCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBook().getCategory()));

        TableColumn<BookSearchResult, String> shelfCol = new TableColumn<>("Raf");
        shelfCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBook().getShelfLocation()));

        TableColumn<BookSearchResult, Number> totalCol = new TableColumn<>("Toplam");
        totalCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getTotalCopies()));

        TableColumn<BookSearchResult, Number> availCol = new TableColumn<>("Uygun");
        availCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getAvailableCopies()));

        table.getColumns().addAll(List.of(isbnCol, titleCol, authorCol, pubCol, yearCol, catCol, shelfCol, totalCol, availCol));
    }

    private void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(
                    context.getBookCatalogService().searchBooks(
                            searchTitle.getText(), searchAuthor.getText(), searchIsbn.getText(), searchCategory.getText()
                    )
            ));
        } catch (Exception ex) {
            UiUtil.showError("Hata", ex.getMessage());
        }
    }

    private void openBookDialog(Book existing) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Yeni Kitap Kaydi" : "Kitap Bilgilerini Guncelle");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField isbnF = new TextField(existing != null ? existing.getIsbn() : "");
        TextField titleF = new TextField(existing != null ? existing.getTitle() : "");
        TextField authorF = new TextField(existing != null ? existing.getAuthor() : "");
        TextField pubF = new TextField(existing != null && existing.getPublisher() != null ? existing.getPublisher() : "");
        TextField yearF = new TextField(existing != null ? String.valueOf(existing.getPublicationYear()) : "2024");
        TextField catF = new TextField(existing != null ? existing.getCategory() : "");
        TextField shelfF = new TextField(existing != null && existing.getShelfLocation() != null ? existing.getShelfLocation() : "");
        TextArea descF = new TextArea(existing != null && existing.getDescription() != null ? existing.getDescription() : "");
        descF.setPrefRowCount(3);

        grid.addRow(0, new Label("ISBN*:"), isbnF);
        grid.addRow(1, new Label("Kitap Adi*:"), titleF);
        grid.addRow(2, new Label("Yazar*:"), authorF);
        grid.addRow(3, new Label("Yayinevi:"), pubF);
        grid.addRow(4, new Label("Yayin Yili*:"), yearF);
        grid.addRow(5, new Label("Kategori*:"), catF);
        grid.addRow(6, new Label("Raf / Bolum:"), shelfF);
        grid.addRow(7, new Label("Aciklama:"), descF);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                int year = Integer.parseInt(yearF.getText().trim());
                if (existing == null) {
                    context.getBookCatalogService().createBook(
                            staffUser, isbnF.getText(), titleF.getText(), authorF.getText(),
                            pubF.getText(), year, catF.getText(), shelfF.getText(), descF.getText()
                    );
                    UiUtil.showInfo("Eklendi", "Yeni kitap kataloga eklendi.");
                } else {
                    existing.setIsbn(isbnF.getText().trim());
                    existing.setTitle(titleF.getText().trim());
                    existing.setAuthor(authorF.getText().trim());
                    existing.setPublisher(pubF.getText().trim());
                    existing.setPublicationYear(year);
                    existing.setCategory(catF.getText().trim());
                    existing.setShelfLocation(shelfF.getText().trim());
                    existing.setDescription(descF.getText().trim());
                    context.getBookCatalogService().updateBook(staffUser, existing);
                    UiUtil.showInfo("Guncellendi", "Kitap bilgileri guncellendi.");
                }
                refresh();
            } catch (NumberFormatException nfe) {
                UiUtil.showError("Gecersiz Yil", "Yayin yili gecerli bir tam sayi olmalidir.");
            } catch (Exception ex) {
                UiUtil.showError("Kayit Hatasi", ex.getMessage());
            }
        }
    }

    private void handleDelete() {
        BookSearchResult sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            UiUtil.showWarning("Secim Gerekli", "Silmek icin bir kitap secin.");
            return;
        }
        try {
            context.getBookCatalogService().deleteBook(staffUser, sel.getBook().getId());
            UiUtil.showInfo("Silindi", "Kitap katalogdan silindi.");
            refresh();
        } catch (Exception ex) {
            UiUtil.showError("Silme Hatasi", ex.getMessage());
        }
    }
}
