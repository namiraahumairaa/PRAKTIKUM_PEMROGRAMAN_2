package Modul_7.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Region;

public class Notifikasi {

    private Notifikasi() {
    }

    public static void peringatan(String pesan) {
        tampil(Alert.AlertType.WARNING, "Peringatan", pesan);
    }

    public static void error(String pesan) {
        tampil(Alert.AlertType.ERROR, "Terjadi Kesalahan", pesan);
    }

    public static boolean konfirmasi(String pesan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle("Konfirmasi");
        alert.setHeaderText(null);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        return alert.showAndWait().filter(tombol -> tombol == ButtonType.OK).isPresent();
    }

    private static void tampil(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.showAndWait();
    }
}