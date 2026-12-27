/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kelompoka4.pbo2.controller;

import com.kelompoka4.pbo2.dao.DataAksesException;
import com.kelompoka4.pbo2.dao.MenuDao;
import com.kelompoka4.pbo2.dao.PembayaranDao;
import com.kelompoka4.pbo2.dao.PesananDao;
import com.kelompoka4.pbo2.dao.jdbc.MenuDaoJdbc;
import com.kelompoka4.pbo2.dao.jdbc.PembayaranDaoJdbc;
import com.kelompoka4.pbo2.dao.jdbc.PesananDaoJdbc;
import com.kelompoka4.pbo2.model.DetailPesanan;
import com.kelompoka4.pbo2.model.Menu;
import com.kelompoka4.pbo2.model.MetodePembayaran;
import com.kelompoka4.pbo2.model.Pembayaran;
import com.kelompoka4.pbo2.model.Pengguna;
import com.kelompoka4.pbo2.model.Pesanan;
import com.kelompoka4.pbo2.model.StatusPesanan;
import com.kelompoka4.pbo2.service.PembayaranService;
import com.kelompoka4.pbo2.service.PesananService;
import com.kelompoka4.pbo2.view.PembayaranDialog;
import com.kelompoka4.pbo2.view.TransaksiPanel;
import java.awt.Frame;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 *
 * @author Akmall
 */
public class TransaksiController {

    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    private final TransaksiPanel view;
    private final MenuDao menuDao;
    private final PesananService pesananService;
    private final PembayaranService pembayaranService;
    private final List<DetailPesanan> keranjang = new ArrayList<>();
    private final List<Menu> semuaMenuAktif = new ArrayList<>();

    public TransaksiController(TransaksiPanel view) {
        this(view, new MenuDaoJdbc(), new PesananDaoJdbc(), new PembayaranDaoJdbc());
    }

    public TransaksiController(
            TransaksiPanel view,
            MenuDao menuDao,
            PesananDao pesananDao,
            PembayaranDao pembayaranDao) {
        this(
                view,
                menuDao,
                new PesananService(pesananDao, menuDao),
                new PembayaranService(pembayaranDao, pesananDao)
        );
    }

    public TransaksiController(
            TransaksiPanel view,
            MenuDao menuDao,
            PesananService pesananService,
            PembayaranService pembayaranService) {
        this.view = view;
        this.menuDao = menuDao;
        this.pesananService = pesananService;
        this.pembayaranService = pembayaranService;
        initListeners();
        muatDaftarMenu();
        view.tampilkanKeranjang(null);
    }

    private void initListeners() {
        view.getBtnTambahItem().addActionListener(e -> jalankan(this::tambahItem));
        view.getBtnHapusItem().addActionListener(e -> jalankan(this::hapusItem));
        view.getBtnKosongkan().addActionListener(e -> jalankan(this::kosongkanKeranjang));
        view.getBtnSimpanPesanan().addActionListener(e -> jalankan(this::simpanPesanan));
        view.getBtnBayar().addActionListener(e -> jalankan(this::bukaDialogPembayaran));
        view.getBtnResetCariMenu().addActionListener(e -> {
            view.getTxtCariMenu().setText("");
            saringDaftarMenu();
        });
        view.getTxtCariMenu().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                saringDaftarMenu();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                saringDaftarMenu();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                saringDaftarMenu();
            }
        });
        view.getTblMenu().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                if (evt.getClickCount() == 2 && view.getSelectedMenuId() > 0) {
                    jalankan(TransaksiController.this::tambahItem);
                }
            }
        });
    }

    private void jalankan(Runnable aksi) {
        jalankan(aksi, null);
    }

    private void jalankan(Runnable aksi, PembayaranDialog dialog) {
        try {
            aksi.run();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            tampilkanError(ex.getMessage(), dialog);
        } catch (DataAksesException ex) {
            tampilkanError(formatPesanError(ex), dialog);
        }
    }

    private void tampilkanError(String pesan, PembayaranDialog dialog) {
        if (dialog != null) {
            dialog.tampilkanError(pesan);
        } else {
            view.tampilkanError(pesan);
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

    public void muatDaftarMenu() {
        jalankan(() -> {
            semuaMenuAktif.clear();
            for (Menu m : menuDao.cariSemua()) {
                if (m != null && m.isAktif()) {
                    semuaMenuAktif.add(m);
                }
            }
            saringDaftarMenu();
        });
    }

    private void saringDaftarMenu() {
        String kataKunci = view.getTxtCariMenu().getText().trim().toLowerCase(LOCALE_ID);
        if (kataKunci.isEmpty()) {
            view.tampilkanMenu(semuaMenuAktif);
            return;
        }
        List<Menu> terfilter = new ArrayList<>();
        for (Menu m : semuaMenuAktif) {
            String nama = m.getNamaMenu() != null ? m.getNamaMenu().toLowerCase(LOCALE_ID) : "";
            String kategori = (m.getKategori() != null && m.getKategori().getNamaKategori() != null)
                    ? m.getKategori().getNamaKategori().toLowerCase(LOCALE_ID)
                    : "";
            if (nama.contains(kataKunci) || kategori.contains(kataKunci)) {
                terfilter.add(m);
            }
        }
        view.tampilkanMenu(terfilter);
    }

    private void tambahItem() {
        int idMenu = view.getSelectedMenuId();
        if (idMenu <= 0) {
            throw new IllegalArgumentException("Pilih menu pada daftar menu terlebih dahulu.");
        }

        Object nilaiSpinner = view.getSpnJumlah().getValue();
        int jumlah = (nilaiSpinner instanceof Number n) ? n.intValue() : 0;
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah item harus lebih dari 0.");
        }

        Menu menu = menuDao.cariBerdasarkanId(idMenu)
                .orElseThrow(() -> new IllegalArgumentException("Menu tidak ditemukan di database."));

        if (!menu.isAktif()) {
            throw new IllegalArgumentException("Menu '" + menu.getNamaMenu() + "' sedang tidak aktif.");
        }

        for (DetailPesanan d : keranjang) {
            if (d.getMenu() != null && d.getMenu().getIdMenu() == menu.getIdMenu()) {
                int totalQty = d.getJumlah() + jumlah;
                if (totalQty > menu.getStok()) {
                    throw new IllegalArgumentException(
                            "Stok menu '" + menu.getNamaMenu()
                            + "' tidak mencukupi. Sisa stok: " + menu.getStok());
                }
                d.setMenu(menu);
                d.setJumlah(totalQty);
                d.setHargaSatuan(menu.getHarga());
                d.hitungSubtotal();
                view.tampilkanKeranjang(buatDraftPesanan(null));
                view.getSpnJumlah().setValue(1);
                return;
            }
        }

        if (jumlah > menu.getStok()) {
            throw new IllegalArgumentException(
                    "Stok menu '" + menu.getNamaMenu()
                    + "' tidak mencukupi. Sisa stok: " + menu.getStok());
        }

        DetailPesanan detailBaru = new DetailPesanan(menu, jumlah);
        detailBaru.setHargaSatuan(menu.getHarga());
        detailBaru.hitungSubtotal();
        keranjang.add(detailBaru);

        view.tampilkanKeranjang(buatDraftPesanan(null));
        view.getSpnJumlah().setValue(1);
    }

    private void hapusItem() {
        int baris = view.getSelectedKeranjangRow();
        if (baris < 0 || baris >= keranjang.size()) {
            throw new IllegalArgumentException("Pilih item pada keranjang yang ingin dihapus.");
        }
        keranjang.remove(baris);
        view.tampilkanKeranjang(keranjang.isEmpty() ? null : buatDraftPesanan(null));
    }

    private void kosongkanKeranjang() {
        if (keranjang.isEmpty()) {
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
                view,
                "Kosongkan seluruh item di keranjang pesanan?",
                "Konfirmasi Kosongkan Keranjang",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi == JOptionPane.YES_OPTION) {
            resetKeranjang();
        }
    }

    private void simpanPesanan() {
        if (keranjang.isEmpty()) {
            throw new IllegalArgumentException("Keranjang pesanan masih kosong.");
        }
        Pengguna kasir = ambilPenggunaAktifValid();
        sinkronkanKeranjangDenganDb();

        Pesanan tersimpan = pesananService.buatPesanan(buatDraftPesanan(kasir));
        resetKeranjang();
        muatDaftarMenu();

        view.tampilkanPesan(
                "Pesanan #" + tersimpan.getIdPesanan()
                + " berhasil disimpan dengan status " + tersimpan.getStatus() + ".\n"
                + "Total Bayar: " + formatRupiah(tersimpan.getTotalBayar())
        );
    }

    private void bukaDialogPembayaran() {
        if (keranjang.isEmpty()) {
            throw new IllegalArgumentException("Keranjang pesanan masih kosong.");
        }
        Pengguna kasir = ambilPenggunaAktifValid();
        sinkronkanKeranjangDenganDb();

        double totalBayar = hitungTotal();
        Window ancestor = SwingUtilities.getWindowAncestor(view);
        Frame parent = (ancestor instanceof Frame f) ? f : null;

        PembayaranDialog dialog = new PembayaranDialog(parent, true);
        dialog.tampilkanTotal(totalBayar);
        dialog.getTxtNominalDiterima().setText("");

        final Pesanan[] pesananMenunggu = {null};
        final boolean[] lunas = {false};

        dialog.getBtnKonfirmasi().addActionListener(e -> jalankan(() -> {
            Object selectedMetode = dialog.getCmbMetode().getSelectedItem();
            MetodePembayaran metode;
            try {
                metode = MetodePembayaran.valueOf(
                        String.valueOf(selectedMetode).trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Metode pembayaran tidak valid.");
            }
            if (metode != MetodePembayaran.TUNAI) {
                throw new IllegalArgumentException("Metode pembayaran yang didukung saat ini hanya TUNAI.");
            }

            String teksNominal = dialog.getTxtNominalDiterima().getText().trim();
            if (teksNominal.isEmpty()) {
                throw new IllegalArgumentException("Nominal diterima wajib diisi.");
            }
            double nominalDiterima;
            try {
                nominalDiterima = PembayaranDialog.parseNominal(teksNominal);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Nominal diterima harus berupa angka (contoh: 50000 atau 50.000).");
            }
            if (!Double.isFinite(nominalDiterima) || nominalDiterima <= 0) {
                throw new IllegalArgumentException("Nominal diterima harus lebih dari 0.");
            }

            double targetTotal = (pesananMenunggu[0] != null)
                    ? pesananMenunggu[0].getTotalBayar()
                    : totalBayar;
            if (nominalDiterima < targetTotal) {
                throw new IllegalArgumentException(
                        "Nominal diterima (" + formatRupiah(nominalDiterima)
                        + ") kurang dari total bayar (" + formatRupiah(targetTotal) + ").");
            }

            if (pesananMenunggu[0] == null) {
                pesananMenunggu[0] = pesananService.buatPesanan(buatDraftPesanan(kasir));
            }

            if (nominalDiterima < pesananMenunggu[0].getTotalBayar()) {
                dialog.tampilkanTotal(pesananMenunggu[0].getTotalBayar());
                throw new IllegalArgumentException(
                        "Total bayar berubah menjadi " + formatRupiah(pesananMenunggu[0].getTotalBayar())
                        + ". Nominal diterima belum mencukupi.");
            }

            Pembayaran pembayaran = pembayaranService.prosesPembayaran(
                    pesananMenunggu[0].getIdPesanan(),
                    metode,
                    nominalDiterima
            );
            lunas[0] = true;

            dialog.tampilkanKembalian(pembayaran.getKembalian());
            dialog.tampilkanPesan(
                    "Pembayaran berhasil!\n"
                    + "ID Pesanan: #" + pesananMenunggu[0].getIdPesanan() + "\n"
                    + "Metode: " + pembayaran.getMetode() + "\n"
                    + "Total Bayar: " + formatRupiah(pesananMenunggu[0].getTotalBayar()) + "\n"
                    + "Nominal Diterima: " + formatRupiah(pembayaran.getNominalDiterima()) + "\n"
                    + "Kembalian: " + formatRupiah(pembayaran.getKembalian())
            );
            dialog.dispose();
        }, dialog));

        dialog.getTxtNominalDiterima().addActionListener(e -> {
            if (dialog.getBtnKonfirmasi().isEnabled()) {
                dialog.getBtnKonfirmasi().doClick();
            }
        });
        dialog.setLocationRelativeTo(parent);
        SwingUtilities.invokeLater(dialog.getTxtNominalDiterima()::requestFocusInWindow);
        dialog.setVisible(true);

        if (lunas[0]) {
            resetKeranjang();
            muatDaftarMenu();
        } else if (pesananMenunggu[0] != null) {
            int idTersimpan = pesananMenunggu[0].getIdPesanan();
            resetKeranjang();
            muatDaftarMenu();
            view.tampilkanPesan(
                    "Pembayaran belum selesai. Pesanan #" + idTersimpan
                    + " tetap tersimpan dengan status DISIMPAN.");
        }
    }

    private void sinkronkanKeranjangDenganDb() {
        try {
            for (DetailPesanan d : keranjang) {
                if (d == null || d.getMenu() == null || d.getMenu().getIdMenu() <= 0) {
                    throw new IllegalArgumentException("Data menu pada keranjang tidak valid.");
                }
                if (d.getJumlah() <= 0) {
                    throw new IllegalArgumentException("Jumlah item harus lebih dari 0.");
                }
                Menu menuDb = menuDao.cariBerdasarkanId(d.getMenu().getIdMenu())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Menu '" + d.getMenu().getNamaMenu() + "' tidak ditemukan di database."));
                if (!menuDb.isAktif()) {
                    throw new IllegalArgumentException(
                            "Menu '" + menuDb.getNamaMenu() + "' sedang tidak aktif.");
                }
                if (menuDb.getStok() < d.getJumlah()) {
                    throw new IllegalArgumentException(
                            "Stok menu '" + menuDb.getNamaMenu()
                            + "' tidak mencukupi. Sisa stok: " + menuDb.getStok());
                }
                d.setMenu(menuDb);
                d.setHargaSatuan(menuDb.getHarga());
                d.hitungSubtotal();
            }
        } finally {
            view.tampilkanKeranjang(keranjang.isEmpty() ? null : buatDraftPesanan(null));
        }
    }

    private Pengguna ambilPenggunaAktifValid() {
        Pengguna kasir = LoginController.getPenggunaAktif();
        if (kasir == null || kasir.getIdPengguna() <= 0) {
            throw new IllegalArgumentException(
                    "Pengguna kasir aktif tidak valid (id_pengguna harus lebih dari 0). "
                    + "Pastikan LoginController sudah mengambil akun asli dari tabel pengguna.");
        }
        return kasir;
    }

    private Pesanan buatDraftPesanan(Pengguna kasir) {
        Pesanan draft = new Pesanan();
        if (kasir != null) {
            draft.setPengguna(kasir);
        }
        draft.setTanggal(LocalDateTime.now());
        draft.setStatus(StatusPesanan.DISIMPAN);
        draft.setDaftarDetail(new ArrayList<>(keranjang));
        draft.hitungTotal();
        return draft;
    }

    public void resetKeranjang() {
        keranjang.clear();
        view.tampilkanKeranjang(null);
        view.getSpnJumlah().setValue(1);
    }

    public double hitungTotal() {
        double total = 0.0;
        for (DetailPesanan d : keranjang) {
            total += d.hitungSubtotal();
        }
        return total;
    }

    private String formatRupiah(double nilai) {
        return String.format(LOCALE_ID, "Rp %,.0f", nilai);
    }
}