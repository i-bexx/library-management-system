package com.library.ui.staff;

import com.library.config.LibraryConfigManager;
import com.library.model.user.AbstractUser;
import com.library.pattern.strategy.FineCalculationStrategy;
import com.library.pattern.strategy.FineStrategyRegistry;
import com.library.service.LibraryContext;
import com.library.ui.UiUtil;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.math.BigDecimal;

/**
 * System Settings View (manages Singleton LibraryConfigManager and Strategy FineCalculationStrategy).
 */
public class StaffSettingsPane extends VBox {

    public StaffSettingsPane(LibraryContext context, AbstractUser staffUser) {
        setSpacing(14);

        Label header = new Label("Sistem Ayarlari ve Ceza Stratejisi (Singleton + Strategy)");
        header.getStyleClass().add("section-title");

        VBox card = new VBox(16);
        card.getStyleClass().add("card");
        card.setMaxWidth(600);
        card.setPadding(new Insets(22));

        LibraryConfigManager cfg = LibraryConfigManager.getInstance();

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(12);

        TextField maxBooksF = new TextField(String.valueOf(cfg.getMaxLoanBooks()));
        TextField durationF = new TextField(String.valueOf(cfg.getLoanDurationDays()));
        TextField dailyFineF = new TextField(cfg.getDailyFineAmount().toPlainString());
        TextField holdDaysF = new TextField(String.valueOf(cfg.getReservationHoldDays()));

        ComboBox<FineCalculationStrategy> strategyBox = new ComboBox<>(
                FXCollections.observableArrayList(FineStrategyRegistry.getAll())
        );
        strategyBox.setPrefWidth(320);
        strategyBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(FineCalculationStrategy s) {
                return s != null ? s.getDisplayName() + " [" + s.getStrategyCode() + "]" : "";
            }

            @Override
            public FineCalculationStrategy fromString(String s) {
                return null;
            }
        });
        strategyBox.setValue(cfg.getFineStrategy());

        grid.addRow(0, new Label("Maksimum Odunc Kitap Sayisi:"), maxBooksF);
        grid.addRow(1, new Label("Varsayilan Odunc Suresi (Gun):"), durationF);
        grid.addRow(2, new Label("Gunluk Gecikme Cezasi (TL):"), dailyFineF);
        grid.addRow(3, new Label("Rezervasyon Tutma Suresi (Gun):"), holdDaysF);
        grid.addRow(4, new Label("Aktif Ceza Stratejisi (Strategy):"), strategyBox);

        Button saveBtn = new Button("Ayarlari Kaydet (PostgreSQL + Singleton)");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setOnAction(e -> {
            try {
                int maxBooks = Integer.parseInt(maxBooksF.getText().trim());
                int duration = Integer.parseInt(durationF.getText().trim());
                BigDecimal dailyFine = new BigDecimal(dailyFineF.getText().trim().replace(",", "."));
                int holdDays = Integer.parseInt(holdDaysF.getText().trim());
                FineCalculationStrategy selectedStrategy = strategyBox.getValue();

                context.updateSystemSettings(
                        staffUser, maxBooks, duration, dailyFine, holdDays, selectedStrategy.getStrategyCode()
                );
                UiUtil.showInfo("Kaydedildi",
                        "Sistem ayarlari hem bellek icindeki Singleton orneginde hem de PostgreSQL veritabaninda guncellendi.");
            } catch (NumberFormatException nfe) {
                UiUtil.showError("Gecersiz Deger", "Lutfen sayisal alanlara gecerli degerler girin.");
            } catch (Exception ex) {
                UiUtil.showError("Kaydetme Hatasi", ex.getMessage());
            }
        });

        card.getChildren().addAll(grid, saveBtn);
        getChildren().addAll(header, card);
    }
}
