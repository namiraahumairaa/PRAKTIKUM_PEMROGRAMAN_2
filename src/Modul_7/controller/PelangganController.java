package Modul_7.controller;

import Modul_7.dao.PelangganDAO;
import Modul_7.model.Pelanggan;
import Modul_7.util.Notifikasi;
import Modul_7.util.Validasi;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;

public class PelangganController {

    @FXML
    private TextField txtNama;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtTelepon;

    @FXML
    private TableView<Pelanggan> tblPelanggan;

    @FXML
    private TableColumn<Pelanggan, String> colNama;

    @FXML
    private TableColumn<Pelanggan, String> colEmail;

    @FXML
    private TableColumn<Pelanggan, String> colTelepon;

    private final PelangganDAO pelangganDAO = new PelangganDAO();
    private final ObservableList<Pelanggan> daftarPelanggan = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTelepon.setCellValueFactory(new PropertyValueFactory<>("telepon"));
        tblPelanggan.setItems(daftarPelanggan);

        // Listener: setiap baris tabel dipilih, form langsung terisi data baris tersebut
        tblPelanggan.getSelectionModel().selectedItemProperty()
                .addListener((observable, lama, baru) -> tampilkanKeForm(baru));

        muatData();
    }

    @FXML
    private void handleAdd() {
        if (!formValid()) {
            return;
        }
        Pelanggan baru = new Pelanggan(
                txtNama.getText().trim(),
                txtEmail.getText().trim(),
                txtTelepon.getText().trim());

        try {
            pelangganDAO.insert(baru);
            muatData();
            bersihkanForm();
        } catch (SQLException e) {
            Notifikasi.error("Gagal menambah data pelanggan.\n" + e.getMessage());
        }
    }

    @FXML
    private void handleEdit() {
        Pelanggan terpilih = tblPelanggan.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            Notifikasi.peringatan("Pilih data pelanggan pada tabel yang akan diedit.");
            return;
        }
        if (!formValid()) {
            return;
        }
        Pelanggan diubah = new Pelanggan(
                terpilih.getPelangganId(),
                txtNama.getText().trim(),
                txtEmail.getText().trim(),
                txtTelepon.getText().trim());

        try {
            pelangganDAO.update(diubah);
            muatData();
            bersihkanForm();
        } catch (SQLException e) {
            Notifikasi.error("Gagal mengubah data pelanggan.\n" + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Pelanggan terpilih = tblPelanggan.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            Notifikasi.peringatan("Pilih data pelanggan pada tabel yang akan dihapus.");
            return;
        }
        if (!Notifikasi.konfirmasi("Hapus pelanggan \"" + terpilih.getNama() + "\"?")) {
            return;
        }

        try {
            pelangganDAO.delete(terpilih.getPelangganId());
            muatData();
            bersihkanForm();
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                Notifikasi.error("Pelanggan tidak dapat dihapus karena masih dipakai pada data penjualan.");
            } else {
                Notifikasi.error("Gagal menghapus data pelanggan.\n" + e.getMessage());
            }
        }
    }

    // Dipanggil juga oleh tab lain agar tampilan selalu sesuai isi database
    public void muatData() {
        try {
            daftarPelanggan.setAll(pelangganDAO.getAll());
        } catch (SQLException e) {
            Notifikasi.error("Gagal memuat data pelanggan.\n" + e.getMessage());
        }
    }

    private boolean formValid() {
        String nama = txtNama.getText();
        String email = txtEmail.getText();
        String telepon = txtTelepon.getText();

        if (Validasi.kosong(nama) || Validasi.kosong(email) || Validasi.kosong(telepon)) {
            Notifikasi.peringatan("Nama, email, dan telepon wajib diisi.");
            return false;
        }
        if (nama.trim().length() > 100) {
            Notifikasi.peringatan("Nama maksimal 100 karakter.");
            return false;
        }
        if (!Validasi.emailValid(email.trim())) {
            Notifikasi.peringatan("Format email tidak valid. Contoh: nama@email.com");
            return false;
        }
        if (!Validasi.teleponValid(telepon.trim())) {
            Notifikasi.peringatan("Telepon harus berupa angka (8 sampai 15 digit).");
            return false;
        }
        return true;
    }

    private void tampilkanKeForm(Pelanggan pelanggan) {
        if (pelanggan == null) {
            txtNama.clear();
            txtEmail.clear();
            txtTelepon.clear();
        } else {
            txtNama.setText(pelanggan.getNama());
            txtEmail.setText(pelanggan.getEmail());
            txtTelepon.setText(pelanggan.getTelepon());
        }
    }

    private void bersihkanForm() {
        tblPelanggan.getSelectionModel().clearSelection();
        tampilkanKeForm(null);
    }
}