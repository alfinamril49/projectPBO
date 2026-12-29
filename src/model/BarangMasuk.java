
package model;

import java.time.LocalDate;

public class BarangMasuk {

    private int idMasuk;
    private int idBarang;
    private LocalDate tanggalMasuk;
    private int jumlah;
    private String keterangan;
    private String namaBarang;

    public BarangMasuk() {
    }

    public BarangMasuk(int idMasuk, int idBarang,
                       LocalDate tanggalMasuk,
                       int jumlah, String keterangan) {
        this.idMasuk = idMasuk;
        this.idBarang = idBarang;
        this.tanggalMasuk = tanggalMasuk;
        this.jumlah = jumlah;
        this.keterangan = keterangan;
    }

    public int getIdMasuk() {
        return idMasuk;
    }

    public void setIdMasuk(int idMasuk) {
        this.idMasuk = idMasuk;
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

    public LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(LocalDate tanggalMasuk) {
        this.tanggalMasuk = tanggalMasuk;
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
