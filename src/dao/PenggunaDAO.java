
package dao;

import config.koneksi;
import model.Pengguna;
import model.Admin;
import model.Petugas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PenggunaDAO {

    public Pengguna login(String username, String password) {

        String sql = "SELECT * FROM pengguna "
                   + "WHERE username = ? AND password = ?";

        try (Connection conn = koneksi.getConnection()) {

            if (conn == null) {
                System.out.println("Koneksi database gagal.");
                return null;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, username);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        int id = rs.getInt("id_pengguna");
                        String nama = rs.getString("nama_lengkap");
                        String user = rs.getString("username");
                        String pass = rs.getString("password");
                        String role = rs.getString("role");

                        if (role.equalsIgnoreCase("admin")) {
                            return new Admin(
                                id, user, pass, nama
                            );
                        } else if (role.equalsIgnoreCase("petugas")) {
                            return new Petugas(
                                id, user, pass, nama
                            );
                        }
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error login: " + e.getMessage());
        }

        return null;
    }
}
