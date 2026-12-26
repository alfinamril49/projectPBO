
package model;

public class Admin extends Pengguna {

    public Admin() {
        super();
        setRole("admin");
    }

    public Admin(int idPengguna, String username,
                 String password, String namaLengkap) {
        super(idPengguna, username, password,
              namaLengkap, "admin");
    }

    @Override
    public String tampilkanHakAkses() {
        return "Admin dapat mengelola seluruh data dan pengguna.";
    }
}
