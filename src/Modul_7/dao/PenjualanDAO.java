package Modul_7.dao;

import Modul_7.model.Buku;
import Modul_7.model.Pelanggan;
import Modul_7.model.Penjualan;
import Modul_7.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PenjualanDAO {

    public List<Penjualan> getAll() throws SQLException {
        String sql = """
                SELECT pj.penjualan_id, pj.jumlah, pj.total_harga, pj.tanggal,
                       pl.pelanggan_id, pl.nama, pl.email, pl.telepon,
                       b.buku_id, b.judul, b.penulis, b.harga, b.stok
                FROM penjualan pj
                JOIN pelanggan pl ON pj.pelanggan_id = pl.pelanggan_id
                JOIN buku b ON pj.buku_id = b.buku_id
                ORDER BY pj.penjualan_id
                """;
        List<Penjualan> daftar = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pelanggan pelanggan = new Pelanggan(
                        rs.getInt("pelanggan_id"),
                        rs.getString("nama"),
                        rs.getString("email"),
                        rs.getString("telepon"));
                Buku buku = new Buku(
                        rs.getInt("buku_id"),
                        rs.getString("judul"),
                        rs.getString("penulis"),
                        rs.getDouble("harga"),
                        rs.getInt("stok"));
                daftar.add(new Penjualan(
                        rs.getInt("penjualan_id"),
                        rs.getInt("jumlah"),
                        rs.getDouble("total_harga"),
                        rs.getDate("tanggal").toLocalDate(),
                        pelanggan,
                        buku));
            }
        }
        return daftar;
    }

    public boolean insert(Penjualan penjualan) throws SQLException {
        String sql = """
                INSERT INTO penjualan (jumlah, total_harga, tanggal, pelanggan_id, buku_id)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, penjualan.getJumlah());
            ps.setDouble(2, penjualan.getTotalHarga());
            ps.setDate(3, Date.valueOf(penjualan.getTanggal()));
            ps.setInt(4, penjualan.getPelanggan().getPelangganId());
            ps.setInt(5, penjualan.getBuku().getBukuId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Penjualan penjualan) throws SQLException {
        String sql = """
                UPDATE penjualan
                SET jumlah = ?, total_harga = ?, tanggal = ?, pelanggan_id = ?, buku_id = ?
                WHERE penjualan_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, penjualan.getJumlah());
            ps.setDouble(2, penjualan.getTotalHarga());
            ps.setDate(3, Date.valueOf(penjualan.getTanggal()));
            ps.setInt(4, penjualan.getPelanggan().getPelangganId());
            ps.setInt(5, penjualan.getBuku().getBukuId());
            ps.setInt(6, penjualan.getPenjualanId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM penjualan WHERE penjualan_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}