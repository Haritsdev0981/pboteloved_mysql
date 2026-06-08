package com.teloved;

import com.teloved.util.DatabaseConnection;
import com.teloved.util.SessionManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * TELOVED - Main Application Entry Point
 * Kelompok 5 | Telkom University
 * JavaFX 21.0.2 + MySQL via JDBC
 */
public class App extends Application {

    private static Scene scene;
    private static Stage primaryStage;

    public static final String APP_NAME = "TELOVED - Marketplace Preloved";
    public static final double WIDTH    = 1100;
    public static final double HEIGHT   = 700;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        stage.setTitle(APP_NAME);
        stage.setMinWidth(900);
        stage.setMinHeight(600);

        // Test koneksi DB sebelum memulai
        if (!DatabaseConnection.testConnection()) {
            showDBError();
            return;
        }

        scene = new Scene(loadFXML("login"), WIDTH, HEIGHT);
        loadCSS();
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    /** Navigasi ke FXML tertentu */
    public static void navigateTo(String fxmlName) throws IOException {
        scene.setRoot(loadFXML(fxmlName));
    }

    public static Parent loadFXML(String name) throws IOException {
        FXMLLoader loader = new FXMLLoader(
            App.class.getResource("/com/teloved/fxml/" + name + ".fxml")
        );
        return loader.load();
    }

    public static Stage getStage() { return primaryStage; }

    private void loadCSS() {
        var css = App.class.getResource("/com/teloved/css/style.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
    }

    private void showDBError() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.ERROR
        );
        alert.setTitle("Koneksi Database Gagal");
        alert.setHeaderText("Tidak bisa terhubung ke MySQL");
        alert.setContentText(
            "Pastikan:\n" +
            "1. MySQL Server sudah berjalan\n" +
            "2. Database 'teloved_db' sudah dibuat\n" +
            "3. Username/password di DatabaseConnection.java sudah benar\n\n" +
            "Lihat file src/main/java/com/teloved/util/DatabaseConnection.java"
        );
        alert.showAndWait();
    }

    @Override
    public void stop() {
        // Tutup koneksi MySQL saat aplikasi ditutup
        SessionManager.logout();
        DatabaseConnection.closeConnection();
    }

    public static void main(String[] args) { launch(args); }
}
