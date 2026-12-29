package dao;

import config.koneksi;
import model.BarangKeluar;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class BarangKeluarDAO {

    public boolean insert(BarangKeluar barangKeluar) {

        if (barangKeluar.getJumlah() <= 0) {
            System.out.println("Jumlah barang keluar harus lebih dari 0!");
            return false;
        }
        if (barangKeluar.getTanggalKeluar() == null) {
            System.out.println("Tanggal barang keluar harus diisi!");
            return false;
        }

        String sqlKeluar = "INSERT INTO barang_keluar "
                + "(id_barang, tanggal, jumlah, keterangan) VALUES (?, ?, ?, ?)";

        String sqlStok = "UPDATE barang "
                + "SET stok = stok - ? WHERE id_barang = ? AND stok >= ?";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return false;
            }

            conn.setAutoCommit(false);

            try {
                // 1. Kurangi stok barang terlebih dahulu (cek agar tidak minus)
                try (PreparedStatement ps = conn.prepareStatement(sqlStok)) {
                    ps.setInt(1, barangKeluar.getJumlah());
                    ps.setInt(2, barangKeluar.getIdBarang());
                    ps.setInt(3, barangKeluar.getJumlah());

                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        System.out.println("Stok tidak mencukupi atau barang tidak ditemukan!");
                        return false;
                    }
                }

                // 2. Catat transaksi ke tabel barang_keluar
                try (PreparedStatement ps = conn.prepareStatement(sqlKeluar)) {
                    ps.setInt(1, barangKeluar.getIdBarang());
                    ps.setDate(2, java.sql.Date.valueOf(barangKeluar.getTanggalKeluar()));
                    ps.setInt(3, barangKeluar.getJumlah());
                    ps.setString(4, barangKeluar.getKeterangan());
                    ps.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Gagal mencatat barang keluar: " + e.getMessage());
                return false;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Gagal menghubungkan database: " + e.getMessage());
            return false;
        }
    }

    public List<BarangKeluar> getAll() {
        List<BarangKeluar> daftar = new ArrayList<>();

        String sql = "SELECT bk.*, b.nama_barang "
                + "FROM barang_keluar bk "
                + "JOIN barang b ON bk.id_barang = b.id_barang "
                + "ORDER BY bk.id_barang_keluar DESC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                BarangKeluar barang = new BarangKeluar();

                barang.setIdKeluar(rs.getInt("id_barang_keluar"));
                barang.setIdBarang(rs.getInt("id_barang"));
                barang.setJumlah(rs.getInt("jumlah"));

                if (rs.getDate("tanggal") != null) {
                    barang.setTanggalKeluar(
                            rs.getDate("tanggal").toLocalDate()
                    );
                }

                barang.setKeterangan(rs.getString("keterangan"));
                barang.setNamaBarang(rs.getString("nama_barang"));

                daftar.add(barang);
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil data barang keluar: "
                    + e.getMessage());
        }

        return daftar;
    }

    public List<BarangKeluar> cari(String keyword) {
        List<BarangKeluar> daftar = new ArrayList<>();

        String sql = "SELECT bk.*, b.nama_barang "
                + "FROM barang_keluar bk "
                + "JOIN barang b ON bk.id_barang = b.id_barang "
                + "WHERE b.nama_barang LIKE ? "
                + "ORDER BY bk.id_barang_keluar DESC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BarangKeluar barang = new BarangKeluar();

                    barang.setIdKeluar(rs.getInt("id_barang_keluar"));
                    barang.setIdBarang(rs.getInt("id_barang"));
                    barang.setJumlah(rs.getInt("jumlah"));

                    if (rs.getDate("tanggal") != null) {
                        barang.setTanggalKeluar(
                                rs.getDate("tanggal").toLocalDate()
                        );
                    }

                    barang.setKeterangan(rs.getString("keterangan"));
                    barang.setNamaBarang(rs.getString("nama_barang"));

                    daftar.add(barang);
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mencari barang keluar: " + e.getMessage());
        }

        return daftar;
    }

    public List<BarangKeluar> filterTanggal(
            LocalDate tanggalAwal, LocalDate tanggalAkhir) {

        List<BarangKeluar> daftar = new ArrayList<>();

        String sql = "SELECT bk.*, b.nama_barang "
                + "FROM barang_keluar bk "
                + "JOIN barang b ON bk.id_barang = b.id_barang "
                + "WHERE bk.tanggal BETWEEN ? AND ? "
                + "ORDER BY bk.id_barang_keluar DESC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(tanggalAwal));
            ps.setDate(2, java.sql.Date.valueOf(tanggalAkhir));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BarangKeluar barang = new BarangKeluar();

                    barang.setIdKeluar(rs.getInt("id_barang_keluar"));
                    barang.setIdBarang(rs.getInt("id_barang"));
                    barang.setJumlah(rs.getInt("jumlah"));

                    if (rs.getDate("tanggal") != null) {
                        barang.setTanggalKeluar(
                                rs.getDate("tanggal").toLocalDate()
                        );
                    }

                    barang.setKeterangan(rs.getString("keterangan"));
                    barang.setNamaBarang(rs.getString("nama_barang"));

                    daftar.add(barang);
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal memfilter barang keluar: "
                    + e.getMessage());
        }

        return daftar;
    }

    public boolean delete(int idKeluar) {

        String sqlAmbil = "SELECT id_barang, jumlah "
                + "FROM barang_keluar WHERE id_barang_keluar = ?";

        String sqlStok = "UPDATE barang "
                + "SET stok = stok + ? "
                + "WHERE id_barang = ?";

        String sqlHapus = "DELETE FROM barang_keluar "
                + "WHERE id_barang_keluar = ?";

        try (Connection conn = koneksi.getConnection()) {

            if (conn == null) {
                return false;
            }

            conn.setAutoCommit(false);

            try {
                int idBarang;
                int jumlah;

                try (PreparedStatement ps = conn.prepareStatement(sqlAmbil)) {
                    ps.setInt(1, idKeluar);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }

                        idBarang = rs.getInt("id_barang");
                        jumlah = rs.getInt("jumlah");
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlStok)) {
                    ps.setInt(1, jumlah);
                    ps.setInt(2, idBarang);

                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlHapus)) {
                    ps.setInt(1, idKeluar);

                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Gagal menghapus transaksi barang keluar: " + e.getMessage());
                return false;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Koneksi database gagal: " + e.getMessage());
            return false;
        }
    }

    public BarangKeluar getById(int idKeluar) {

        String sql = "SELECT bk.*, b.nama_barang "
                + "FROM barang_keluar bk "
                + "JOIN barang b ON bk.id_barang = b.id_barang "
                + "WHERE bk.id_barang_keluar = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idKeluar);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BarangKeluar barang = new BarangKeluar();

                    barang.setIdKeluar(rs.getInt("id_barang_keluar"));
                    barang.setIdBarang(rs.getInt("id_barang"));
                    barang.setJumlah(rs.getInt("jumlah"));
                    barang.setNamaBarang(rs.getString("nama_barang"));

                    if (rs.getDate("tanggal") != null) {
                        barang.setTanggalKeluar(
                                rs.getDate("tanggal").toLocalDate()
                        );
                    }

                    barang.setKeterangan(rs.getString("keterangan"));

                    return barang;
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil transaksi barang keluar: " + e.getMessage());
        }

        return null;
    }
}