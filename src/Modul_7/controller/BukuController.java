package Modul_7.controller;

import Modul_7.dao.BukuDAO;
import Modul_7.model.Buku;
import Modul_7.util.Notifikasi;
import Modul_7.util.Validasi;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

public class BukuController {

    @FXML
    private TextField txtJudul;

    @FXML
    private TextField txtPenulis;

    @FXML
    private TextField txtHarga;

    @FXML
    private TextField txtStok;

    @FXML
    private TableView<Buku> tblBuku;

    @FXML
    private TableColumn<Buku, String> colJudul;

    @FXML
    private TableColumn<Buku, String> colPenulis;

    @FXML
    private TableColumn<Buku, Double> colHarga;

    @FXML
    private TableColumn<Buku, Integer> colStok;

    private final BukuDAO bukuDAO = new BukuDAO();
    private final ObservableList<Buku> daftarBuku = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colJudul.setCellValueFactory(new PropertyValueFactory<>("judul"));
        colPenulis.setCellValueFactory(new PropertyValueFactory<>("penulis"));
        colHarga.setCellValueFactory(new PropertyValueFactory<>("harga"));
        colStok.setCellValueFactory(new PropertyValueFactory<>("stok"));

        NumberFormat formatRibuan = NumberFormat.getNumberInstance(Locale.of("id", "ID"));
        formatRibuan.setMaximumFractionDigits(0);
        colHarga.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatRibuan.format(item));
            }
        });

        tblBuku.setItems(daftarBuku);

        tblBuku.getSelectionModel().selectedItemProperty()
                .addListener((observable, lama, baru) -> tampilkanKeForm(baru));

        muatData();
    }

    @FXML
    private void handleAdd() {
        Buku baru = bacaForm(0);
        if (baru == null) {
            return;
        }

        try {
            bukuDAO.insert(baru);
            muatData();
            bersihkanForm();
        } catch (SQLException e) {
            Notifikasi.error("Gagal menambah data buku.\n" + e.getMessage());
        }
    }

    @FXML
    private void handleEdit() {
        Buku terpilih = tblBuku.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            Notifikasi.peringatan("Pilih data buku pada tabel yang akan diedit.");
            return;
        }
        Buku diubah = bacaForm(terpilih.getBukuId());
        if (diubah == null) {
            return;
        }

        try {
            bukuDAO.update(diubah);
            muatData();
            bersihkanForm();
        } catch (SQLException e) {
            Notifikasi.error("Gagal mengubah data buku.\n" + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Buku terpilih = tblBuku.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            Notifikasi.peringatan("Pilih data buku pada tabel yang akan dihapus.");
            return;
        }
        if (!Notifikasi.konfirmasi("Hapus buku \"" + terpilih.getJudul() + "\"?")) {
            return;
        }

        try {
            bukuDAO.delete(terpilih.getBukuId());
            muatData();
            bersihkanForm();
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                Notifikasi.error("Buku tidak dapat dihapus karena masih dipakai pada data penjualan.");
            } else {
                Notifikasi.error("Gagal menghapus data buku.\n" + e.getMessage());
            }
        }
    }

    public void muatData() {
        try {
            daftarBuku.setAll(bukuDAO.getAll());
        } catch (SQLException e) {
            Notifikasi.error("Gagal memuat data buku.\n" + e.getMessage());
        }
    }

    // Membaca dan memvalidasi isi form, mengembalikan null jika ada yang tidak valid
    private Buku bacaForm(int id) {
        String judul = txtJudul.getText();
        String penulis = txtPenulis.getText();

        if (Validasi.kosong(judul) || Validasi.kosong(penulis)
                || Validasi.kosong(txtHarga.getText()) || Validasi.kosong(txtStok.getText())) {
            Notifikasi.peringatan("Judul, penulis, harga, dan stok wajib diisi.");
            return null;
        }
        if (judul.trim().length() > 150 || penulis.trim().length() > 100) {
            Notifikasi.peringatan("Judul maksimal 150 karakter dan penulis maksimal 100 karakter.");
            return null;
        }
        Double harga = Validasi.keDouble(txtHarga.getText());
        if (harga == null || harga <= 0) {
            Notifikasi.peringatan("Harga harus berupa angka lebih dari 0.");
            return null;
        }
        Integer stok = Validasi.keInteger(txtStok.getText());
        if (stok == null || stok < 0) {
            Notifikasi.peringatan("Stok harus berupa bilangan bulat 0 atau lebih.");
            return null;
        }
        return new Buku(id, judul.trim(), penulis.trim(), harga, stok);
    }

    private void tampilkanKeForm(Buku buku) {
        if (buku == null) {
            txtJudul.clear();
            txtPenulis.clear();
            txtHarga.clear();
            txtStok.clear();
        } else {
            txtJudul.setText(buku.getJudul());
            txtPenulis.setText(buku.getPenulis());
            txtHarga.setText(String.format("%.0f", buku.getHarga()));
            txtStok.setText(String.valueOf(buku.getStok()));
        }
    }

    private void bersihkanForm() {
        tblBuku.getSelectionModel().clearSelection();
        tampilkanKeForm(null);
    }
}