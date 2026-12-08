package Modul_7;

import Modul_7.util.DatabaseConnection;
import Modul_7.util.Notifikasi;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Cek koneksi sekali di awal agar pesan kesalahan tidak muncul berulang kali
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("Terhubung ke database: " + conn.getCatalog());
        } catch (SQLException e) {
            Notifikasi.error("Tidak dapat terhubung ke database.\n"
                    + "Pastikan MySQL sudah dijalankan dan database modul7 sudah dibuat.\n\n"
                    + e.getMessage());
            Platform.exit();
            return;
        }

        URL fxml = getClass().getResource("/Modul_7/view/MainView.fxml");
        Parent root = FXMLLoader.load(fxml);

        primaryStage.setTitle("PRAKTIKUM7");
        primaryStage.setScene(new Scene(root, 760, 560));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}