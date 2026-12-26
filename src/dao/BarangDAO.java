
package dao;

import config.koneksi;
import model.Barang;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BarangDAO {

    // Mengambil semua data barang dari database
    public List<Barang> getAll() {

        List<Barang> daftarBarang = new ArrayList<>();

        String sql =
            "SELECT b.id_barang, b.kode_barang, " +
            "b.nama_barang, b.id_kategori, " +
            "k.nama_kategori, b.satuan, b.stok, " +
            "b.stok_minimum, b.harga " +
            "FROM barang b " +
            "LEFT JOIN kategori k " +
            "ON b.id_kategori = k.id_kategori " +
            "ORDER BY b.kode_barang ASC";

        try (Connection conn = koneksi.getConnection()) {

            if (conn == null) {
                System.out.println("Koneksi database tidak tersedia!");
                return daftarBarang;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Barang barang = new Barang();

                    barang.setIdBarang(rs.getInt("id_barang"));
                    barang.setKodeBarang(rs.getString("kode_barang"));
                    barang.setNamaBarang(rs.getString("nama_barang"));
                    barang.setIdKategori(rs.getInt("id_kategori"));
                    barang.setnamaKategori(rs.getString("nama_kategori"));
                    barang.setSatuan(rs.getString("satuan"));
                    barang.setStok(rs.getInt("stok"));
                    barang.setStokMinimum(rs.getInt("stok_minimum"));
                    barang.setHarga(rs.getDouble("harga"));

                    daftarBarang.add(barang);
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil data barang: " + e.getMessage());
        }

        return daftarBarang;
    }
    
    public boolean insert(Barang barang) {
    String sql = "INSERT INTO barang "
            + "(kode_barang, nama_barang, id_kategori, stok, harga) "
            + "VALUES (?, ?, ?, ?, ?)";

    try (Connection conn = koneksi.getConnection()) {

        if (conn == null) {
            return false;
        }

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getKodeBarang());
            ps.setString(2, barang.getNamaBarang());
            ps.setInt(3, barang.getIdKategori());
            ps.setInt(4, barang.getStok());
            ps.setDouble(5, barang.getHarga());

            return ps.executeUpdate() > 0;
        }

    } catch (SQLException e) {
        System.out.println("Gagal menyimpan barang: " + e.getMessage());
        return false;
       }
    }
    
    public Barang getByKode(String kode) {
    String sql = "SELECT b.*, k.nama_kategori "
            + "FROM barang b "
            + "LEFT JOIN kategori k "
            + "ON b.id_kategori = k.id_kategori "
            + "WHERE b.kode_barang = ?";    

    try (Connection conn = koneksi.getConnection()) {

        if (conn == null) {
            return null;
        }

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Barang barang = new Barang();

                    barang.setIdBarang(rs.getInt("id_barang"));
                    barang.setKodeBarang(rs.getString("kode_barang"));
                    barang.setNamaBarang(rs.getString("nama_barang"));
                    barang.setIdKategori(rs.getInt("id_kategori"));
                    barang.setnamaKategori(rs.getString("nama_kategori"));
                    barang.setStok(rs.getInt("stok"));
                    barang.setStokMinimum(rs.getInt("stok_minimum"));
                    barang.setSatuan(rs.getString("satuan"));
                    barang.setHarga(rs.getDouble("harga"));

                    return barang;
                }
            }
        }

    } catch (SQLException e) {
        System.out.println("Gagal mengambil detail barang: "
                + e.getMessage());
    }

    return null;
    }
    
    public boolean update(Barang barang) {
    String sql = "UPDATE barang SET "
            + "kode_barang = ?, "
            + "nama_barang = ?, "
            + "id_kategori = ?, "
            + "stok = ?, "
            + "harga = ? "
            + "WHERE id_barang = ?";

    try (Connection conn = koneksi.getConnection()) {

        if (conn == null) {
            return false;
        }

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getKodeBarang());
            ps.setString(2, barang.getNamaBarang());
            ps.setInt(3, barang.getIdKategori());
            ps.setInt(4, barang.getStok());
            ps.setDouble(5, barang.getHarga());
            ps.setInt(6, barang.getIdBarang());

            return ps.executeUpdate() > 0;
        }

    } catch (SQLException e) {
        System.out.println("Gagal memperbarui barang: " + e.getMessage());
        return false;
    }
  }
    
  public boolean delete(int idBarang) {
    String sql = "DELETE FROM barang WHERE id_barang = ?";

    try (Connection conn = koneksi.getConnection()) {

        if (conn == null) {
            return false;
        }

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBarang);

            return ps.executeUpdate() > 0;
        }

    } catch (SQLException e) {
        System.out.println("Gagal menghapus barang: "
                + e.getMessage());
        return false;
    }
}
}
