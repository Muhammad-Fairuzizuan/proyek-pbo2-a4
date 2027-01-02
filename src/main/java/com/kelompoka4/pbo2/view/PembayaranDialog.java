package com.kelompoka4.pbo2.view;

import java.awt.Color;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Dialog proses pembayaran transaksi pesanan.
 */
public class PembayaranDialog extends javax.swing.JDialog {

    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");
    private static final Color COLOR_SUCCESS = new Color(46, 125, 50);
    private static final Color COLOR_ERROR = new Color(198, 40, 40);
    private static final Color COLOR_MUTED = new Color(117, 117, 117);
    private static final Color COLOR_NEUTRAL = new Color(33, 33, 33);

    private double totalBayar = 0;

    public PembayaranDialog(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        btnKonfirmasi.setBackground(new Color(93, 64, 55));
        btnKonfirmasi.setForeground(Color.WHITE);
        btnUangPas.addActionListener(e -> isiUangPas());
        pasangListenerKembalian();
        hitungKembalianOtomatis();
    }

    /**
     * Mengurai input nominal tunai termasuk format dengan pemisah ribuan titik/koma
     * (contoh: "100000", "100.000", "Rp 100.000").
     */
    public static double parseNominal(String teks) {
        if (teks == null) {
            throw new NumberFormatException("Nominal kosong");
        }
        String bersih = teks.trim()
                .replace("Rp", "")
                .replace("rp", "")
                .replace(" ", "");
        if (bersih.isEmpty()) {
            throw new NumberFormatException("Nominal kosong");
        }
        if (bersih.matches("^\\d{1,3}(\\.\\d{3})+$")) {
            bersih = bersih.replace(".", "");
        } else if (bersih.matches("^\\d{1,3}(,\\d{3})+$")) {
            bersih = bersih.replace(",", "");
        }
        return Double.parseDouble(bersih);
    }

    private static String formatRupiah(double nilai) {
        return String.format(LOCALE_ID, "Rp %,.0f", nilai);
    }

    private void isiUangPas() {
        txtNominalDiterima.setText(String.format(LOCALE_ID, "%,.0f", totalBayar));
        txtNominalDiterima.requestFocusInWindow();
    }

    private void pasangListenerKembalian() {
        txtNominalDiterima.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                hitungKembalianOtomatis();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                hitungKembalianOtomatis();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                hitungKembalianOtomatis();
            }
        });
    }

    private void hitungKembalianOtomatis() {
        String teks = txtNominalDiterima.getText().trim();
        if (teks.isEmpty()) {
            lblNilaiKembalian.setText("Rp 0");
            lblNilaiKembalian.setForeground(COLOR_NEUTRAL);
            lblStatusBayar.setText("Masukkan nominal tunai atau klik Uang Pas.");
            lblStatusBayar.setForeground(COLOR_MUTED);
            btnKonfirmasi.setEnabled(false);
            return;
        }
        try {
            double nominal = parseNominal(teks);
            if (!Double.isFinite(nominal) || nominal <= 0) {
                lblNilaiKembalian.setText("Rp 0");
                lblNilaiKembalian.setForeground(COLOR_ERROR);
                lblStatusBayar.setText("Nominal diterima harus lebih dari 0.");
                lblStatusBayar.setForeground(COLOR_ERROR);
                btnKonfirmasi.setEnabled(false);
                return;
            }
            if (nominal < totalBayar) {
                double kurang = totalBayar - nominal;
                lblNilaiKembalian.setText("Rp 0");
                lblNilaiKembalian.setForeground(COLOR_ERROR);
                lblStatusBayar.setText("Nominal kurang " + formatRupiah(kurang) + ".");
                lblStatusBayar.setForeground(COLOR_ERROR);
                btnKonfirmasi.setEnabled(false);
                return;
            }
            double kembalian = nominal - totalBayar;
            lblNilaiKembalian.setText(formatRupiah(kembalian));
            lblNilaiKembalian.setForeground(COLOR_SUCCESS);
            lblStatusBayar.setText(kembalian == 0
                    ? "Uang pas. Siap dikonfirmasi."
                    : "Nominal cukup. Siap dikonfirmasi.");
            lblStatusBayar.setForeground(COLOR_SUCCESS);
            btnKonfirmasi.setEnabled(true);
        } catch (NumberFormatException ex) {
            lblNilaiKembalian.setText("Rp 0");
            lblNilaiKembalian.setForeground(COLOR_ERROR);
            lblStatusBayar.setText("Format nominal tidak valid (contoh: 50000 atau 50.000).");
            lblStatusBayar.setForeground(COLOR_ERROR);
            btnKonfirmasi.setEnabled(false);
        }
    }

    public void tampilkanTotal(double total) {
        this.totalBayar = total;
        lblNilaiTotal.setText(formatRupiah(total));
        hitungKembalianOtomatis();
    }

    public void tampilkanKembalian(double nilai) {
        lblNilaiKembalian.setText(formatRupiah(nilai));
    }

    public void tampilkanPesan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Pembayaran", JOptionPane.INFORMATION_MESSAGE);
    }

    public void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi Pembayaran", JOptionPane.ERROR_MESSAGE);
    }

    public double getTotalBayar() {
        return totalBayar;
    }

    public JComboBox<String> getCmbMetode() {
        return cmbMetode;
    }

    public JTextField getTxtNominalDiterima() {
        return txtNominalDiterima;
    }

    public JButton getBtnUangPas() {
        return btnUangPas;
    }

    public JButton getBtnKonfirmasi() {
        return btnKonfirmasi;
    }

    public JButton getBtnBatal() {
        return btnBatal;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        lblNilaiTotal = new javax.swing.JLabel();
        lblMetode = new javax.swing.JLabel();
        cmbMetode = new javax.swing.JComboBox<>();
        lblNominal = new javax.swing.JLabel();
        nominalInputPanel = new javax.swing.JPanel();
        txtNominalDiterima = new javax.swing.JTextField();
        btnUangPas = new javax.swing.JButton();
        lblKembalian = new javax.swing.JLabel();
        lblNilaiKembalian = new javax.swing.JLabel();
        lblStatusBayar = new javax.swing.JLabel();
        btnKonfirmasi = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Pembayaran Transaksi");
        setMinimumSize(new java.awt.Dimension(390, 415));
        setPreferredSize(new java.awt.Dimension(420, 430));

        mainPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblJudul.setText("Proses Pembayaran");

        lblTotal.setText("Total Bayar");

        lblNilaiTotal.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblNilaiTotal.setText("Rp 0");

        lblMetode.setText("Metode Pembayaran");

        cmbMetode.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TUNAI" }));

        lblNominal.setText("Nominal Diterima (contoh: 50000 atau 50.000)");

        nominalInputPanel.setLayout(new java.awt.BorderLayout(8, 0));

        txtNominalDiterima.setPreferredSize(new java.awt.Dimension(160, 32));
        nominalInputPanel.add(txtNominalDiterima, java.awt.BorderLayout.CENTER);

        btnUangPas.setText("Uang Pas");
        btnUangPas.setPreferredSize(new java.awt.Dimension(96, 32));
        nominalInputPanel.add(btnUangPas, java.awt.BorderLayout.EAST);

        lblKembalian.setText("Kembalian");

        lblNilaiKembalian.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblNilaiKembalian.setText("Rp 0");

        lblStatusBayar.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblStatusBayar.setForeground(new java.awt.Color(117, 117, 117));
        lblStatusBayar.setText("Masukkan nominal tunai atau klik Uang Pas.");

        btnKonfirmasi.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnKonfirmasi.setText("Konfirmasi Bayar");

        btnBatal.setText("Batal");
        btnBatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatalActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout mainPanelLayout = new javax.swing.GroupLayout(mainPanel);
        mainPanel.setLayout(mainPanelLayout);
        mainPanelLayout.setHorizontalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblJudul, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(cmbMetode, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(nominalInputPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 362, Short.MAX_VALUE)
            .addComponent(lblStatusBayar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTotal)
                    .addComponent(lblNilaiTotal)
                    .addComponent(lblMetode)
                    .addComponent(lblNominal)
                    .addComponent(lblKembalian)
                    .addComponent(lblNilaiKembalian))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, mainPanelLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnKonfirmasi, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        mainPanelLayout.setVerticalGroup(
            mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainPanelLayout.createSequentialGroup()
                .addComponent(lblJudul)
                .addGap(14, 14, 14)
                .addComponent(lblTotal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNilaiTotal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblMetode)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbMetode, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblNominal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(nominalInputPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblKembalian)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNilaiKembalian)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblStatusBayar)
                .addGap(18, 18, 18)
                .addGroup(mainPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnKonfirmasi, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        getContentPane().add(mainPanel, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        dispose();
    }//GEN-LAST:event_btnBatalActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnKonfirmasi;
    private javax.swing.JButton btnUangPas;
    private javax.swing.JComboBox<String> cmbMetode;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKembalian;
    private javax.swing.JLabel lblMetode;
    private javax.swing.JLabel lblNilaiKembalian;
    private javax.swing.JLabel lblNilaiTotal;
    private javax.swing.JLabel lblNominal;
    private javax.swing.JLabel lblStatusBayar;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel nominalInputPanel;
    private javax.swing.JTextField txtNominalDiterima;
    // End of variables declaration//GEN-END:variables
}
