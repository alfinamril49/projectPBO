
package model;

public class TestOOP {

    public static void main(String[] args) {

        Pengguna admin = new Admin(
            1, "admin", "admin123", "Administrator"
        );

        Pengguna petugas = new Petugas(
            2, "petugas", "petugas123", "Petugas Gudang"
        );

        System.out.println(admin.getNamaLengkap());
        System.out.println(admin.tampilkanHakAkses());

        System.out.println();

        System.out.println(petugas.getNamaLengkap());
        System.out.println(petugas.tampilkanHakAkses());
    }
}
