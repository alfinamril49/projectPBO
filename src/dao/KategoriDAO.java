
package dao;

import config.koneksi;
import model.Kategori;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KategoriDAO {

    public List<Kategori> getAll() {

        List<Kategori> daftarKategori = new ArrayList<>();

        String sql = "SELECT id_kategori, nama_kategori, keterangan " +
                     "FROM kategori ORDER BY nama_kategori";

        try (Connection conn = koneksi.getConnection()) {

            if (conn == null) {
                return daftarKategori;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Kategori kategori = new Kategori();

                    kategori.setIdKategori(
                        rs.getInt("id_kategori")
                    );

                    kategori.setNamaKategori(
                        rs.getString("nama_kategori")
                    );

                    kategori.setKeterangan(
                        rs.getString("keterangan")
                    );
                    
                    daftarKategori.add(kategori);
                }
            }

        } catch (SQLException e) {
            System.out.println(
                "Gagal mengambil kategori: " + e.getMessage()
            );
        }

        return daftarKategori;
    }
    
    public boolean insert(Kategori kategori) {

    String sql = "INSERT INTO kategori (nama_kategori, keterangan) VALUES (?, ?)";


    try (Connection conn = koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        if (conn == null) {
            return false;
        }

        ps.setString(1, kategori.getNamaKategori());
        ps.setString(2, kategori.getKeterangan());
        
        return ps.executeUpdate() > 0;

    } catch (SQLException e) {
        System.out.println("Gagal menambahkan kategori: "
                + e.getMessage());
        return false;
    }
}
    
        public boolean update(Kategori kategori) {

        String sql = "UPDATE kategori SET nama_kategori = ?, keterangan = ? "
                + "WHERE id_kategori = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) {
                return false;
            }

            ps.setString(1, kategori.getNamaKategori());
            ps.setString(2, kategori.getKeterangan());
            ps.setInt(3, kategori.getIdKategori());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal mengedit kategori: "
                    + e.getMessage());
            return false;
        }
    }

    
    public boolean delete(int idKategori) {

    String sql = "DELETE FROM kategori WHERE id_kategori = ?";

    try (Connection conn = koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, idKategori);

        return ps.executeUpdate() > 0;

    } catch (SQLException e) {
        System.out.println("Gagal menghapus kategori: "
                + e.getMessage());
        return false;
    }
}
    
    public List<Kategori> cari(String keyword) {

    List<Kategori> daftar = new ArrayList<>();

    String sql = "SELECT id_kategori, nama_kategori, keterangan "
            + "FROM kategori "
            + "WHERE nama_kategori LIKE ? OR keterangan LIKE ? "
            + "ORDER BY nama_kategori";

    try (Connection conn = koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        if (conn == null) {
                return daftar;
            }
        
        String pola = "%" + keyword + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Kategori kategori = new Kategori();

                kategori.setIdKategori(
                        rs.getInt("id_kategori"));

                kategori.setNamaKategori(
                        rs.getString("nama_kategori"));
                
                kategori.setKeterangan(
                            rs.getString("keterangan"));
                
                daftar.add(kategori);
            }
        }

    } catch (SQLException e) {
        System.out.println("Gagal mencari kategori: "
                + e.getMessage());
    }

    return daftar;
}
    
    public boolean existsNamaKategori(String nama, int idDikecualikan) {

    String sql = "SELECT COUNT(*) FROM kategori "
            + "WHERE LOWER(nama_kategori) = LOWER(?) "
            + "AND id_kategori <> ?";

    try (Connection conn = koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        if (conn == null) {
                return false;
            }
        
        ps.setString(1, nama);
        ps.setInt(2, idDikecualikan);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }

    } catch (SQLException e) {
        System.out.println("Gagal memeriksa kategori: "
                + e.getMessage());
    }

    return false;
}
}
