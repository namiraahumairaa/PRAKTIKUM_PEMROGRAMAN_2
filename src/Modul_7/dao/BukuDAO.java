package Modul_7.dao;

import Modul_7.model.Buku;
import Modul_7.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BukuDAO {

    public List<Buku> getAll() throws SQLException {
        String sql = "SELECT buku_id, judul, penulis, harga, stok FROM buku ORDER BY buku_id";
        List<Buku> daftar = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(ambilBaris(rs));
            }
        }
        return daftar;
    }

    public Buku getById(int id) throws SQLException {
        String sql = "SELECT buku_id, judul, penulis, harga, stok FROM buku WHERE buku_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ambilBaris(rs);
                }
            }
        }
        return null;
    }

    public boolean insert(Buku buku) throws SQLException {
        String sql = "INSERT INTO buku (judul, penulis, harga, stok) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, buku.getJudul());
            ps.setString(2, buku.getPenulis());
            ps.setDouble(3, buku.getHarga());
            ps.setInt(4, buku.getStok());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Buku buku) throws SQLException {
        String sql = "UPDATE buku SET judul = ?, penulis = ?, harga = ?, stok = ? WHERE buku_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, buku.getJudul());
            ps.setString(2, buku.getPenulis());
            ps.setDouble(3, buku.getHarga());
            ps.setInt(4, buku.getStok());
            ps.setInt(5, buku.getBukuId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM buku WHERE buku_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Buku ambilBaris(ResultSet rs) throws SQLException {
        return new Buku(
                rs.getInt("buku_id"),
                rs.getString("judul"),
                rs.getString("penulis"),
                rs.getDouble("harga"),
                rs.getInt("stok"));
    }
}