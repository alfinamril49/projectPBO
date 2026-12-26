
package model;

import java.util.Date;

public class BarangMasuk {
    private int idBarangMasuk;
    private int idBarang;
    private int jumlah;
    private Date tanggal;
    private String keterangan;

    public int getIdBarangMasuk() {
        return idBarangMasuk;
    }

    public void setIdBarangMasuk(int idBarangMasuk) {
        this.idBarangMasuk = idBarangMasuk;
    }

    public int getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(int idBarang) {
        this.idBarang = idBarang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public Date getTanggal() {
        return tanggal;
    }

    public void setTanggal(Date tanggal) {
        this.tanggal = tanggal;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
}
