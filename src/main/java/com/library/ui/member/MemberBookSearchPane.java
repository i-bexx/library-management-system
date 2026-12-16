package com.library.ui.member;

import com.library.model.book.BookSearchResult;
import com.library.model.user.AbstractUser;
import com.library.service.LibraryContext;
import com.library.ui.UiUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Member Book Search and Reservation Request View.
 * Displays total, loaned, and available copy counts along with shelf location in search results.
 */
public class MemberBookSearchPane extends VBox {

    private final LibraryContext context;
    private final AbstractUser currentUser;
    private final TableView<BookSearchResult> table = new TableView<>();

    private final TextField titleField = new TextField();
    private final TextField authorField = new TextField();
    private final TextField isbnField = new TextField();
    private final ComboBox<String> categoryBox = new ComboBox<>();

    public MemberBookSearchPane(LibraryContext context, AbstractUser currentUser) {
        this.context = context;
        this.currentUser = currentUser;
        setSpacing(14);

        Label header = new Label("Kitap Katalogu ve Arama");
        header.getStyleClass().add("section-title");

        titleField.setPromptText("Kitap adi...");
        authorField.setPromptText("Yazar...");
        isbnField.setPromptText("ISBN...");
        categoryBox.setPromptText("Kategori");
        categoryBox.setPrefWidth(150);
        loadCategories();

        Button searchBtn = new Button("Ara");
        searchBtn.getStyleClass().add("btn-primary");
        searchBtn.setOnAction(e -> refresh());

        Button clearBtn = new Button("Temizle");
        clearBtn.getStyleClass().add("btn-secondary");
        clearBtn.setOnAction(e -> {
            titleField.clear();
            authorField.clear();
            isbnField.clear();
            categoryBox.getSelectionModel().selectFirst();
            refresh();
        });

        HBox filterBar = new HBox(8, titleField, authorField, isbnField, categoryBox, searchBtn, clearBtn);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(titleField, Priority.ALWAYS);
        HBox.setHgrow(authorField, Priority.ALWAYS);

        buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        Button reserveBtn = new Button("Secili Kitap Icin Rezervasyon Talebi Olustur");
        reserveBtn.getStyleClass().add("btn-success");
        reserveBtn.setOnAction(e -> handleReserve());

        HBox actions = new HBox(10, reserveBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        getChildren().addAll(header, filterBar, table, actions);
        refresh();
    }

    private void loadCategories() {
        categoryBox.getItems().clear();
        categoryBox.getItems().add("Tumu");
        try {
            categoryBox.getItems().addAll(context.getBookCatalogService().getAllCategories());
        } catch (Exception ignored) {
        }
        categoryBox.getSelectionModel().selectFirst();
    }

    private void buildTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<BookSearchResult, String> titleCol = new TableColumn<>("Kitap Adi");
        titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBook().getTitle()));

        TableColumn<BookSearchResult, String> authorCol = new TableColumn<>("Yazar");
        authorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBook().getAuthor()));

        TableColumn<BookSearchResult, String> isbnCol = new TableColumn<>("ISBN");
        isbnCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBook().getIsbn()));

        TableColumn<BookSearchResult, String> catCol = new TableColumn<>("Kategori");
        catCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBook().getCategory()));

        TableColumn<BookSearchResult, String> shelfCol = new TableColumn<>("Raf / Bolum");
        shelfCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getBook().getShelfLocation() != null ? c.getValue().getBook().getShelfLocation() : "-"));

        TableColumn<BookSearchResult, Number> totalCol = new TableColumn<>("Toplam");
        totalCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getTotalCopies()));

        TableColumn<BookSearchResult, Number> loanedCol = new TableColumn<>("Oduncte");
        loanedCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getLoanedCopies()));

        TableColumn<BookSearchResult, Number> availCol = new TableColumn<>("Uygun");
        availCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getAvailableCopies()));

        table.getColumns().addAll(List.of(titleCol, authorCol, isbnCol, catCol, shelfCol, totalCol, loanedCol, availCol));
    }

    private void refresh() {
        try {
            List<BookSearchResult> results = context.getBookCatalogService().searchBooks(
                    titleField.getText(), authorField.getText(), isbnField.getText(), categoryBox.getValue()
            );
            table.setItems(FXCollections.observableArrayList(results));
        } catch (Exception ex) {
            UiUtil.showError("Arama Hatasi", ex.getMessage());
        }
    }

    private void handleReserve() {
        BookSearchResult selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtil.showWarning("Secim Gerekli", "Lutfen rezervasyon yapmak istediginiz kitabi secin.");
            return;
        }
        try {
            context.getCirculationFacade().createReservation(currentUser.getId(), selected.getBook().getId());
            UiUtil.showInfo("Rezervasyon Alindi",
                    "'" + selected.getBook().getTitle() + "' kitabi icin rezervasyon talebiniz basariyla olusturuldu.");
            refresh();
        } catch (Exception ex) {
            UiUtil.showError("Rezervasyon Hatasi", ex.getMessage());
        }
    }
}
