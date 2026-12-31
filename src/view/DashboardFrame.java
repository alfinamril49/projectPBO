
package view;

import model.Pengguna;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.DefaultComboBoxModel;
import java.awt.CardLayout;

import java.awt.*;
import java.util.ArrayList;
import dao.BarangDAO;
import dao.KategoriDAO;
import dao.BarangMasukDAO;


import model.Barang;
import model.Kategori;
import model.BarangMasuk;

import dao.BarangKeluarDAO;
import model.BarangKeluar;
import java.time.LocalDate;
import java.util.List;




public class DashboardFrame extends javax.swing.JFrame {
private final BarangKeluarDAO barangKeluarDAO = new BarangKeluarDAO();
    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(DashboardFrame.class.getName());

    private Pengguna pengguna;
    private DefaultTableModel modelTabel;
    private CardLayout cardLayout;
    private int idBarangDipilih = 0;
    private int idMasukDipilih = 0;
    private int idKategoriDipilih = 0;

    private final Color WARNA_SIDEBAR =
            new Color(30, 41, 59);

    private final Color WARNA_AKTIF =
            new Color(96, 165, 250);
    
    private List<Barang> daftarBarangKeluar = new ArrayList<>();
    
    

    public DashboardFrame(Pengguna pengguna) {
    initComponents();

    this.pengguna = pengguna;

    cardLayout = new CardLayout();
    PanelKonten.setLayout(cardLayout);

    PanelKonten.add(panelDataBarang, "DATA_BARANG");
    PanelKonten.add(panelBarangMasuk, "BARANG_MASUK");
    PanelKonten.add(panelBarangKeluar, "BARANG_KELUAR");
    PanelKonten.add(panelKategori, "KATEGORI");
    
    cardLayout.show(PanelKonten, "DATA_BARANG");

    setTitle("Dashboard - Aplikasi Manajemen Stok");
    setLocationRelativeTo(null);
    setResizable(false);
    
    
    tampilkanKategori();
    aturTabel();
    tampilkanBarangMasuk();
    tampilkanTabelBarangMasuk();
    tampilkanDaftarBarangKeluar();
    tampilkanDataKategori();
    aturTabel();
    aturHakAkses();
}

    private void aturTabel() {
        modelTabel = new DefaultTableModel(
        new Object[][] {},
        new String[] {
        "No.",
        "Kode Barang",
        "Nama Barang",
        "Kategori",
        "Stok",
        "Harga"
}
                
        ) {
        @Override
        public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex == 0 || columnIndex == 4) {
            return Integer.class;
        }

        if (columnIndex == 5) {
            return Double.class;
        }

        return String.class;
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    tblBarang.setModel(modelTabel);

    aturTampilanTabel(tblBarang, 2, Color.BLACK);

    tampilkanDataBarang();
}
    
private void tampilkanDataBarang() {
    modelTabel.setRowCount(0);

    BarangDAO dao = new BarangDAO();
    List<Barang> daftarBarang = dao.getAll();

    int nomor = 1;

    for (Barang barang : daftarBarang) {
        Object[] baris = {
            nomor++,
            barang.getKodeBarang(),
            barang.getNamaBarang(),
            barang.getnamaKategori(),
            barang.getStok(),
            barang.getHarga()
        };

        modelTabel.addRow(baris);
    }
}

private void tampilkanBarangMasuk() {

    DefaultComboBoxModel<Barang> model =
            new DefaultComboBoxModel<>();

    model.addElement(null);

    BarangDAO dao = new BarangDAO();

    List<Barang> daftar = dao.getAll();

    for (Barang barang : daftar) {
        model.addElement(barang);
    }

    cbPilihBarang.setModel(model);
}

private void tampilkanHalaman(String namaHalaman) {
    cardLayout.show(PanelKonten, namaHalaman);
}

private void tampilkanKategori() {
    DefaultComboBoxModel<Kategori> model =
        new DefaultComboBoxModel<>();

    Kategori pilihanAwal =
        new Kategori(0, "-- Pilih Kategori --");

    model.addElement(pilihanAwal);

    KategoriDAO dao = new KategoriDAO();

    List<Kategori> daftar = dao.getAll();

    for (Kategori kategori : daftar) {
        model.addElement(kategori);
    }

    cbKategori.setModel(model);
}

private void isiTabelKategori(List<Kategori> daftar) {
    DefaultTableModel model = new DefaultTableModel(
        new Object[][] {},
        new String[] {
            "ID Kategori",
            "Nama Kategori",
            "Keterangan"
        }
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    for (Kategori kategori : daftar) {
        model.addRow(new Object[] {
            kategori.getIdKategori(),
            kategori.getNamaKategori(),
            kategori.getKeterangan() == null ? "" : kategori.getKeterangan()
        });
    }

    tblKategori.setModel(model);
}

private void tampilkanDataKategori() {
    KategoriDAO dao = new KategoriDAO();
    isiTabelKategori(dao.getAll());
}

    private void resetFormKategori() {
        idKategoriDipilih = 0;
        txtIDKategori.setText("");
        txtNamaKategori.setText("");
        txtKeterangankategori.setText("");
        tblKategori.clearSelection();
        txtNamaKategori.requestFocus();
    }




    private void cariKategori() {
        String keyword = txtCariKategori.getText().trim();
        KategoriDAO dao = new KategoriDAO();

        if (keyword.isEmpty()) {
            isiTabelKategori(dao.getAll());
        } else {
            isiTabelKategori(dao.cari(keyword));
        }
    }



private void tampilkanTabelBarangMasuk() {

    DefaultTableModel model = new DefaultTableModel(
        new Object[][] {},
        new String[] {
            "ID",
            "No.",
            "Nama Barang",
            "Jumlah",
            "Tanggal",
            "Keterangan"
        }
    );

    BarangMasukDAO dao = new BarangMasukDAO();
    List<BarangMasuk> daftar = dao.getAll();

    int nomor = 1;

    for (BarangMasuk barang : daftar) {

        model.addRow(new Object[] {
            barang.getIdMasuk(),
            nomor++,
            barang.getNamaBarang(),
            barang.getJumlah(),
            barang.getTanggalMasuk(),
            barang.getKeterangan()
        });
    }

    tblBarangMasuk.setModel(model);

    // Sembunyikan kolom ID
    tblBarangMasuk.getColumnModel().getColumn(0).setMinWidth(0);
    tblBarangMasuk.getColumnModel().getColumn(0).setMaxWidth(0);
    tblBarangMasuk.getColumnModel().getColumn(0).setPreferredWidth(0);
}


private void sembunyikanKolomIdBarangMasuk() {
    tblBarangMasuk.getColumnModel().getColumn(0)
            .setMinWidth(0);

    tblBarangMasuk.getColumnModel().getColumn(0)
            .setMaxWidth(0);

    tblBarangMasuk.getColumnModel().getColumn(0)
            .setPreferredWidth(0);
}

private void cariTabelBarangMasuk() {
    String keyword = txtCariBarangMasuk.getText().trim();

    DefaultTableModel model = new DefaultTableModel(
            new Object[][] {},
            new String[] {
                "No.",
                "Nama Barang",
                "Jumlah",
                "Tanggal",
                "Keterangan"
            }
    );

    BarangMasukDAO dao = new BarangMasukDAO();
    List<BarangMasuk> daftar = dao.cari(keyword);

    int nomor = 1;

    for (BarangMasuk barang : daftar) {
        model.addRow(new Object[] {
            barang.getIdMasuk(),
            nomor++,
            barang.getNamaBarang(),
            barang.getJumlah(),
            barang.getTanggalMasuk(),
            barang.getKeterangan()
        });
    }

    tblBarangMasuk.setModel(model);
}

private void tampilkanHasilFilterTanggal() {

    String tanggalAwalText = txtTanggalAwal.getText().trim();
    String tanggalAkhirText = txtTanggalAkhir.getText().trim();

    if (tanggalAwalText.isEmpty()
            || tanggalAkhirText.isEmpty()) {

        JOptionPane.showMessageDialog(this,
                "Tanggal awal dan tanggal akhir harus diisi!");
        return;
    }

    try {
        LocalDate tanggalAwal = LocalDate.parse(tanggalAwalText);
        LocalDate tanggalAkhir = LocalDate.parse(tanggalAkhirText);

        if (tanggalAwal.isAfter(tanggalAkhir)) {
            JOptionPane.showMessageDialog(this,
                    "Tanggal awal tidak boleh melebihi tanggal akhir!");
            return;
        }

        BarangMasukDAO dao = new BarangMasukDAO();

        List<BarangMasuk> daftar =
                dao.filterTanggal(tanggalAwal, tanggalAkhir);

        DefaultTableModel model = new DefaultTableModel(
                new Object[][] {},
                new String[] {
                    "No.",
                    "Nama Barang",
                    "Jumlah",
                    "Tanggal",
                    "Keterangan"
                }
        );

        int nomor = 1;

        for (BarangMasuk barang : daftar) {
            model.addRow(new Object[] {
                nomor++,
                barang.getNamaBarang(),
                barang.getJumlah(),
                barang.getTanggalMasuk(),
                barang.getKeterangan()
            });
        }

        tblBarangMasuk.setModel(model);

        if (daftar.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Tidak ada transaksi pada rentang tanggal tersebut!");
        }

    } catch (java.time.format.DateTimeParseException e) {
        JOptionPane.showMessageDialog(this,
                "Format tanggal harus yyyy-MM-dd!");
    }
}

    private void tampilkanDaftarBarangKeluar() {

    daftarBarangKeluar.clear();

    DefaultComboBoxModel<String> model =
            new DefaultComboBoxModel<>();

    model.addElement("-- Pilih Barang --");

    BarangDAO dao = new BarangDAO();

    daftarBarangKeluar = dao.getAll();

    for (Barang barang : daftarBarangKeluar) {
        model.addElement(
                barang.getKodeBarang() + " - "
                + barang.getNamaBarang()
        );
    }

    cbBarangKeluar.setModel(model);
}
    
    private void tampilkanStokKeluar() {

    int index = cbBarangKeluar.getSelectedIndex();

    if (index <= 0) {
        txtStokTersedia.setText("");
        return;
    }

    Barang barang = daftarBarangKeluar.get(index - 1);

    txtStokTersedia.setText(
            String.valueOf(barang.getStok())
    );
}


    private void aturTampilanTabel(
            JTable tabel, int tebal, Color warnaGaris) {

        tabel.setShowGrid(false);
        tabel.setIntercellSpacing(new Dimension(0, 0));
        tabel.setRowHeight(28);

        jScrollPane3.setBorder(
        BorderFactory.createLineBorder(warnaGaris, tebal));

        Color barisGenap = Color.WHITE;
        Color barisGanjil = new Color(241, 245, 249);
        Color barisDipilih = new Color(191, 219, 254);

        JTableHeader header = tabel.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 32));

        header.setDefaultRenderer((table, value, isSelected,
                hasFocus, row, column) -> {

            JLabel lbl = new JLabel(value == null ? "" : value.toString());
            lbl.setOpaque(true);
            lbl.setBackground(new Color(30, 64, 175));
            lbl.setForeground(Color.WHITE);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setHorizontalAlignment(SwingConstants.CENTER);

            int kiri = (column == 0) ? tebal : 0;

            lbl.setBorder(BorderFactory.createMatteBorder(
                    tebal, kiri, tebal, tebal, warnaGaris));

            return lbl;
        });

        DefaultTableCellRenderer cellRenderer =
                new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                JComponent c = (JComponent)
                        super.getTableCellRendererComponent(
                                table, value, isSelected, hasFocus,
                                row, column);

                c.setOpaque(true);

                if (isSelected) {
                    c.setBackground(barisDipilih);
                    c.setForeground(Color.BLACK);
                } else {
                    c.setBackground(
                            row % 2 == 0 ? barisGenap : barisGanjil);
                    c.setForeground(Color.BLACK);
                }

                int atas = (row == 0) ? tebal : 0;
                int kiri = (column == 0) ? tebal : 0;

                c.setBorder(BorderFactory.createMatteBorder(
                        atas, kiri, tebal, tebal, warnaGaris));

                return c;
            }
        };

        tabel.setDefaultRenderer(Object.class, cellRenderer);
        tabel.setDefaultRenderer(Number.class, cellRenderer);
        tabel.setDefaultRenderer(Integer.class, cellRenderer);
    }

    private void aturSidebarAwal() {
        jPanel1.setBackground(WARNA_SIDEBAR);

        JButton[] tombolMenu = {
            btnDataBarang, btnKategori, btnBarangKeluar,
            btnBarangMasuk, btnRiwayat, btnLaporan
        };

        for (JButton btn : tombolMenu) {
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setOpaque(true);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setForeground(Color.WHITE);
            btn.setBackground(WARNA_SIDEBAR);
        }

        setMenuAktif(btnDataBarang);
    }

    private void setMenuAktif(JButton tombolAktif) {
        JButton[] semuaTombol = {
            btnDataBarang, btnKategori, btnBarangKeluar,
            btnBarangMasuk, btnRiwayat, btnLaporan
        };

        for (JButton btn : semuaTombol) {
            btn.setBackground(WARNA_SIDEBAR);
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        }

        tombolAktif.setBackground(WARNA_AKTIF);
        tombolAktif.setForeground(Color.BLACK);
        tombolAktif.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    private void aturHakAkses() {
        aturSidebarAwal();
    }
    
    private void kosongkanForm() {
    txtKodeBarang.setText("");
    txtNamaBarang.setText("");
    cbKategori.setSelectedIndex(0);
    txtStok.setText("");
    txtHarga.setText("");

    idBarangDipilih = 0;

    tblBarang.clearSelection();
    txtKodeBarang.requestFocus();

}

    private void kosongkanFormBarangKeluar() {
        cbBarangKeluar.setSelectedIndex(0);
        txtStokTersedia.setText("");
        txtJmlKeluar.setText("");
        txtTglKeluar.setText(LocalDate.now().toString());
        txtKeterangan.setText("");
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel1 = new RoundedPanel(20);
        btnDataBarang = new javax.swing.JButton();
        btnKategori = new javax.swing.JButton();
        btnBarangKeluar = new javax.swing.JButton();
        btnBarangMasuk = new javax.swing.JButton();
        btnRiwayat = new javax.swing.JButton();
        btnLaporan = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        PanelKonten = new javax.swing.JPanel();
        panelDataBarang = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblBarang = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtKodeBarang = new javax.swing.JTextField();
        txtNamaBarang = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        txtStok = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        txtHarga = new javax.swing.JTextField();
        cbKategori = new javax.swing.JComboBox<>();
        btnSimpan = new javax.swing.JButton();
        btnTambah = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        panelBarangMasuk = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        PilihBarang = new javax.swing.JLabel();
        KodeBarang = new javax.swing.JLabel();
        JmlMasuk = new javax.swing.JLabel();
        TglMasuk = new javax.swing.JLabel();
        Stok = new javax.swing.JLabel();
        Keterangan = new javax.swing.JLabel();
        txtKodeBarangM = new javax.swing.JTextField();
        txtStokM = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblBarangMasuk = new javax.swing.JTable();
        btnSimpanM = new javax.swing.JButton();
        btnBatalM = new javax.swing.JButton();
        btnResetM = new javax.swing.JButton();
        cbPilihBarang = new javax.swing.JComboBox<>();
        txtJmlMasuk = new javax.swing.JTextField();
        txtTglMasuk = new javax.swing.JTextField();
        txtKeteranganM = new javax.swing.JTextField();
        txtCariBarangMasuk = new javax.swing.JTextField();
        Keterangan2 = new javax.swing.JLabel();
        txtTanggalAwal = new javax.swing.JTextField();
        Stok1 = new javax.swing.JLabel();
        Stok2 = new javax.swing.JLabel();
        txtTanggalAkhir = new javax.swing.JTextField();
        btnFilterTanggal = new javax.swing.JButton();
        btnTampilkanSemua = new javax.swing.JButton();
        btnHapusBarangMasuk = new javax.swing.JButton();
        btnEditBarangMasuk = new javax.swing.JButton();
        panelBarangKeluar = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        cbBarangKeluar = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        txtStokTersedia = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtJmlKeluar = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtTglKeluar = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        txtKeterangan = new javax.swing.JTextField();
        btnSimpanBrngK = new javax.swing.JButton();
        btnBatalK = new javax.swing.JButton();
        jLabel14 = new javax.swing.JLabel();
        panelKategori = new javax.swing.JPanel();
        JudulKategori = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        LabelKategori = new javax.swing.JLabel();
        IDKategori = new javax.swing.JLabel();
        txtIDKategori = new javax.swing.JTextField();
        NamaKategori = new javax.swing.JLabel();
        txtNamaKategori = new javax.swing.JTextField();
        btnSimpanKategori = new javax.swing.JButton();
        btnEditKategori = new javax.swing.JButton();
        btnHapusKategori = new javax.swing.JButton();
        btnBatalKategori = new javax.swing.JButton();
        KeteranganKategori = new javax.swing.JLabel();
        txtKeterangankategori = new javax.swing.JTextField();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblKategori = new javax.swing.JTable();
        DaftarKategori = new javax.swing.JLabel();
        txtCariKategori = new javax.swing.JTextField();
        CariKategori = new javax.swing.JLabel();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(204, 204, 204));

        btnDataBarang.setText("Data Barang");
        btnDataBarang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDataBarangActionPerformed(evt);
            }
        });

        btnKategori.setText("Kategori");
        btnKategori.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKategoriActionPerformed(evt);
            }
        });

        btnBarangKeluar.setText("Barang keluar");
        btnBarangKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBarangKeluarActionPerformed(evt);
            }
        });

        btnBarangMasuk.setText("Barang masuk");
        btnBarangMasuk.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBarangMasukActionPerformed(evt);
            }
        });

        btnRiwayat.setText("Riwayat");
        btnRiwayat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRiwayatActionPerformed(evt);
            }
        });

        btnLaporan.setText("Laporan");
        btnLaporan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLaporanActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnBarangMasuk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnBarangKeluar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnRiwayat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnLaporan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnKategori, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnDataBarang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(23, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(btnDataBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnBarangMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnBarangKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnRiwayat, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(204, 204, 204));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Data Barang");

        tblBarang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "No", "Kode Barang", "Nama Barang", "Kategori", "Stok", "Harga"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.Double.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        tblBarang.setGridColor(new java.awt.Color(0, 0, 0));
        tblBarang.setSelectionBackground(new java.awt.Color(204, 204, 204));
        tblBarang.setShowGrid(true);
        tblBarang.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblBarangMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblBarang);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane3)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(202, 202, 202))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 331, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel7.setText("Stok");

        jLabel8.setText("Kode Barang");

        txtKodeBarang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtKodeBarangActionPerformed(evt);
            }
        });

        txtNamaBarang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNamaBarangActionPerformed(evt);
            }
        });

        jLabel9.setText("Nama Barang");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setText("Input Barang");

        jLabel11.setText("Kategori");

        jLabel12.setText("Harga");

        cbKategori.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbKategoriActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(txtNamaBarang)
                        .addComponent(jLabel11)
                        .addComponent(jLabel7)
                        .addComponent(jLabel8)
                        .addComponent(txtKodeBarang)
                        .addComponent(jLabel9)
                        .addComponent(txtHarga)
                        .addComponent(txtStok)
                        .addComponent(jLabel12)
                        .addComponent(cbKategori, 0, 147, Short.MAX_VALUE))
                    .addComponent(jLabel10))
                .addContainerGap(59, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel10)
                .addGap(27, 27, 27)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtKodeBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNamaBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtStok, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtHarga, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(71, 71, 71))
        );

        btnSimpan.setText("Simpan");
        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanActionPerformed(evt);
            }
        });

        btnTambah.setText("Tambah");
        btnTambah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahActionPerformed(evt);
            }
        });

        btnEdit.setText("Edit");
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });

        btnHapus.setText("Hapus");
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });

        btnBatal.setText("Batal");
        btnBatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatalActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelDataBarangLayout = new javax.swing.GroupLayout(panelDataBarang);
        panelDataBarang.setLayout(panelDataBarangLayout);
        panelDataBarangLayout.setHorizontalGroup(
            panelDataBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDataBarangLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelDataBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelDataBarangLayout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(panelDataBarangLayout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addComponent(btnSimpan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnTambah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEdit)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnBatal)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 384, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        panelDataBarangLayout.setVerticalGroup(
            panelDataBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDataBarangLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelDataBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 394, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(28, 28, 28)
                .addGroup(panelDataBarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan)
                    .addComponent(btnTambah)
                    .addComponent(btnEdit)
                    .addComponent(btnHapus)
                    .addComponent(btnBatal))
                .addContainerGap(195, Short.MAX_VALUE))
        );

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel15.setText("Barang Masuk");

        PilihBarang.setText("Pilih Barang");

        KodeBarang.setText("Kode Barang");

        JmlMasuk.setText("Jumlah Masuk");

        TglMasuk.setText("Tanggal Masuk");

        Stok.setText("Stok ");

        Keterangan.setText("Keterangan");

        txtKodeBarangM.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtKodeBarangMActionPerformed(evt);
            }
        });

        tblBarangMasuk.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4", "Title 5"
            }
        ));
        tblBarangMasuk.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblBarangMasukMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblBarangMasuk);

        btnSimpanM.setText("Simpan");
        btnSimpanM.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanMActionPerformed(evt);
            }
        });

        btnBatalM.setText("Batal");
        btnBatalM.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatalMActionPerformed(evt);
            }
        });

        btnResetM.setText("Reset");
        btnResetM.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetMActionPerformed(evt);
            }
        });

        cbPilihBarang.setModel(new javax.swing.DefaultComboBoxModel<Barang>());

        txtCariBarangMasuk.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCariBarangMasukActionPerformed(evt);
            }
        });

        Keterangan2.setText("Cari Nama Barang");

        txtTanggalAwal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTanggalAwalActionPerformed(evt);
            }
        });

        Stok1.setText("Filter Tanggal");

        Stok2.setText("s/d");

        txtTanggalAkhir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTanggalAkhirActionPerformed(evt);
            }
        });

        btnFilterTanggal.setText("Filter");
        btnFilterTanggal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFilterTanggalActionPerformed(evt);
            }
        });

        btnTampilkanSemua.setText("Tampilkan Semua");
        btnTampilkanSemua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTampilkanSemuaActionPerformed(evt);
            }
        });

        btnHapusBarangMasuk.setText("Hapus Transaksi");
        btnHapusBarangMasuk.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusBarangMasukActionPerformed(evt);
            }
        });

        btnEditBarangMasuk.setText("Edit Transaksi");
        btnEditBarangMasuk.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditBarangMasukActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panelBarangMasukLayout = new javax.swing.GroupLayout(panelBarangMasuk);
        panelBarangMasuk.setLayout(panelBarangMasukLayout);
        panelBarangMasukLayout.setHorizontalGroup(
            panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBarangMasukLayout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addGroup(panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelBarangMasukLayout.createSequentialGroup()
                        .addComponent(btnSimpanM)
                        .addGap(54, 54, 54)
                        .addComponent(btnBatalM)
                        .addGap(51, 51, 51)
                        .addComponent(btnResetM)
                        .addGap(46, 46, 46)
                        .addComponent(btnHapusBarangMasuk)
                        .addGap(39, 39, 39)
                        .addComponent(btnEditBarangMasuk)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(panelBarangMasukLayout.createSequentialGroup()
                        .addGroup(panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelBarangMasukLayout.createSequentialGroup()
                                .addComponent(Keterangan2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtCariBarangMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addGroup(panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(panelBarangMasukLayout.createSequentialGroup()
                                        .addComponent(Stok1)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(txtTanggalAwal, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(Stok2)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(txtTanggalAkhir, javax.swing.GroupLayout.DEFAULT_SIZE, 87, Short.MAX_VALUE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(btnFilterTanggal)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnTampilkanSemua))
                                    .addGroup(panelBarangMasukLayout.createSequentialGroup()
                                        .addGap(56, 56, 56)
                                        .addComponent(jLabel15)
                                        .addGap(0, 0, Short.MAX_VALUE))))
                            .addComponent(jScrollPane2))
                        .addGap(37, 37, 37))))
            .addGroup(panelBarangMasukLayout.createSequentialGroup()
                .addGap(117, 117, 117)
                .addGroup(panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelBarangMasukLayout.createSequentialGroup()
                        .addComponent(KodeBarang)
                        .addGap(32, 32, 32)
                        .addComponent(txtKodeBarangM))
                    .addGroup(panelBarangMasukLayout.createSequentialGroup()
                        .addComponent(PilihBarang)
                        .addGap(38, 38, 38)
                        .addComponent(cbPilihBarang, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(panelBarangMasukLayout.createSequentialGroup()
                        .addComponent(Stok)
                        .addGap(74, 74, 74)
                        .addComponent(txtStokM, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(116, 116, 116)
                .addGroup(panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(JmlMasuk)
                    .addComponent(TglMasuk)
                    .addComponent(Keterangan))
                .addGap(30, 30, 30)
                .addGroup(panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(txtTglMasuk, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtKeteranganM, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtJmlMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        panelBarangMasukLayout.setVerticalGroup(
            panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBarangMasukLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(jLabel15)
                .addGap(28, 28, 28)
                .addGroup(panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(panelBarangMasukLayout.createSequentialGroup()
                        .addGroup(panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelBarangMasukLayout.createSequentialGroup()
                                .addComponent(JmlMasuk)
                                .addGap(37, 37, 37)
                                .addGroup(panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(TglMasuk)
                                    .addComponent(txtTglMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(txtJmlMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(31, 31, 31)
                        .addGroup(panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(Keterangan)
                            .addComponent(txtKeteranganM, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(panelBarangMasukLayout.createSequentialGroup()
                        .addGroup(panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(PilihBarang)
                            .addComponent(cbPilihBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(34, 34, 34)
                        .addGroup(panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(KodeBarang)
                            .addComponent(txtKodeBarangM, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(28, 28, 28)
                        .addGroup(panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(Stok)
                            .addComponent(txtStokM, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(Keterangan2)
                    .addComponent(txtCariBarangMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTanggalAwal, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Stok1)
                    .addComponent(Stok2)
                    .addComponent(txtTanggalAkhir, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnFilterTanggal)
                    .addComponent(btnTampilkanSemua))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 233, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(panelBarangMasukLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanM)
                    .addComponent(btnBatalM)
                    .addComponent(btnResetM)
                    .addComponent(btnHapusBarangMasuk)
                    .addComponent(btnEditBarangMasuk))
                .addContainerGap(44, Short.MAX_VALUE))
        );

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setText("Barang Keluar");

        jLabel3.setText("Pilih Barang");

        cbBarangKeluar.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbBarangKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbBarangKeluarActionPerformed(evt);
            }
        });

        jLabel4.setText("Stok Tersedia");

        jLabel5.setText("Jumlah Keluar");

        jLabel6.setText("Tanggal Keluar");

        jLabel13.setText("Keterangan");

        btnSimpanBrngK.setText("Simpan");
        btnSimpanBrngK.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanBrngKActionPerformed(evt);
            }
        });

        btnBatalK.setText("Batal");
        btnBatalK.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatalKActionPerformed(evt);
            }
        });

        jLabel14.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel14.setText("Form Barang Keluar");

        javax.swing.GroupLayout panelBarangKeluarLayout = new javax.swing.GroupLayout(panelBarangKeluar);
        panelBarangKeluar.setLayout(panelBarangKeluarLayout);
        panelBarangKeluarLayout.setHorizontalGroup(
            panelBarangKeluarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBarangKeluarLayout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(panelBarangKeluarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelBarangKeluarLayout.createSequentialGroup()
                        .addGroup(panelBarangKeluarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtKeterangan, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(panelBarangKeluarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel3)
                                .addComponent(jLabel14)
                                .addComponent(cbBarangKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel4)
                                .addComponent(jLabel5)
                                .addGroup(panelBarangKeluarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(txtStokTersedia, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(panelBarangKeluarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel13)
                                        .addGroup(panelBarangKeluarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(jLabel6)
                                            .addComponent(txtJmlKeluar)
                                            .addComponent(txtTglKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelBarangKeluarLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(panelBarangKeluarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelBarangKeluarLayout.createSequentialGroup()
                                .addComponent(btnSimpanBrngK)
                                .addGap(18, 18, 18)
                                .addComponent(btnBatalK))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelBarangKeluarLayout.createSequentialGroup()
                                .addComponent(jLabel2)
                                .addGap(80, 80, 80)))))
                .addContainerGap(38, Short.MAX_VALUE))
        );
        panelBarangKeluarLayout.setVerticalGroup(
            panelBarangKeluarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBarangKeluarLayout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addComponent(jLabel14)
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbBarangKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtStokTersedia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtJmlKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTglKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtKeterangan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 26, Short.MAX_VALUE)
                .addGroup(panelBarangKeluarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanBrngK)
                    .addComponent(btnBatalK))
                .addGap(22, 22, 22))
        );

        JudulKategori.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        JudulKategori.setText("Data Kategori");

        LabelKategori.setText("Tambah / Edit Kategori");

        IDKategori.setText("ID Kategori");

        NamaKategori.setText("Nama Kategori");

        btnSimpanKategori.setText("Simpan");
        btnSimpanKategori.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanKategoriActionPerformed(evt);
            }
        });

        btnEditKategori.setText("Edit");
        btnEditKategori.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditKategoriActionPerformed(evt);
            }
        });

        btnHapusKategori.setText("Hapus");
        btnHapusKategori.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusKategoriActionPerformed(evt);
            }
        });

        btnBatalKategori.setText("Batal");
        btnBatalKategori.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatalKategoriActionPerformed(evt);
            }
        });

        KeteranganKategori.setText("Keterangan Kategori");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(btnSimpanKategori)
                        .addGap(18, 18, 18)
                        .addComponent(btnEditKategori)
                        .addGap(18, 18, 18)
                        .addComponent(btnHapusKategori)
                        .addGap(18, 18, 18)
                        .addComponent(btnBatalKategori))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(LabelKategori, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(IDKategori)
                            .addComponent(txtIDKategori))
                        .addGap(65, 65, 65)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(NamaKategori)
                            .addComponent(txtNamaKategori))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 51, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(KeteranganKategori)
                    .addComponent(txtKeterangankategori, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(54, 54, 54))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(LabelKategori)
                .addGap(18, 18, 18)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(IDKategori)
                    .addComponent(NamaKategori)
                    .addComponent(KeteranganKategori))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtIDKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNamaKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtKeterangankategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 26, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanKategori)
                    .addComponent(btnEditKategori)
                    .addComponent(btnHapusKategori)
                    .addComponent(btnBatalKategori))
                .addGap(17, 17, 17))
        );

        tblKategori.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "ID Kategori", "Nama Kategori", "Keterangan"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        tblKategori.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblKategoriMouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(tblKategori);

        DaftarKategori.setText("Daftar Kategori");

        txtCariKategori.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCariKategoriActionPerformed(evt);
            }
        });
        txtCariKategori.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCariKategoriKeyReleased(evt);
            }
        });

        CariKategori.setText("Cari Kategori:");

        javax.swing.GroupLayout panelKategoriLayout = new javax.swing.GroupLayout(panelKategori);
        panelKategori.setLayout(panelKategoriLayout);
        panelKategoriLayout.setHorizontalGroup(
            panelKategoriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKategoriLayout.createSequentialGroup()
                .addGroup(panelKategoriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelKategoriLayout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addGroup(panelKategoriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(panelKategoriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(panelKategoriLayout.createSequentialGroup()
                                    .addComponent(DaftarKategori)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(CariKategori)
                                    .addGap(18, 18, 18)
                                    .addComponent(txtCariKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addComponent(jScrollPane4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 610, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(panelKategoriLayout.createSequentialGroup()
                        .addGap(270, 270, 270)
                        .addComponent(JudulKategori)))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        panelKategoriLayout.setVerticalGroup(
            panelKategoriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKategoriLayout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addComponent(JudulKategori)
                .addGap(18, 18, 18)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelKategoriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(DaftarKategori)
                    .addComponent(CariKategori)
                    .addComponent(txtCariKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(21, 21, 21)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 234, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(38, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout PanelKontenLayout = new javax.swing.GroupLayout(PanelKonten);
        PanelKonten.setLayout(PanelKontenLayout);
        PanelKontenLayout.setHorizontalGroup(
            PanelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 798, Short.MAX_VALUE)
            .addGroup(PanelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(panelDataBarang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(PanelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(panelBarangMasuk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(PanelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(PanelKontenLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(panelBarangKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
            .addGroup(PanelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(PanelKontenLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(panelKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        PanelKontenLayout.setVerticalGroup(
            PanelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 650, Short.MAX_VALUE)
            .addGroup(PanelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(panelDataBarang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(PanelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(panelBarangMasuk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(PanelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(PanelKontenLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(panelBarangKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
            .addGroup(PanelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(PanelKontenLayout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(panelKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(PanelKonten, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(PanelKonten, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 62, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBarangKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBarangKeluarActionPerformed
        tampilkanHalaman("BARANG_KELUAR");
        setMenuAktif(btnBarangKeluar);
    }//GEN-LAST:event_btnBarangKeluarActionPerformed

    private void btnRiwayatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRiwayatActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRiwayatActionPerformed

    private void btnLaporanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLaporanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnLaporanActionPerformed

    private void txtKodeBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtKodeBarangActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtKodeBarangActionPerformed

    private void txtNamaBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNamaBarangActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNamaBarangActionPerformed

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        kosongkanForm();
    }//GEN-LAST:event_btnTambahActionPerformed

    private void cbKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbKategoriActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbKategoriActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        try {
        // Ambil data dari form
        String kode = txtKodeBarang.getText().trim();
        String nama = txtNamaBarang.getText().trim();
        String stokText = txtStok.getText().trim();
        String hargaText = txtHarga.getText().trim();

        // Validasi input kosong
        if (kode.isEmpty() || nama.isEmpty()
                || stokText.isEmpty() || hargaText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Semua data harus diisi!");
            return;
        }

        // Ambil kategori yang dipilih
        Kategori kategori = (Kategori) cbKategori.getSelectedItem();

        if (kategori == null || kategori.getIdKategori() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Silakan pilih kategori barang!");
            return;
        }

        // Validasi angka
        int stok = Integer.parseInt(stokText);
        double harga = Double.parseDouble(hargaText);

        if (stok < 0 || harga < 0) {
            JOptionPane.showMessageDialog(this,
                    "Stok dan harga tidak boleh negatif!");
            return;
        }

        // Buat objek barang
        Barang barang = new Barang();
        barang.setKodeBarang(kode);
        barang.setNamaBarang(nama);
        barang.setIdKategori(kategori.getIdKategori());
        barang.setStok(stok);
        barang.setHarga(harga);

        // Simpan ke database
        BarangDAO dao = new BarangDAO();

        if (dao.insert(barang)) {
            JOptionPane.showMessageDialog(this,
                    "Barang berhasil disimpan!");

            tampilkanDataBarang();
            kosongkanForm();

        } else {
            JOptionPane.showMessageDialog(this,
                    "Barang gagal disimpan. Periksa koneksi atau kode barang.");
        }

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this,
                "Stok harus berupa bilangan bulat dan harga harus berupa angka!");
    }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
         // Pastikan barang sudah dipilih
    if (idBarangDipilih == 0) {
        JOptionPane.showMessageDialog(this,
                "Pilih barang dari tabel terlebih dahulu!");
        return;
    }

    try {
        String kode = txtKodeBarang.getText().trim();
        String nama = txtNamaBarang.getText().trim();
        String stokText = txtStok.getText().trim();
        String hargaText = txtHarga.getText().trim();

        // Validasi input
        if (kode.isEmpty() || nama.isEmpty()
                || stokText.isEmpty() || hargaText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Semua data harus diisi!");
            return;
        }

        Kategori kategori =
                (Kategori) cbKategori.getSelectedItem();

        if (kategori == null || kategori.getIdKategori() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Silakan pilih kategori!");
            return;
        }

        int stok = Integer.parseInt(stokText);
        double harga = Double.parseDouble(hargaText);

        if (stok < 0 || harga < 0) {
            JOptionPane.showMessageDialog(this,
                    "Stok dan harga tidak boleh negatif!");
            return;
        }

        // Membuat objek barang
        Barang barang = new Barang();
        barang.setIdBarang(idBarangDipilih);
        barang.setKodeBarang(kode);
        barang.setNamaBarang(nama);
        barang.setIdKategori(kategori.getIdKategori());
        barang.setStok(stok);
        barang.setHarga(harga);

        // Memperbarui database
        BarangDAO dao = new BarangDAO();

        if (dao.update(barang)) {
            JOptionPane.showMessageDialog(this,
                    "Data barang berhasil diperbarui!");

            tampilkanDataBarang();
            kosongkanForm();
            idBarangDipilih = 0;

        } else {
            JOptionPane.showMessageDialog(this,
                    "Data barang gagal diperbarui. "
                    + "Periksa kode barang dan koneksi database.");
        }

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this,
                "Stok harus bilangan bulat dan harga harus berupa angka!");
    }
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
    if (idBarangDipilih == 0) {
        JOptionPane.showMessageDialog(this,
                "Pilih barang yang ingin dihapus!");
        return;
    }

    int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Apakah kamu yakin ingin menghapus barang ini?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
    );

    if (konfirmasi == JOptionPane.YES_OPTION) {

        BarangDAO dao = new BarangDAO();

        if (dao.delete(idBarangDipilih)) {

            JOptionPane.showMessageDialog(this,
                    "Barang berhasil dihapus!");

            tampilkanDataBarang();
            kosongkanForm();

        } else {
            JOptionPane.showMessageDialog(this,
                    "Barang gagal dihapus!");
        }
    }

    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnBatalActionPerformed

    private void tblBarangMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblBarangMouseClicked
        int baris = tblBarang.getSelectedRow();

    if (baris == -1) {
        return;
    }

    // Ambil ID barang dari kolom tersembunyi atau data database
    String kode = tblBarang.getValueAt(baris, 1).toString();

    BarangDAO dao = new BarangDAO();
    Barang barang = dao.getByKode(kode);

    if (barang == null) {
        JOptionPane.showMessageDialog(this,
                "Data barang tidak ditemukan!");
        return;
    }

    idBarangDipilih = barang.getIdBarang();

    txtKodeBarang.setText(barang.getKodeBarang());
    txtNamaBarang.setText(barang.getNamaBarang());
    txtStok.setText(String.valueOf(barang.getStok()));
    txtHarga.setText(String.valueOf(barang.getHarga()));

    // Pilih kategori berdasarkan ID kategori
    for (int i = 0; i < cbKategori.getItemCount(); i++) {
        Kategori kategori = cbKategori.getItemAt(i);

        if (kategori.getIdKategori() == barang.getIdKategori()) {
            cbKategori.setSelectedIndex(i);
            break;
        }
    }
    }//GEN-LAST:event_tblBarangMouseClicked

    private void btnDataBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDataBarangActionPerformed
        tampilkanHalaman("DATA_BARANG");
        setMenuAktif(btnDataBarang);
    }//GEN-LAST:event_btnDataBarangActionPerformed

    private void btnKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKategoriActionPerformed
        cardLayout.show(PanelKonten, "KATEGORI");
        setMenuAktif(btnKategori);
        tampilkanDataKategori();
    }//GEN-LAST:event_btnKategoriActionPerformed

    private void cbBarangKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbBarangKeluarActionPerformed
        tampilkanStokKeluar();
    }//GEN-LAST:event_cbBarangKeluarActionPerformed

    private void btnBarangMasukActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBarangMasukActionPerformed
        cardLayout.show(PanelKonten, "BARANG_MASUK");
        setMenuAktif(btnBarangMasuk);
    }//GEN-LAST:event_btnBarangMasukActionPerformed

    private void btnSimpanMActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanMActionPerformed
 
// Ambil barang yang dipilih
Barang barang = (Barang) cbPilihBarang.getSelectedItem();

if (barang == null) {
    JOptionPane.showMessageDialog(this,
            "Pilih barang terlebih dahulu!");
    return;
}

// Validasi jumlah kosong
String jumlahText = txtJmlMasuk.getText().trim();

if (jumlahText.isEmpty()) {
    JOptionPane.showMessageDialog(this,
            "Jumlah barang harus diisi!");
    return;
}

// Validasi tanggal kosong
String tanggalText = txtTglMasuk.getText().trim();

if (tanggalText.isEmpty()) {
    JOptionPane.showMessageDialog(this,
            "Tanggal barang masuk harus diisi!");
    return;
}

try {
    int jumlah = Integer.parseInt(jumlahText);

    if (jumlah <= 0) {
        JOptionPane.showMessageDialog(this,
                "Jumlah harus lebih dari 0!");
        return;
    }

    // Validasi tanggal
    LocalDate tanggal = LocalDate.parse(tanggalText);

    if (tanggal.isAfter(LocalDate.now())) {
        JOptionPane.showMessageDialog(this,
                "Tanggal tidak boleh melebihi hari ini!");
        return;
    }

    // Ambil keterangan
    String keterangan = txtKeteranganM.getText().trim();

    // Buat objek barang masuk
    BarangMasuk barangMasuk = new BarangMasuk();
    barangMasuk.setIdBarang(barang.getIdBarang());
    barangMasuk.setTanggalMasuk(tanggal);
    barangMasuk.setJumlah(jumlah);
    barangMasuk.setKeterangan(keterangan);

    // Simpan ke database
    BarangMasukDAO dao = new BarangMasukDAO();

    if (dao.insert(barangMasuk)) {
        JOptionPane.showMessageDialog(this,
                "Data barang masuk berhasil disimpan!");

        // Kosongkan form
        cbPilihBarang.setSelectedIndex(0);
        txtKodeBarangM.setText("");
        txtStokM.setText("");
        txtJmlMasuk.setText("");
        txtTglMasuk.setText("");
        txtKeteranganM.setText("");

        // Perbarui data
        tampilkanBarangMasuk();
        tampilkanTabelBarangMasuk();
        tampilkanDataBarang();
        tampilkanDaftarBarangKeluar();

    } else {
        JOptionPane.showMessageDialog(this,
                "Data barang masuk gagal disimpan!");
    }

} catch (NumberFormatException e) {
    JOptionPane.showMessageDialog(this,
            "Jumlah harus berupa angka!");

} catch (java.time.format.DateTimeParseException e) {
    JOptionPane.showMessageDialog(this,
            "Format tanggal harus yyyy-MM-dd. Contoh: 2026-12-29");
}

    }//GEN-LAST:event_btnSimpanMActionPerformed

    private void btnBatalMActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalMActionPerformed
        cbPilihBarang.setSelectedIndex(0);
        txtKodeBarangM.setText("");
        txtStokM.setText("");
        txtJmlMasuk.setText("");
        txtTglMasuk.setText("");
        txtKeteranganM.setText("");
    }//GEN-LAST:event_btnBatalMActionPerformed

    private void btnResetMActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetMActionPerformed
        cbPilihBarang.setSelectedIndex(0);
        txtKodeBarangM.setText("");
        txtStokM.setText("");
        txtJmlMasuk.setText("");
        txtTglMasuk.setText("");
        txtKeteranganM.setText("");
    }//GEN-LAST:event_btnResetMActionPerformed

    private void txtCariBarangMasukActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCariBarangMasukActionPerformed
        cariTabelBarangMasuk();
    }//GEN-LAST:event_txtCariBarangMasukActionPerformed

    private void txtTanggalAwalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTanggalAwalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTanggalAwalActionPerformed

    private void txtTanggalAkhirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTanggalAkhirActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTanggalAkhirActionPerformed

    private void btnFilterTanggalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFilterTanggalActionPerformed
        tampilkanHasilFilterTanggal();
    }//GEN-LAST:event_btnFilterTanggalActionPerformed

    private void btnTampilkanSemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTampilkanSemuaActionPerformed
        txtTanggalAwal.setText("");
        txtTanggalAkhir.setText("");
        txtCariBarangMasuk.setText("");

        tampilkanTabelBarangMasuk();
    }//GEN-LAST:event_btnTampilkanSemuaActionPerformed

    private void txtKodeBarangMActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtKodeBarangMActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtKodeBarangMActionPerformed

    private void btnHapusBarangMasukActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusBarangMasukActionPerformed
        int baris = tblBarangMasuk.getSelectedRow();

if (baris == -1) {
    JOptionPane.showMessageDialog(this,
            "Pilih transaksi yang ingin dihapus!");
    return;
}

// Ambil ID transaksi dari kolom tersembunyi
int barisModel = tblBarangMasuk.convertRowIndexToModel(baris);

int idMasuk = Integer.parseInt(
        tblBarangMasuk.getModel()
                .getValueAt(barisModel, 0).toString()
);

// Konfirmasi penghapusan
int konfirmasi = JOptionPane.showConfirmDialog(
        this,
        "Yakin ingin menghapus transaksi ini?\n"
        + "Stok barang juga akan dikurangi.",
        "Konfirmasi Hapus",
        JOptionPane.YES_NO_OPTION
);

if (konfirmasi == JOptionPane.YES_OPTION) {

    BarangMasukDAO dao = new BarangMasukDAO();

    if (dao.delete(idMasuk)) {

        JOptionPane.showMessageDialog(this,
                "Transaksi berhasil dihapus!");

        // Bersihkan pencarian dan filter
        txtCariBarangMasuk.setText("");
        txtTanggalAwal.setText("");
        txtTanggalAkhir.setText("");

        // Perbarui tampilan
        tampilkanTabelBarangMasuk();
        tampilkanDataBarang();
        tampilkanBarangMasuk();
        tampilkanDaftarBarangKeluar();

    } else {
        JOptionPane.showMessageDialog(this,
                "Transaksi gagal dihapus!\n"
                + "Periksa data transaksi dan stok barang.");
    } System.out.println("ID transaksi yang dipilih: " + idMasuk);
}
    }//GEN-LAST:event_btnHapusBarangMasukActionPerformed

    private void btnEditBarangMasukActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditBarangMasukActionPerformed
        if (idMasukDipilih == 0) {
    JOptionPane.showMessageDialog(this,
            "Pilih transaksi yang ingin diedit!");
    return;
}

Barang barang = (Barang) cbPilihBarang.getSelectedItem();

if (barang == null) {
    JOptionPane.showMessageDialog(this,
            "Pilih barang terlebih dahulu!");
    return;
}

String jumlahText = txtJmlMasuk.getText().trim();
String tanggalText = txtTglMasuk.getText().trim();

if (jumlahText.isEmpty() || tanggalText.isEmpty()) {
    JOptionPane.showMessageDialog(this,
            "Jumlah dan tanggal wajib diisi!");
    return;
}

try {
    int jumlah = Integer.parseInt(jumlahText);
    LocalDate tanggal = LocalDate.parse(tanggalText);

    if (jumlah <= 0) {
        JOptionPane.showMessageDialog(this,
                "Jumlah harus lebih dari 0!");
        return;
    }

    if (tanggal.isAfter(LocalDate.now())) {
        JOptionPane.showMessageDialog(this,
                "Tanggal tidak boleh melebihi hari ini!");
        return;
    }

    BarangMasuk barangMasuk = new BarangMasuk();
    barangMasuk.setIdMasuk(idMasukDipilih);
    barangMasuk.setIdBarang(barang.getIdBarang());
    barangMasuk.setJumlah(jumlah);
    barangMasuk.setTanggalMasuk(tanggal);
    barangMasuk.setKeterangan(txtKeteranganM.getText().trim());

    BarangMasukDAO dao = new BarangMasukDAO();

    if (dao.update(barangMasuk)) {

        JOptionPane.showMessageDialog(this,
                "Transaksi berhasil diperbarui!");

        idMasukDipilih = 0;

        cbPilihBarang.setSelectedIndex(0);
        txtKodeBarangM.setText("");
        txtStokM.setText("");
        txtJmlMasuk.setText("");
        txtTglMasuk.setText("");
        txtKeteranganM.setText("");

        txtCariBarangMasuk.setText("");
        txtTanggalAwal.setText("");
        txtTanggalAkhir.setText("");

        tampilkanTabelBarangMasuk();
        tampilkanDataBarang();
        tampilkanBarangMasuk();
        tampilkanDaftarBarangKeluar();

    } else {
        JOptionPane.showMessageDialog(this,
                "Transaksi gagal diperbarui. Periksa stok barang!");
    }

} catch (NumberFormatException e) {
    JOptionPane.showMessageDialog(this,
            "Jumlah harus berupa angka!");

} catch (java.time.format.DateTimeParseException e) {
    JOptionPane.showMessageDialog(this,
            "Format tanggal harus yyyy-MM-dd!");
}
    }//GEN-LAST:event_btnEditBarangMasukActionPerformed

    private void tblBarangMasukMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblBarangMasukMouseClicked
        int baris = tblBarangMasuk.getSelectedRow();

if (baris != -1) {

    int barisModel = tblBarangMasuk.convertRowIndexToModel(baris);

    idMasukDipilih = Integer.parseInt(
            tblBarangMasuk.getModel()
                    .getValueAt(barisModel, 0).toString()
    );

    BarangMasukDAO dao = new BarangMasukDAO();
    BarangMasuk data = dao.getById(idMasukDipilih);

    if (data != null) {

        // Pilih barang sesuai transaksi
        for (int i = 0; i < cbPilihBarang.getItemCount(); i++) {

            Barang pilihan = cbPilihBarang.getItemAt(i);

            if (pilihan.getIdBarang() == data.getIdBarang()) {
                cbPilihBarang.setSelectedIndex(i);

                txtKodeBarangM.setText(pilihan.getKodeBarang());
                txtStokM.setText(String.valueOf(pilihan.getStok()));
                break;
            }
        }

        txtJmlMasuk.setText(String.valueOf(data.getJumlah()));
        txtTglMasuk.setText(data.getTanggalMasuk().toString());
        txtKeteranganM.setText(data.getKeterangan());
    }
}
    }//GEN-LAST:event_tblBarangMasukMouseClicked

    private void btnSimpanBrngKActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanBrngKActionPerformed
int index = cbBarangKeluar.getSelectedIndex();

        if (index <= 0 || daftarBarangKeluar == null || index - 1 >= daftarBarangKeluar.size()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih barang terlebih dahulu!");
            return;
        }

        String jumlahText = txtJmlKeluar.getText().trim();
        String tanggalText = txtTglKeluar.getText().trim();
        String keterangan = txtKeterangan.getText().trim();

        if (jumlahText.isEmpty() || tanggalText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Jumlah keluar dan tanggal wajib diisi!");
            return;
        }

        try {
            int jumlahKeluar = Integer.parseInt(jumlahText);
            if (jumlahKeluar <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Jumlah keluar harus lebih dari 0!");
                return;
            }

            LocalDate tanggalKeluar = LocalDate.parse(tanggalText);
            if (tanggalKeluar.isAfter(LocalDate.now())) {
                JOptionPane.showMessageDialog(this,
                        "Tanggal tidak boleh melebihi hari ini!");
                return;
            }

            Barang barang = daftarBarangKeluar.get(index - 1);
            if (jumlahKeluar > barang.getStok()) {
                JOptionPane.showMessageDialog(this,
                        "Stok tidak mencukupi! Stok tersedia: " + barang.getStok());
                return;
            }

            BarangKeluar bk = new BarangKeluar();
            bk.setIdBarang(barang.getIdBarang());
            bk.setTanggalKeluar(tanggalKeluar);
            bk.setJumlah(jumlahKeluar);
            bk.setKeterangan(keterangan);

            if (barangKeluarDAO.insert(bk)) {
                JOptionPane.showMessageDialog(this,
                        "Data barang keluar berhasil disimpan!");

                kosongkanFormBarangKeluar();
                tampilkanDaftarBarangKeluar();
                tampilkanDataBarang();
                tampilkanBarangMasuk();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Data barang keluar gagal disimpan! Periksa stok dan database.");
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Jumlah keluar harus berupa angka!");
        } catch (java.time.format.DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Format tanggal harus yyyy-MM-dd. Contoh: 2026-12-29");
        }        // TODO add your handling code here:
    }//GEN-LAST:event_btnSimpanBrngKActionPerformed

    private void btnBatalKActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalKActionPerformed
kosongkanFormBarangKeluar();        // TODO add your handling code here:
    }//GEN-LAST:event_btnBatalKActionPerformed

    private void txtCariKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCariKategoriActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCariKategoriActionPerformed

    private void btnSimpanKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanKategoriActionPerformed
        String nama = txtNamaKategori.getText().trim();
        String keterangan = txtKeterangankategori.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nama kategori harus diisi!");
            txtNamaKategori.requestFocus();
            return;
        }

        Kategori kategori = new Kategori();
        kategori.setNamaKategori(nama);
        kategori.setKeterangan(keterangan);

        KategoriDAO dao = new KategoriDAO();

        if (dao.existsNamaKategori(nama, 0)) {
            JOptionPane.showMessageDialog(this,
                    "Nama kategori sudah tersedia!");
            txtNamaKategori.requestFocus();
            return;
        }

        if (dao.insert(kategori)) {
            JOptionPane.showMessageDialog(this,
                    "Kategori berhasil ditambahkan!");

            tampilkanDataKategori();
            tampilkanKategori();
            resetFormKategori();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Kategori gagal ditambahkan!");
        }
    }//GEN-LAST:event_btnSimpanKategoriActionPerformed

    private void tblKategoriMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblKategoriMouseClicked
        int baris = tblKategori.getSelectedRow();

        if (baris != -1) {
            int barisModel = tblKategori.convertRowIndexToModel(baris);

            idKategoriDipilih = Integer.parseInt(
                    tblKategori.getModel()
                            .getValueAt(barisModel, 0).toString()
            );

            txtIDKategori.setText(String.valueOf(idKategoriDipilih));

            txtNamaKategori.setText(
                    tblKategori.getModel()
                            .getValueAt(barisModel, 1).toString()
            );

            Object keterangan = tblKategori.getModel()
                    .getValueAt(barisModel, 2);

            txtKeterangankategori.setText(
                    keterangan == null ? "" : keterangan.toString()
            );
        }
    }//GEN-LAST:event_tblKategoriMouseClicked

    private void btnEditKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditKategoriActionPerformed
        if (idKategoriDipilih == 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih kategori yang ingin diedit!");
            return;
        }

        String nama = txtNamaKategori.getText().trim();
        String keterangan = txtKeterangankategori.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nama kategori harus diisi!");
            txtNamaKategori.requestFocus();
            return;
        }

        Kategori kategori = new Kategori();
        kategori.setIdKategori(idKategoriDipilih);
        kategori.setNamaKategori(nama);
        kategori.setKeterangan(keterangan);

        KategoriDAO dao = new KategoriDAO();

        if (dao.existsNamaKategori(nama, idKategoriDipilih)) {
            JOptionPane.showMessageDialog(this,
                    "Nama kategori sudah digunakan kategori lain!");
            txtNamaKategori.requestFocus();
            return;
        }

        if (dao.update(kategori)) {
            JOptionPane.showMessageDialog(this,
                    "Kategori berhasil diperbarui!");

            tampilkanDataKategori();

            idKategoriDipilih = 0;
            resetFormKategori();

            // Perbarui pilihan kategori di form barang
            tampilkanKategori();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Kategori gagal diperbarui!");
        }
    }//GEN-LAST:event_btnEditKategoriActionPerformed

    private void btnHapusKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusKategoriActionPerformed
        if (idKategoriDipilih == 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih kategori yang ingin dihapus!");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah kamu yakin ingin menghapus kategori ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            KategoriDAO dao = new KategoriDAO();

            if (dao.delete(idKategoriDipilih)) {
                JOptionPane.showMessageDialog(this,
                        "Kategori berhasil dihapus!");

                resetFormKategori();
                tampilkanDataKategori();
                tampilkanKategori();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Kategori gagal dihapus!\n"
                        + "Pastikan kategori tidak sedang digunakan oleh barang.");
            }
        }
    }//GEN-LAST:event_btnHapusKategoriActionPerformed

    private void txtCariKategoriKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCariKategoriKeyReleased
        cariKategori();
    }//GEN-LAST:event_txtCariKategoriKeyReleased

    private void btnBatalKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalKategoriActionPerformed
        resetFormKategori();
        txtCariKategori.setText("");
        tampilkanDataKategori();
    }//GEN-LAST:event_btnBatalKategoriActionPerformed

    /**
     * @param args the command line arguments
     */ 
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
        new DashboardFrame(null).setVisible(true);
});
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel CariKategori;
    private javax.swing.JLabel DaftarKategori;
    private javax.swing.JLabel IDKategori;
    private javax.swing.JLabel JmlMasuk;
    private javax.swing.JLabel JudulKategori;
    private javax.swing.JLabel Keterangan;
    private javax.swing.JLabel Keterangan2;
    private javax.swing.JLabel KeteranganKategori;
    private javax.swing.JLabel KodeBarang;
    private javax.swing.JLabel LabelKategori;
    private javax.swing.JLabel NamaKategori;
    private javax.swing.JPanel PanelKonten;
    private javax.swing.JLabel PilihBarang;
    private javax.swing.JLabel Stok;
    private javax.swing.JLabel Stok1;
    private javax.swing.JLabel Stok2;
    private javax.swing.JLabel TglMasuk;
    private javax.swing.JButton btnBarangKeluar;
    private javax.swing.JButton btnBarangMasuk;
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnBatalK;
    private javax.swing.JButton btnBatalKategori;
    private javax.swing.JButton btnBatalM;
    private javax.swing.JButton btnDataBarang;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnEditBarangMasuk;
    private javax.swing.JButton btnEditKategori;
    private javax.swing.JButton btnFilterTanggal;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnHapusBarangMasuk;
    private javax.swing.JButton btnHapusKategori;
    private javax.swing.JButton btnKategori;
    private javax.swing.JButton btnLaporan;
    private javax.swing.JButton btnResetM;
    private javax.swing.JButton btnRiwayat;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnSimpanBrngK;
    private javax.swing.JButton btnSimpanKategori;
    private javax.swing.JButton btnSimpanM;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnTampilkanSemua;
    private javax.swing.JComboBox<String> cbBarangKeluar;
    private javax.swing.JComboBox<Kategori> cbKategori;
    private javax.swing.JComboBox<Barang> cbPilihBarang;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JTable jTable1;
    private javax.swing.JPanel panelBarangKeluar;
    private javax.swing.JPanel panelBarangMasuk;
    private javax.swing.JPanel panelDataBarang;
    private javax.swing.JPanel panelKategori;
    private javax.swing.JTable tblBarang;
    private javax.swing.JTable tblBarangMasuk;
    private javax.swing.JTable tblKategori;
    private javax.swing.JTextField txtCariBarangMasuk;
    private javax.swing.JTextField txtCariKategori;
    private javax.swing.JTextField txtHarga;
    private javax.swing.JTextField txtIDKategori;
    private javax.swing.JTextField txtJmlKeluar;
    private javax.swing.JTextField txtJmlMasuk;
    private javax.swing.JTextField txtKeterangan;
    private javax.swing.JTextField txtKeteranganM;
    private javax.swing.JTextField txtKeterangankategori;
    private javax.swing.JTextField txtKodeBarang;
    private javax.swing.JTextField txtKodeBarangM;
    private javax.swing.JTextField txtNamaBarang;
    private javax.swing.JTextField txtNamaKategori;
    private javax.swing.JTextField txtStok;
    private javax.swing.JTextField txtStokM;
    private javax.swing.JTextField txtStokTersedia;
    private javax.swing.JTextField txtTanggalAkhir;
    private javax.swing.JTextField txtTanggalAwal;
    private javax.swing.JTextField txtTglKeluar;
    private javax.swing.JTextField txtTglMasuk;
    // End of variables declaration//GEN-END:variables
}
