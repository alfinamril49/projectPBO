
package dao;

import model.Pengguna;

public class TesLogin {

    public static void main(String[] args) {

        PenggunaDAO penggunaDAO = new PenggunaDAO();

        Pengguna pengguna = penggunaDAO.login(
            "admin",
            "admin123"
        );

        if (pengguna != null) {

            System.out.println("Login berhasil!");
            System.out.println(
                "Nama: " + pengguna.getNamaLengkap()
            );
            System.out.println(
                "Username: " + pengguna.getUsername()
            );
            System.out.println(
                "Role: " + pengguna.getRole()
            );
            System.out.println(
                "Hak akses: " + pengguna.tampilkanHakAkses()
            );

        } else {

            System.out.println(
                "Login gagal! Username atau password salah."
            );
        }
    }
}
