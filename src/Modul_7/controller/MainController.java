package Modul_7.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Tab;

public class MainController {

    @FXML
    private Tab tabPenjualan;

    // JavaFX mengisi field ini dari <fx:include fx:id="penjualan"> pada main-view.fxml
    @FXML
    private PenjualanController penjualanController;

    @FXML
    private void initialize() {
        // Saat tab penjualan dibuka, pilihan pelanggan dan buku dimuat ulang
        tabPenjualan.setOnSelectionChanged(event -> {
            if (tabPenjualan.isSelected()) {
                penjualanController.muatData();
            }
        });
    }
}