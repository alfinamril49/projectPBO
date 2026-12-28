
package dao;

import config.koneksi;
import model.BarangMasuk;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class BarangMasukDAO {

    public boolean insert(BarangMasuk barangMasuk) {
        
         if (barangMasuk.getJumlah() <= 0) {
            System.out.println("Jumlah barang masuk harus lebih dari 0!");
            return false;
        }
         
        String sqlMasuk = "INSERT INTO barang_masuk "
                + "(id_barang, jumlah, keterangan) VALUES (?, ?, ?)";

        String sqlStok = "UPDATE barang "
                + "SET stok = stok + ? WHERE id_barang = ?";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return false;
            }

            conn.setAutoCommit(false);

            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlMasuk)) {
                    ps.setInt(1, barangMasuk.getIdBarang());
                    ps.setInt(2, barangMasuk.getJumlah());
                    ps.setString(3, barangMasuk.getKeterangan());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlStok)) {
                    ps.setInt(1, barangMasuk.getJumlah());
                    ps.setInt(2, barangMasuk.getIdBarang());

                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Gagal mencatat barang masuk: " + e.getMessage());
                return false;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Gagal menghubungkan database: " + e.getMessage());
            return false;
        }
    }
}
