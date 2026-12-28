
package model;

public class Barang {

    private int idBarang;
    private String kodeBarang;
    private String namaBarang;
    private int idKategori;
    private String satuan;
    private int stok;
    private int stokMinimum;
    private double harga;
    private String namaKategori;

    public Barang() {
    }

    public Barang(int idBarang, String kodeBarang,
                  String namaBarang, int idKategori,
                  String satuan, int stok,
                  int stokMinimum, double harga) {
        this.idBarang = idBarang;
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.idKategori = idKategori;
        this.satuan = satuan;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.harga = harga;
    }

    public int getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(int idBarang) {
        this.idBarang = idBarang;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public void setKodeBarang(String kodeBarang) {
        this.kodeBarang = kodeBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public int getIdKategori() {
        return idKategori;
    }

    public void setIdKategori(int idKategori) {
        this.idKategori = idKategori;
    }
    
    public String getnamaKategori() {
        return namaKategori;
    }
    
    public void setnamaKategori(String namaKategori){
        this.namaKategori = namaKategori;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public int getStokMinimum() {
        return stokMinimum;
    }

    public void setStokMinimum(int stokMinimum) {
        this.stokMinimum = stokMinimum;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public boolean isStokMenipis() {
        return stok <= stokMinimum;
    }
    
    @Override
    public String toString() {
        return namaBarang;
    }
}
