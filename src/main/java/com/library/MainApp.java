package com.library;

import com.library.service.LibraryContext;
import com.library.ui.LoginView;
import com.library.ui.MainShellView;
import com.library.ui.SessionContext;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * PRJ-1: Kutuphane Yonetim Sistemi - JavaFX Masaustu Uygulamasi.
 */
public class MainApp extends Application {

    private Stage primaryStage;
    private LibraryContext libraryContext;
    private final SessionContext sessionContext = new SessionContext();

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.libraryContext = new LibraryContext();

        primaryStage.setTitle("Kutuphane Yonetim Sistemi - PRJ-1");
        primaryStage.setMinWidth(1080);
        primaryStage.setMinHeight(680);

        showLogin();
        primaryStage.show();
    }

    private void showLogin() {
        sessionContext.clear();
        LoginView loginView = new LoginView(libraryContext, user -> {
            sessionContext.setCurrentUser(user);
            // Giris sonrasi Singleton ayarlari veritabanindan guncel okunur
            try {
                libraryContext.getSettingsRepository().loadIntoSingleton();
            } catch (Exception ignored) {
            }
            showMainShell();
        });
        setRootScene(loginView);
    }

    private void showMainShell() {
        MainShellView shell = new MainShellView(libraryContext, sessionContext.getCurrentUser(), this::showLogin);
        setRootScene(shell);
    }

    private void setRootScene(javafx.scene.Parent root) {
        Scene scene = new Scene(root, 1240, 760);
        var cssUrl = getClass().getResource("/styles/app.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
