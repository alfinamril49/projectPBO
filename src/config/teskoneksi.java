
package config;

import java.sql.Connection;

public class teskoneksi {

    public static void main(String[] args) {

        Connection conn = koneksi.getConnection();

        if (conn != null) {

            System.out.println("Database terhubung!");
            
            try {
                conn.close();
                System.out.println("Koneksi ditutup.");

            } catch (Exception e) {
                System.out.println(e.getMessage());
            }

        } else {

            System.out.println("Database tidak terhubung!");
        }
    }
}
