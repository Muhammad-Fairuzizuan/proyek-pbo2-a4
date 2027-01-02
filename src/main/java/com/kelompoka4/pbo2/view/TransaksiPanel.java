package com.kelompoka4.pbo2.view;

import com.kelompoka4.pbo2.model.DetailPesanan;
import com.kelompoka4.pbo2.model.Menu;
import com.kelompoka4.pbo2.model.Pesanan;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.Locale;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Panel transaksi kasir untuk mencatat pesanan dan memproses pembayaran.
 */
public class TransaksiPanel extends javax.swing.JPanel {

    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    public TransaksiPanel() {
        initComponents();
        tblMenu.setRowHeight(26);
        tblMenu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKeranjang.setRowHeight(26);
        tblKeranjang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        btnBayar.setBackground(new Color(93, 64, 55));
        btnBayar.setForeground(Color.WHITE);
        txtCariMenu.setToolTipText("Cari nama atau kategori menu (Pintasan: F2)");
        btnBayar.setToolTipText("Proses pembayaran pesanan (Pintasan: F9)");
        aturStatusTombolKeranjang(false);
        pasangPintasanKeyboard();
    }

    private void pasangPintasanKeyboard() {
        daftarkanPintasan("F2", () -> {
            txtCariMenu.requestFocusInWindow();
            txtCariMenu.selectAll();
        });
        daftarkanPintasan("F9", () -> {
            if (btnBayar.isEnabled()) {
                btnBayar.doClick();
            }
        });
    }

    private void daftarkanPintasan(String tombol, Runnable aksi) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(tombol), tombol);
        getActionMap().put(tombol, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aksi.run();
            }
        });
    }

    private static String formatRupiah(double nilai) {
        return String.format(LOCALE_ID, "Rp %,.0f", nilai);
    }

    private void aturStatusTombolKeranjang(boolean adaItem) {
        btnHapusItem.setEnabled(adaItem);
        btnKosongkan.setEnabled(adaItem);
        btnSimpanPesanan.setEnabled(adaItem);
        btnBayar.setEnabled(adaItem);
    }

    public void tampilkanMenu(List<Menu> menuList) {
        DefaultTableModel model = getMenuTableModel();
        model.setRowCount(0);
        if (menuList == null) {
            return;
        }
        for (Menu m : menuList) {
            if (m.isAktif()) {
                model.addRow(new Object[]{
                    m.getIdMenu(),
                    m.getNamaMenu(),
                    formatRupiah(m.getHarga()),
                    m.getStok()
                });
            }
        }
    }

    public void tampilkanKeranjang(Pesanan p) {
        DefaultTableModel model = getKeranjangTableModel();
        model.setRowCount(0);
        if (p == null || p.getDaftarDetail() == null || p.getDaftarDetail().isEmpty()) {
            lblTotal.setText("Total Pembayaran");
            tampilkanTotal(0);
            aturStatusTombolKeranjang(false);
            return;
        }
        int totalItem = 0;
        for (DetailPesanan d : p.getDaftarDetail()) {
            String namaMenu = d.getMenu() != null ? d.getMenu().getNamaMenu() : "-";
            totalItem += d.getJumlah();
            model.addRow(new Object[]{
                namaMenu,
                formatRupiah(d.getHargaSatuan()),
                d.getJumlah(),
                formatRupiah(d.getSubtotal())
            });
        }
        lblTotal.setText("Total Pembayaran (" + totalItem + " item)");
        tampilkanTotal(p.hitungTotal());
        aturStatusTombolKeranjang(true);
    }

    public void tampilkanTotal(double total) {
        lblNilaiTotal.setText(formatRupiah(total));
    }

    public void tampilkanPesan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Transaksi Kasir", JOptionPane.INFORMATION_MESSAGE);
    }

    public void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi Transaksi", JOptionPane.ERROR_MESSAGE);
    }

    public int getSelectedMenuId() {
        int baris = tblMenu.getSelectedRow();
        if (baris < 0) {
            return -1;
        }
        Object nilai = tblMenu.getValueAt(baris, 0);
        if (nilai instanceof Number) {
            return ((Number) nilai).intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(nilai));
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    public int getSelectedKeranjangRow() {
        return tblKeranjang.getSelectedRow();
    }

    public DefaultTableModel getMenuTableModel() {
        return (DefaultTableModel) tblMenu.getModel();
    }

    public DefaultTableModel getKeranjangTableModel() {
        return (DefaultTableModel) tblKeranjang.getModel();
    }

    public JTable getTblMenu() {
        return tblMenu;
    }

    public JTable getTblKeranjang() {
        return tblKeranjang;
    }

    public JTextField getTxtCariMenu() {
        return txtCariMenu;
    }

    public JButton getBtnResetCariMenu() {
        return btnResetCariMenu;
    }

    public JSpinner getSpnJumlah() {
        return spnJumlah;
    }

    public JButton getBtnTambahItem() {
        return btnTambahItem;
    }

    public JButton getBtnHapusItem() {
        return btnHapusItem;
    }

    public JButton getBtnKosongkan() {
        return btnKosongkan;
    }

    public JButton getBtnSimpanPesanan() {
        return btnSimpanPesanan;
    }

    public JButton getBtnBayar() {
        return btnBayar;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblJudul = new javax.swing.JLabel();
        splitPane = new javax.swing.JSplitPane();
        menuPanel = new javax.swing.JPanel();
        searchMenuPanel = new javax.swing.JPanel();
        lblCariMenu = new javax.swing.JLabel();
        txtCariMenu = new javax.swing.JTextField();
        btnResetCariMenu = new javax.swing.JButton();
        scrollMenu = new javax.swing.JScrollPane();
        tblMenu = new javax.swing.JTable();
        actionMenuPanel = new javax.swing.JPanel();
        lblJumlah = new javax.swing.JLabel();
        spnJumlah = new javax.swing.JSpinner();
        btnTambahItem = new javax.swing.JButton();
        keranjangPanel = new javax.swing.JPanel();
        scrollKeranjang = new javax.swing.JScrollPane();
        tblKeranjang = new javax.swing.JTable();
        footerPanel = new javax.swing.JPanel();
        totalBarPanel = new javax.swing.JPanel();
        lblTotal = new javax.swing.JLabel();
        lblNilaiTotal = new javax.swing.JLabel();
        footerButtonsPanel = new javax.swing.JPanel();
        btnHapusItem = new javax.swing.JButton();
        btnKosongkan = new javax.swing.JButton();
        btnSimpanPesanan = new javax.swing.JButton();
        btnBayar = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout(0, 10));

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblJudul.setText("Transaksi Pesanan Kasir");
        add(lblJudul, java.awt.BorderLayout.NORTH);

        splitPane.setDividerLocation(360);
        splitPane.setResizeWeight(0.45);

        menuPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Daftar Menu (klik ganda untuk tambah cepat)"));
        menuPanel.setMinimumSize(new java.awt.Dimension(240, 200));
        menuPanel.setLayout(new java.awt.BorderLayout(0, 8));

        searchMenuPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 4, 0, 4));
        searchMenuPanel.setLayout(new java.awt.BorderLayout(6, 0));

        lblCariMenu.setText("Cari (F2):");
        searchMenuPanel.add(lblCariMenu, java.awt.BorderLayout.WEST);

        txtCariMenu.setPreferredSize(new java.awt.Dimension(120, 30));
        searchMenuPanel.add(txtCariMenu, java.awt.BorderLayout.CENTER);

        btnResetCariMenu.setText("Reset");
        btnResetCariMenu.setPreferredSize(new java.awt.Dimension(68, 30));
        searchMenuPanel.add(btnResetCariMenu, java.awt.BorderLayout.EAST);

        menuPanel.add(searchMenuPanel, java.awt.BorderLayout.NORTH);

        tblMenu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nama Menu", "Harga", "Stok"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollMenu.setViewportView(tblMenu);

        menuPanel.add(scrollMenu, java.awt.BorderLayout.CENTER);

        actionMenuPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 4));

        lblJumlah.setText("Jumlah:");
        actionMenuPanel.add(lblJumlah);

        spnJumlah.setModel(new javax.swing.SpinnerNumberModel(1, 1, 999, 1));
        actionMenuPanel.add(spnJumlah);

        btnTambahItem.setText("Tambah Item");
        actionMenuPanel.add(btnTambahItem);

        menuPanel.add(actionMenuPanel, java.awt.BorderLayout.SOUTH);

        splitPane.setLeftComponent(menuPanel);

        keranjangPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Keranjang Pesanan"));
        keranjangPanel.setMinimumSize(new java.awt.Dimension(280, 200));
        keranjangPanel.setLayout(new java.awt.BorderLayout(0, 8));

        tblKeranjang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Menu", "Harga", "Jumlah", "Subtotal"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollKeranjang.setViewportView(tblKeranjang);

        keranjangPanel.add(scrollKeranjang, java.awt.BorderLayout.CENTER);

        footerPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 4, 4, 4));
        footerPanel.setLayout(new java.awt.BorderLayout(0, 8));

        totalBarPanel.setLayout(new java.awt.BorderLayout());

        lblTotal.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTotal.setText("Total Pembayaran");
        totalBarPanel.add(lblTotal, java.awt.BorderLayout.WEST);

        lblNilaiTotal.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblNilaiTotal.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblNilaiTotal.setText("Rp 0");
        totalBarPanel.add(lblNilaiTotal, java.awt.BorderLayout.EAST);

        footerPanel.add(totalBarPanel, java.awt.BorderLayout.NORTH);

        footerButtonsPanel.setLayout(new java.awt.GridLayout(1, 4, 8, 0));

        btnHapusItem.setText("Hapus Item");
        btnHapusItem.setPreferredSize(new java.awt.Dimension(90, 32));
        footerButtonsPanel.add(btnHapusItem);

        btnKosongkan.setText("Kosongkan");
        btnKosongkan.setPreferredSize(new java.awt.Dimension(90, 32));
        footerButtonsPanel.add(btnKosongkan);

        btnSimpanPesanan.setText("Simpan");
        btnSimpanPesanan.setPreferredSize(new java.awt.Dimension(90, 32));
        footerButtonsPanel.add(btnSimpanPesanan);

        btnBayar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnBayar.setText("Bayar (F9)");
        btnBayar.setPreferredSize(new java.awt.Dimension(90, 32));
        footerButtonsPanel.add(btnBayar);

        footerPanel.add(footerButtonsPanel, java.awt.BorderLayout.SOUTH);

        keranjangPanel.add(footerPanel, java.awt.BorderLayout.SOUTH);

        splitPane.setRightComponent(keranjangPanel);

        add(splitPane, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel actionMenuPanel;
    private javax.swing.JButton btnBayar;
    private javax.swing.JButton btnHapusItem;
    private javax.swing.JButton btnKosongkan;
    private javax.swing.JButton btnResetCariMenu;
    private javax.swing.JButton btnSimpanPesanan;
    private javax.swing.JButton btnTambahItem;
    private javax.swing.JPanel footerButtonsPanel;
    private javax.swing.JPanel footerPanel;
    private javax.swing.JPanel keranjangPanel;
    private javax.swing.JLabel lblCariMenu;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblJumlah;
    private javax.swing.JLabel lblNilaiTotal;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel menuPanel;
    private javax.swing.JScrollPane scrollKeranjang;
    private javax.swing.JScrollPane scrollMenu;
    private javax.swing.JPanel searchMenuPanel;
    private javax.swing.JSplitPane splitPane;
    private javax.swing.JSpinner spnJumlah;
    private javax.swing.JTable tblKeranjang;
    private javax.swing.JTable tblMenu;
    private javax.swing.JPanel totalBarPanel;
    private javax.swing.JTextField txtCariMenu;
    // End of variables declaration//GEN-END:variables
}
