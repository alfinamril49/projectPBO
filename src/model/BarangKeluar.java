package model;

import java.time.LocalDate;

public class BarangKeluar {

    private int idKeluar;
    private int idBarang;
    private LocalDate tanggalKeluar;
    private int jumlah;
    private String keterangan;
    private String namaBarang;

    public BarangKeluar() {
    }

    public BarangKeluar(int idKeluar, int idBarang,
                        LocalDate tanggalKeluar,
                        int jumlah, String keterangan) {
        this.idKeluar = idKeluar;
        this.idBarang = idBarang;
        this.tanggalKeluar = tanggalKeluar;
        this.jumlah = jumlah;
        this.keterangan = keterangan;
    }

    public int getIdKeluar() {
        return idKeluar;
    }

    public void setIdKeluar(int idKeluar) {
        this.idKeluar = idKeluar;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public int getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(int idBarang) {
        this.idBarang = idBarang;
    }

    public LocalDate getTanggalKeluar() {
        return tanggalKeluar;
    }

    public void setTanggalKeluar(LocalDate tanggalKeluar) {
        this.tanggalKeluar = tanggalKeluar;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
}