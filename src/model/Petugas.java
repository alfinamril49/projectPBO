
package model;

public class Petugas extends Pengguna {

    public Petugas() {
        super();
        setRole("petugas");
    }

    public Petugas(int idPengguna, String username,
                   String password, String namaLengkap) {
        super(idPengguna, username, password,
              namaLengkap, "petugas");
    }

    @Override
    public String tampilkanHakAkses() {
        return "Petugas dapat mengelola barang dan transaksi stok.";
    }
}
