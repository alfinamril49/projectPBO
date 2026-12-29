
package dao;

import config.koneksi;
import model.BarangMasuk;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class BarangMasukDAO {

    public boolean insert(BarangMasuk barangMasuk) {
        
         if (barangMasuk.getJumlah() <= 0) {
            System.out.println("Jumlah barang masuk harus lebih dari 0!");
            return false;
        }
         if (barangMasuk.getTanggalMasuk() == null) {
            System.out.println("Tanggal barang masuk harus diisi!");
            return false;
        }
         
        String sqlMasuk = "INSERT INTO barang_masuk "
                + "(id_barang, tanggal, jumlah, keterangan) VALUES (?, ?, ?, ?)";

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
                    ps.setDate(2, java.sql.Date.valueOf(barangMasuk.getTanggalMasuk()));
                    ps.setInt(3, barangMasuk.getJumlah());
                    ps.setString(4, barangMasuk.getKeterangan());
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
    
    public List<BarangMasuk> getAll() {
    List<BarangMasuk> daftar = new ArrayList<>();

    String sql = "SELECT bm.*, b.nama_barang "
            + "FROM barang_masuk bm "
            + "JOIN barang b ON bm.id_barang = b.id_barang "
            + "ORDER BY bm.id_barang_masuk DESC";

    try (Connection conn = koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            BarangMasuk barang = new BarangMasuk();

            barang.setIdMasuk(rs.getInt("id_barang_masuk"));
            barang.setIdBarang(rs.getInt("id_barang"));
            barang.setJumlah(rs.getInt("jumlah"));

            if (rs.getDate("tanggal") != null) {
                barang.setTanggalMasuk(
                    rs.getDate("tanggal").toLocalDate()
                );
            }

            barang.setKeterangan(rs.getString("keterangan"));
            barang.setNamaBarang(rs.getString("nama_barang"));

            daftar.add(barang);
        }

    } catch (SQLException e) {
        System.out.println("Gagal mengambil data barang masuk: "
                + e.getMessage());
    }

    return daftar;
}
    
    public List<BarangMasuk> cari(String keyword) {
    List<BarangMasuk> daftar = new ArrayList<>();

    String sql = "SELECT bm.*, b.nama_barang "
            + "FROM barang_masuk bm "
            + "JOIN barang b ON bm.id_barang = b.id_barang "
            + "WHERE b.nama_barang LIKE ? "
            + "ORDER BY bm.id_barang_masuk DESC";

    try (Connection conn = koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, "%" + keyword + "%");

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BarangMasuk barang = new BarangMasuk();

                barang.setIdMasuk(rs.getInt("id_barang_masuk"));
                barang.setIdBarang(rs.getInt("id_barang"));
                barang.setJumlah(rs.getInt("jumlah"));

                if (rs.getDate("tanggal") != null) {
                    barang.setTanggalMasuk(
                            rs.getDate("tanggal").toLocalDate()
                    );
                }

                barang.setKeterangan(rs.getString("keterangan"));
                barang.setNamaBarang(rs.getString("nama_barang"));

                daftar.add(barang);
            }
        }

    } catch (SQLException e) {
        System.out.println("Gagal mencari barang masuk: " + e.getMessage());
    }

    return daftar;
}
    
    public List<BarangMasuk> filterTanggal(
        LocalDate tanggalAwal, LocalDate tanggalAkhir) {

    List<BarangMasuk> daftar = new ArrayList<>();

    String sql = "SELECT bm.*, b.nama_barang "
            + "FROM barang_masuk bm "
            + "JOIN barang b ON bm.id_barang = b.id_barang "
            + "WHERE bm.tanggal BETWEEN ? AND ? "
            + "ORDER BY bm.id_barang_masuk DESC";

    try (Connection conn = koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setDate(1, java.sql.Date.valueOf(tanggalAwal));
        ps.setDate(2, java.sql.Date.valueOf(tanggalAkhir));

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BarangMasuk barang = new BarangMasuk();

                barang.setIdMasuk(rs.getInt("id_barang_masuk"));
                barang.setIdBarang(rs.getInt("id_barang"));
                barang.setJumlah(rs.getInt("jumlah"));

                if (rs.getDate("tanggal") != null) {
                    barang.setTanggalMasuk(
                            rs.getDate("tanggal").toLocalDate()
                    );
                }

                barang.setKeterangan(rs.getString("keterangan"));
                barang.setNamaBarang(rs.getString("nama_barang"));

                daftar.add(barang);
            }
        }

    } catch (SQLException e) {
        System.out.println("Gagal memfilter barang masuk: "
                + e.getMessage());
    }

    return daftar;
}
    
    public boolean delete(int idMasuk) {

    String sqlAmbil = "SELECT id_barang, jumlah "
            + "FROM barang_masuk WHERE id_barang_masuk = ?";

    String sqlStok = "UPDATE barang "
            + "SET stok = stok - ? "
            + "WHERE id_barang = ? AND stok >= ?";

    String sqlHapus = "DELETE FROM barang_masuk "
            + "WHERE id_barang_masuk = ?";

    try (Connection conn = koneksi.getConnection()) {

        if (conn == null) {
            return false;
        }

        conn.setAutoCommit(false);

        try {
            int idBarang;
            int jumlah;

            // Ambil data transaksi
            try (PreparedStatement ps = conn.prepareStatement(sqlAmbil)) {
                ps.setInt(1, idMasuk);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }

                    idBarang = rs.getInt("id_barang");
                    jumlah = rs.getInt("jumlah");
                }
            }

            // Kurangi stok barang
            try (PreparedStatement ps = conn.prepareStatement(sqlStok)) {
                ps.setInt(1, jumlah);
                ps.setInt(2, idBarang);
                ps.setInt(3, jumlah);

                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            // Hapus transaksi
            try (PreparedStatement ps = conn.prepareStatement(sqlHapus)) {
                ps.setInt(1, idMasuk);

                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            conn.rollback();
            System.out.println("Gagal menghapus transaksi: " + e.getMessage());
            return false;

        } finally {
            conn.setAutoCommit(true);
        }

    } catch (SQLException e) {
        System.out.println("Koneksi database gagal: " + e.getMessage());
        return false;
    }
}
    
    public BarangMasuk getById(int idMasuk) {

    String sql = "SELECT bm.*, b.nama_barang "
            + "FROM barang_masuk bm "
            + "JOIN barang b ON bm.id_barang = b.id_barang "
            + "WHERE bm.id_barang_masuk = ?";

    try (Connection conn = koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, idMasuk);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                BarangMasuk barang = new BarangMasuk();

                barang.setIdMasuk(rs.getInt("id_barang_masuk"));
                barang.setIdBarang(rs.getInt("id_barang"));
                barang.setJumlah(rs.getInt("jumlah"));
                barang.setNamaBarang(rs.getString("nama_barang"));

                if (rs.getDate("tanggal") != null) {
                    barang.setTanggalMasuk(
                            rs.getDate("tanggal").toLocalDate()
                    );
                }

                barang.setKeterangan(rs.getString("keterangan"));

                return barang;
            }
        }

    } catch (SQLException e) {
        System.out.println("Gagal mengambil transaksi: " + e.getMessage());
    }

    return null;
}
    
    public boolean update(BarangMasuk barangMasuk) {

    if (barangMasuk.getJumlah() <= 0
            || barangMasuk.getTanggalMasuk() == null) {
        return false;
    }

    String sqlAmbil = "SELECT id_barang, jumlah "
            + "FROM barang_masuk WHERE id_barang_masuk = ?";

    String sqlKurangi = "UPDATE barang "
            + "SET stok = stok - ? "
            + "WHERE id_barang = ? AND stok >= ?";

    String sqlTambah = "UPDATE barang "
            + "SET stok = stok + ? WHERE id_barang = ?";

    String sqlUpdate = "UPDATE barang_masuk SET "
            + "id_barang = ?, jumlah = ?, tanggal = ?, "
            + "keterangan = ? WHERE id_barang_masuk = ?";

    try (Connection conn = koneksi.getConnection()) {

        if (conn == null) return false;

        conn.setAutoCommit(false);

        try {
            int idBarangLama;
            int jumlahLama;

            try (PreparedStatement ps = conn.prepareStatement(sqlAmbil)) {
                ps.setInt(1, barangMasuk.getIdMasuk());

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }

                    idBarangLama = rs.getInt("id_barang");
                    jumlahLama = rs.getInt("jumlah");
                }
            }

            int idBarangBaru = barangMasuk.getIdBarang();
            int jumlahBaru = barangMasuk.getJumlah();

            if (idBarangLama == idBarangBaru) {

                // Sesuaikan stok barang yang sama
                int selisih = jumlahBaru - jumlahLama;

                if (selisih > 0) {
                    try (PreparedStatement ps =
                            conn.prepareStatement(
                                    "UPDATE barang SET stok = stok + ? "
                                    + "WHERE id_barang = ?")) {
                        ps.setInt(1, selisih);
                        ps.setInt(2, idBarangLama);

                        if (ps.executeUpdate() == 0) {
                            conn.rollback();
                            return false;
                        }
                    }
                } else if (selisih < 0) {
                    try (PreparedStatement ps =
                            conn.prepareStatement(
                                    "UPDATE barang SET stok = stok - ? "
                                    + "WHERE id_barang = ? AND stok >= ?")) {
                        ps.setInt(1, -selisih);
                        ps.setInt(2, idBarangLama);
                        ps.setInt(3, -selisih);

                        if (ps.executeUpdate() == 0) {
                            conn.rollback();
                            return false;
                        }
                    }
                }

            } else {

                // Kembalikan stok barang lama
                try (PreparedStatement ps =
                        conn.prepareStatement(sqlKurangi)) {
                    ps.setInt(1, jumlahLama);
                    ps.setInt(2, idBarangLama);
                    ps.setInt(3, jumlahLama);

                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                // Tambahkan stok barang baru
                try (PreparedStatement ps =
                        conn.prepareStatement(sqlTambah)) {
                    ps.setInt(1, jumlahBaru);
                    ps.setInt(2, idBarangBaru);

                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }
            }

            // Perbarui data transaksi
            try (PreparedStatement ps =
                    conn.prepareStatement(sqlUpdate)) {
                ps.setInt(1, idBarangBaru);
                ps.setInt(2, jumlahBaru);
                ps.setDate(3, java.sql.Date.valueOf(
                        barangMasuk.getTanggalMasuk()));
                ps.setString(4, barangMasuk.getKeterangan());
                ps.setInt(5, barangMasuk.getIdMasuk());

                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            conn.rollback();
            System.out.println("Gagal mengubah transaksi: " + e.getMessage());
            return false;

        } finally {
            conn.setAutoCommit(true);
        }

    } catch (SQLException e) {
        System.out.println("Koneksi database gagal: " + e.getMessage());
        return false;
    }
}
}
