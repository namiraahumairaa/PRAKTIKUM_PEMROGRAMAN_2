package Modul_7.controller;

import Modul_7.dao.BukuDAO;
import Modul_7.dao.PelangganDAO;
import Modul_7.dao.PenjualanDAO;
import Modul_7.model.Buku;
import Modul_7.model.Pelanggan;
import Modul_7.model.Penjualan;
import Modul_7.util.Notifikasi;
import Modul_7.util.Validasi;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

public class PenjualanController {

    @FXML
    private ComboBox<Pelanggan> cbPelanggan;

    @FXML
    private ComboBox<Buku> cbBuku;

    @FXML
    private TextField txtJumlah;

    @FXML
    private TextField txtTotal;

    @FXML
    private DatePicker dpTanggal;

    @FXML
    private TableView<Penjualan> tblPenjualan;

    @FXML
    private TableColumn<Penjualan, String> colPelanggan;

    @FXML
    private TableColumn<Penjualan, String> colBuku;

    @FXML
    private TableColumn<Penjualan, Integer> colJumlah;

    @FXML
    private TableColumn<Penjualan, Double> colTotal;

    @FXML
    private TableColumn<Penjualan, LocalDate> colTanggal;

    private final PenjualanDAO penjualanDAO = new PenjualanDAO();
    private final PelangganDAO pelangganDAO = new PelangganDAO();
    private final BukuDAO bukuDAO = new BukuDAO();
    private final ObservableList<Penjualan> daftarPenjualan = FXCollections.observableArrayList();
    private final NumberFormat formatRibuan = NumberFormat.getNumberInstance(Locale.of("id", "ID"));

    @FXML
    private void initialize() {
        formatRibuan.setMaximumFractionDigits(0);

        colPelanggan.setCellValueFactory(new PropertyValueFactory<>("namaPelanggan"));
        colBuku.setCellValueFactory(new PropertyValueFactory<>("judulBuku"));
        colJumlah.setCellValueFactory(new PropertyValueFactory<>("jumlah"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalHarga"));
        colTanggal.setCellValueFactory(new PropertyValueFactory<>("tanggal"));

        colTotal.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatRibuan.format(item));
            }
        });

        tblPenjualan.setItems(daftarPenjualan);

        // Listener: total harga dihitung ulang setiap jumlah atau buku berubah
        txtJumlah.textProperty().addListener((observable, lama, baru) -> hitungTotal());
        cbBuku.valueProperty().addListener((observable, lama, baru) -> hitungTotal());

        // Listener: baris tabel dipilih, form terisi data baris tersebut
        tblPenjualan.getSelectionModel().selectedItemProperty()
                .addListener((observable, lama, baru) -> tampilkanKeForm(baru));

        dpTanggal.setValue(LocalDate.now());
        muatData();
    }

    @FXML
    private void handleAdd() {
        Penjualan baru = bacaForm(0);
        if (baru == null) {
            return;
        }

        try {
            penjualanDAO.insert(baru);
            muatData();
            bersihkanForm();
        } catch (SQLException e) {
            Notifikasi.error("Gagal menambah data penjualan.\n" + e.getMessage());
        }
    }

    @FXML
    private void handleEdit() {
        Penjualan terpilih = tblPenjualan.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            Notifikasi.peringatan("Pilih data penjualan pada tabel yang akan diedit.");
            return;
        }
        Penjualan diubah = bacaForm(terpilih.getPenjualanId());
        if (diubah == null) {
            return;
        }

        try {
            penjualanDAO.update(diubah);
            muatData();
            bersihkanForm();
        } catch (SQLException e) {
            Notifikasi.error("Gagal mengubah data penjualan.\n" + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        Penjualan terpilih = tblPenjualan.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            Notifikasi.peringatan("Pilih data penjualan pada tabel yang akan dihapus.");
            return;
        }
        if (!Notifikasi.konfirmasi("Hapus data penjualan nomor " + terpilih.getPenjualanId() + "?")) {
            return;
        }

        try {
            penjualanDAO.delete(terpilih.getPenjualanId());
            muatData();
            bersihkanForm();
        } catch (SQLException e) {
            Notifikasi.error("Gagal menghapus data penjualan.\n" + e.getMessage());
        }
    }

    // Memuat ulang pilihan pelanggan, pilihan buku, dan tabel penjualan dari database
    public void muatData() {
        try {
            cbPelanggan.setItems(FXCollections.observableArrayList(pelangganDAO.getAll()));
            cbBuku.setItems(FXCollections.observableArrayList(bukuDAO.getAll()));
            daftarPenjualan.setAll(penjualanDAO.getAll());
        } catch (SQLException e) {
            Notifikasi.error("Gagal memuat data penjualan.\n" + e.getMessage());
        }
    }

    // Membaca dan memvalidasi isi form, mengembalikan null jika ada yang tidak valid
    private Penjualan bacaForm(int id) {
        Pelanggan pilihanPelanggan = cbPelanggan.getValue();
        Buku pilihanBuku = cbBuku.getValue();
        LocalDate tanggal = dpTanggal.getValue();

        if (pilihanPelanggan == null || pilihanBuku == null) {
            Notifikasi.peringatan("Pelanggan dan buku wajib dipilih.");
            return null;
        }
        Integer jumlah = Validasi.keInteger(txtJumlah.getText());
        if (jumlah == null || jumlah <= 0) {
            Notifikasi.peringatan("Jumlah harus berupa bilangan bulat lebih dari 0.");
            return null;
        }
        if (tanggal == null) {
            Notifikasi.peringatan("Tanggal wajib diisi.");
            return null;
        }

        try {
            // Data diambil ulang dari database agar harga yang dipakai selalu yang terbaru
            Pelanggan pelanggan = pelangganDAO.getById(pilihanPelanggan.getPelangganId());
            Buku buku = bukuDAO.getById(pilihanBuku.getBukuId());
            if (pelanggan == null || buku == null) {
                Notifikasi.error("Data pelanggan atau buku sudah tidak ada di database.");
                muatData();
                return null;
            }
            double total = jumlah * buku.getHarga();
            return new Penjualan(id, jumlah, total, tanggal, pelanggan, buku);
        } catch (SQLException e) {
            Notifikasi.error("Gagal membaca data dari database.\n" + e.getMessage());
            return null;
        }
    }

    private void hitungTotal() {
        Buku buku = cbBuku.getValue();
        Integer jumlah = Validasi.keInteger(txtJumlah.getText());

        if (buku != null && jumlah != null && jumlah > 0) {
            txtTotal.setText(formatRibuan.format(jumlah * buku.getHarga()));
        } else {
            txtTotal.clear();
        }
    }

    private void tampilkanKeForm(Penjualan penjualan) {
        if (penjualan == null) {
            cbPelanggan.setValue(null);
            cbBuku.setValue(null);
            txtJumlah.clear();
            txtTotal.clear();
            dpTanggal.setValue(LocalDate.now());
        } else {
            cbPelanggan.setValue(penjualan.getPelanggan());
            cbBuku.setValue(penjualan.getBuku());
            txtJumlah.setText(String.valueOf(penjualan.getJumlah()));
            dpTanggal.setValue(penjualan.getTanggal());
        }
    }

    private void bersihkanForm() {
        tblPenjualan.getSelectionModel().clearSelection();
        tampilkanKeForm(null);
    }
}