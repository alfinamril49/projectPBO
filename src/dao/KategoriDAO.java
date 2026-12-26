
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

        String sql = "SELECT id_kategori, nama_kategori " +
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
}
