/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kelompoka4.pbo2.controller;

import com.kelompoka4.pbo2.dao.DataAksesException;
import com.kelompoka4.pbo2.dao.LaporanDao;
import com.kelompoka4.pbo2.dao.jdbc.LaporanDaoJdbc;
import com.kelompoka4.pbo2.model.ItemLaporanTransaksi;
import com.kelompoka4.pbo2.model.RingkasanPenjualanMenu;
import com.kelompoka4.pbo2.view.LaporanPanel;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Akmall
 */
public class LaporanController {

    private static final String[] KOLOM_TRANSAKSI = {
        "ID", "Tanggal", "Kasir", "Status", "Metode", "Total Bayar", "Diterima", "Kembalian"
    };
    private static final String[] KOLOM_RINGKASAN_MENU = {
        "Nama Menu", "Kategori", "Total Terjual", "Total Omzet"
    };
    private static final LocalDate TANGGAL_MIN = LocalDate.of(2000, 1, 1);
    private static final LocalDate TANGGAL_MAX = LocalDate.of(2099, 12, 31);
    private static final List<DateTimeFormatter> FORMATTERS = List.of(
        DateTimeFormatter.ISO_LOCAL_DATE,
        DateTimeFormatter.ofPattern("dd-MM-yyyy"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy")
    );
    private static final DateTimeFormatter FORMAT_TANGGAL_WAKTU =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    private final LaporanPanel view;
    private final LaporanDao laporanDao;
    private boolean sedangReset = false;

    public LaporanController(LaporanPanel view) {
        this(view, new LaporanDaoJdbc());
    }

    public LaporanController(LaporanPanel view, LaporanDao laporanDao) {
        this.view = view;
        this.laporanDao = laporanDao;
        setTanggalDefault();
        initListeners();
        view.setRingkasan(0, 0);
    }

    private void setTanggalDefault() {
        LocalDate hariIni = LocalDate.now();
        LocalDate awalBulan = hariIni.withDayOfMonth(1);
        view.getTxtTanggalMulai().setText(awalBulan.format(DateTimeFormatter.ISO_LOCAL_DATE));
        view.getTxtTanggalAkhir().setText(hariIni.format(DateTimeFormatter.ISO_LOCAL_DATE));
    }

    private void initListeners() {
        view.getBtnTampilkan().addActionListener(e -> tampilkanLaporan());
        view.getBtnResetFilter().addActionListener(e -> resetFilter());
        view.getCmbJenisLaporan().addActionListener(e -> {
            if (!sedangReset) {
                tampilkanLaporan();
            }
        });
        view.getCmbStatus().addActionListener(e -> {
            if (!sedangReset && view.getCmbJenisLaporan().getSelectedIndex() == 0) {
                tampilkanLaporan();
            }
        });
        view.getBtnEksporCsv().addActionListener(e -> eksporCsv());
    }

    public void resetFilter() {
        sedangReset = true;
        try {
            setTanggalDefault();
            view.getCmbStatus().setSelectedIndex(0);
        } finally {
            sedangReset = false;
        }
        tampilkanLaporan();
    }

    private LocalDate parseTanggalOpsional(String teks, String labelKolom) {
        if (teks == null || teks.isBlank()) {
            return null;
        }
        String bersih = teks.trim();
        for (DateTimeFormatter fmt : FORMATTERS) {
            try {
                return LocalDate.parse(bersih, fmt);
            } catch (DateTimeParseException ignored) {
            }
        }
        view.tampilkanError(labelKolom + " harus berformat YYYY-MM-DD (atau DD-MM-YYYY).");
        return null;
    }

    public String getFilterStatus() {
        Object selected = view.getCmbStatus().getSelectedItem();
        String status = selected == null ? "" : selected.toString().trim();
        if (status.isEmpty() || "SEMUA".equalsIgnoreCase(status)) {
            return null;
        }
        return status;
    }

    public void tampilkanLaporan() {
        String teksMulai = view.getTxtTanggalMulai().getText();
        LocalDate mulai = parseTanggalOpsional(teksMulai, "Tanggal mulai");
        if (mulai == null && teksMulai != null && !teksMulai.isBlank()) {
            return;
        }

        String teksAkhir = view.getTxtTanggalAkhir().getText();
        LocalDate akhir = parseTanggalOpsional(teksAkhir, "Tanggal akhir");
        if (akhir == null && teksAkhir != null && !teksAkhir.isBlank()) {
            return;
        }

        // LaporanDaoJdbc memakai Date.valueOf(...), jadi pastikan selalu non-null
        LocalDate mulaiQuery = (mulai != null) ? mulai : TANGGAL_MIN;
        LocalDate akhirQuery = (akhir != null) ? akhir : TANGGAL_MAX;

        if (mulaiQuery.isAfter(akhirQuery)) {
            view.tampilkanError("Tanggal mulai tidak boleh melebihi tanggal akhir.");
            return;
        }

        boolean modeRingkasan = (view.getCmbJenisLaporan().getSelectedIndex() == 1);
        view.getCmbStatus().setEnabled(!modeRingkasan);

        try {
            double totalPemasukan;
            double totalPengeluaran = 0.0;

            if (modeRingkasan) {
                List<RingkasanPenjualanMenu> dataRingkasan = (laporanDao != null)
                        ? laporanDao.cariRingkasanPerMenu(mulaiQuery, akhirQuery)
                        : Collections.emptyList();
                tampilkanRingkasanMenu(dataRingkasan);
                // Samakan angka kartu Pemasukan ke transaksi LUNAS agar konsisten dengan mode Daftar Transaksi
                totalPemasukan = hitungTotalPemasukanLunas(mulaiQuery, akhirQuery);
                view.setInfoStatus("Menampilkan " + dataRingkasan.size()
                        + " menu terjual (khusus transaksi LUNAS; filter status dinonaktifkan).");
            } else {
                String statusFilter = getFilterStatus();
                List<ItemLaporanTransaksi> dataTransaksi = (laporanDao != null)
                        ? laporanDao.cariDaftarTransaksi(mulaiQuery, akhirQuery, statusFilter)
                        : Collections.emptyList();
                totalPemasukan = tampilkanDaftarTransaksi(dataTransaksi);
                String labelStatus = (statusFilter == null) ? "SEMUA" : statusFilter;
                view.setInfoStatus("Menampilkan " + dataTransaksi.size()
                        + " transaksi | Status: " + labelStatus + ".");
            }

            if (laporanDao != null) {
                totalPengeluaran = laporanDao.hitungTotalPengeluaran(mulaiQuery, akhirQuery);
            }

            view.setRingkasan(totalPemasukan, totalPengeluaran);
        } catch (DataAksesException ex) {
            view.tampilkanError(formatPesanError(ex));
        }
    }

    private double hitungTotalPemasukanLunas(LocalDate mulaiQuery, LocalDate akhirQuery) {
        if (laporanDao == null) {
            return 0.0;
        }
        List<ItemLaporanTransaksi> daftarLunas =
                laporanDao.cariDaftarTransaksi(mulaiQuery, akhirQuery, "LUNAS");
        if (daftarLunas == null) {
            return 0.0;
        }
        double total = 0.0;
        for (ItemLaporanTransaksi item : daftarLunas) {
            if (item != null) {
                total += item.getTotalBayar();
            }
        }
        return total;
    }

    public double tampilkanDaftarTransaksi(List<ItemLaporanTransaksi> daftar) {
        DefaultTableModel model = view.getTableModel();
        model.setColumnIdentifiers(KOLOM_TRANSAKSI);
        model.setRowCount(0);

        double totalPemasukan = 0.0;
        if (daftar == null) {
            return totalPemasukan;
        }

        for (ItemLaporanTransaksi item : daftar) {
            if (item == null) {
                continue;
            }
            String tanggal = item.getTanggal() != null
                    ? item.getTanggal().format(FORMAT_TANGGAL_WAKTU) : "-";
            String kasir = item.getNamaKasir() != null ? item.getNamaKasir() : "-";
            String status = item.getStatus() != null ? item.getStatus() : "-";
            String metode = item.getMetode() != null ? item.getMetode() : "-";

            model.addRow(new Object[]{
                item.getIdPesanan(),
                tanggal,
                kasir,
                status,
                metode,
                formatRupiah(item.getTotalBayar()),
                formatRupiah(item.getNominalDiterima()),
                formatRupiah(item.getKembalian())
            });

            if ("LUNAS".equalsIgnoreCase(status)) {
                totalPemasukan += item.getTotalBayar();
            }
        }
        return totalPemasukan;
    }

    public double tampilkanRingkasanMenu(List<RingkasanPenjualanMenu> daftar) {
        DefaultTableModel model = view.getTableModel();
        model.setColumnIdentifiers(KOLOM_RINGKASAN_MENU);
        model.setRowCount(0);

        double totalOmzet = 0.0;
        if (daftar == null) {
            return totalOmzet;
        }

        for (RingkasanPenjualanMenu item : daftar) {
            if (item == null) {
                continue;
            }
            model.addRow(new Object[]{
                item.getNamaMenu() != null ? item.getNamaMenu() : "-",
                item.getNamaKategori() != null ? item.getNamaKategori() : "-",
                item.getTotalQty(),
                formatRupiah(item.getTotalOmzet())
            });
            totalOmzet += item.getTotalOmzet();
        }
        return totalOmzet;
    }

    private void eksporCsv() {
        DefaultTableModel model = view.getTableModel();
        if (model.getRowCount() == 0) {
            view.tampilkanError("Tidak ada data laporan untuk diekspor.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("File CSV (*.csv)", "csv"));
        String namaDefault = view.getCmbJenisLaporan().getSelectedIndex() == 1
                ? "laporan-ringkasan-menu.csv" : "laporan-transaksi.csv";
        chooser.setSelectedFile(new File(namaDefault));

        if (chooser.showSaveDialog(view) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            file = new File(file.getPath() + ".csv");
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            // Sisipkan UTF-8 BOM agar Excel langsung mengenali encoding karakter UTF-8
            writer.write('\uFEFF');

            int colCount = model.getColumnCount();
            for (int c = 0; c < colCount; c++) {
                if (c > 0) {
                    writer.write(',');
                }
                writer.write(escapeCsv(model.getColumnName(c)));
            }
            writer.newLine();

            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < colCount; c++) {
                    if (c > 0) {
                        writer.write(',');
                    }
                    Object val = model.getValueAt(r, c);
                    writer.write(escapeCsv(val != null ? val.toString() : ""));
                }
                writer.newLine();
            }
            view.tampilkanPesan("Laporan berhasil diekspor ke:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            view.tampilkanError("Gagal mengekspor CSV: " + ex.getMessage());
        }
    }

    private String formatPesanError(DataAksesException ex) {
        String pesan = ex.getMessage();
        if (ex.getCause() != null
                && ex.getCause().getMessage() != null
                && (pesan == null || !pesan.contains(ex.getCause().getMessage()))) {
            return (pesan == null ? "" : pesan) + "\n\nDetail: " + ex.getCause().getMessage();
        }
        return pesan;
    }

    private String formatRupiah(double nilai) {
        return String.format(LOCALE_ID, "Rp %,.0f", nilai);
    }

    private String escapeCsv(String nilai) {
        if (nilai.contains(",") || nilai.contains("\"")
                || nilai.contains("\n") || nilai.contains("\r")) {
            return "\"" + nilai.replace("\"", "\"\"") + "\"";
        }
        return nilai;
    }
}