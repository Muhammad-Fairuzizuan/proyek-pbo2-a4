package com.kelompoka4.pbo2.controller;

import com.kelompoka4.pbo2.dao.DataAksesException;
import com.kelompoka4.pbo2.dao.KategoriDao;
import com.kelompoka4.pbo2.dao.jdbc.KategoriDaoJdbc;
import com.kelompoka4.pbo2.model.Kategori;
import com.kelompoka4.pbo2.view.KategoriPanel;
import java.util.List;
import java.util.Optional;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class KategoriController {

    private static final int MAX_NAMA_KATEGORI = 50;

    private final KategoriDao kategoriDao;
    private final KategoriPanel view;

    public KategoriController(KategoriDao kategoriDao) {
        this.kategoriDao = kategoriDao;
        this.view = null;
    }

    public KategoriController(KategoriPanel view) {
        this(view, new KategoriDaoJdbc());
    }

    public KategoriController(KategoriPanel view, KategoriDao kategoriDao) {
        this.view = view;
        this.kategoriDao = kategoriDao;
        if (this.view != null) {
            initListeners();
            muatData();
        }
    }

    private void initListeners() {
        view.getBtnTambah().addActionListener(e -> tambahKategori());
        view.getBtnUbah().addActionListener(e -> ubahKategori());
        view.getBtnHapus().addActionListener(e -> hapusKategori());
        view.getBtnReset().addActionListener(e -> view.resetForm());
        view.getBtnCari().addActionListener(e -> cariKategori());
        view.getTxtCari().addActionListener(e -> cariKategori());
    }

    private void jalankan(Runnable aksi) {
        try {
            aksi.run();
        } catch (IllegalArgumentException ex) {
            if (view != null) {
                view.tampilkanError(ex.getMessage());
            }
        } catch (DataAksesException ex) {
            if (view != null) {
                view.tampilkanError(formatPesanError(ex));
            }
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

    public void cariKategori() {
        if (view == null) {
            return;
        }
        jalankan(() -> {
            String keyword = view.getTxtCari().getText().trim();
            tampilkanKeTabel(cariKategori(keyword));
        });
    }

    public void muatData() {
        if (view == null) {
            return;
        }
        jalankan(() -> tampilkanKeTabel(kategoriDao.cariSemua()));
    }

    private void tampilkanKeTabel(List<Kategori> daftar) {
        DefaultTableModel model = view.getTableModel();
        model.setRowCount(0);
        for (Kategori item : daftar) {
            model.addRow(new Object[]{
                item.getIdKategori(),
                item.getNamaKategori()
            });
        }
    }

    public List<Kategori> ambilSemuaKategori() {
        return kategoriDao.cariSemua();
    }

    public Optional<Kategori> cariKategori(int idKategori) {
        return kategoriDao.cariBerdasarkanId(idKategori);
    }

    public List<Kategori> cariKategori(String kataKunci) {
        return (kataKunci == null || kataKunci.trim().isEmpty())
                ? kategoriDao.cariSemua()
                : kategoriDao.cari(kataKunci);
    }

    private boolean isDuplikatNama(String namaKategori, Integer excludeId) {
        Optional<Kategori> existing = kategoriDao.cariBerdasarkanNama(namaKategori);
        if (existing.isEmpty()) {
            return false;
        }
        return excludeId == null || existing.get().getIdKategori() != excludeId;
    }

    public Kategori tambahKategori(String namaKategori) {
        if (namaKategori == null || namaKategori.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kategori tidak boleh kosong!");
        }
        String bersih = namaKategori.trim();
        if (bersih.length() > MAX_NAMA_KATEGORI) {
            throw new IllegalArgumentException("Nama kategori maksimal " + MAX_NAMA_KATEGORI + " karakter.");
        }
        if (isDuplikatNama(bersih, null)) {
            throw new IllegalArgumentException("Nama kategori sudah terdaftar.");
        }
        return kategoriDao.simpan(new Kategori(0, bersih));
    }

    public void tambahKategori() {
        if (view == null) {
            return;
        }
        jalankan(() -> {
            tambahKategori(view.getTxtNamaKategori().getText().trim());
            view.tampilkanPesan("Kategori berhasil ditambahkan.");
            view.resetForm();
            muatData();
        });
    }

    public boolean ubahKategori(int idKategori, String namaKategori) {
        if (idKategori <= 0) {
            throw new IllegalArgumentException("ID kategori tidak valid.");
        }
        if (namaKategori == null || namaKategori.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kategori tidak boleh kosong!");
        }
        String bersih = namaKategori.trim();
        if (bersih.length() > MAX_NAMA_KATEGORI) {
            throw new IllegalArgumentException("Nama kategori maksimal " + MAX_NAMA_KATEGORI + " karakter.");
        }
        if (isDuplikatNama(bersih, idKategori)) {
            throw new IllegalArgumentException("Nama kategori sudah digunakan oleh data lain.");
        }
        return kategoriDao.ubah(new Kategori(idKategori, bersih));
    }

    public void ubahKategori() {
        if (view == null) {
            return;
        }
        jalankan(() -> {
            int id = view.getSelectedKategoriId();
            if (id <= 0) {
                view.tampilkanError("Pilih baris kategori yang ingin diubah.");
                return;
            }
            if (ubahKategori(id, view.getTxtNamaKategori().getText().trim())) {
                view.tampilkanPesan("Kategori berhasil diubah.");
                view.resetForm();
                muatData();
            } else {
                view.tampilkanError("Data kategori tidak ditemukan.");
            }
        });
    }

    public boolean hapusKategori(int idKategori) {
        return kategoriDao.hapus(idKategori);
    }

    public void hapusKategori() {
        if (view == null) {
            return;
        }
        jalankan(() -> {
            int id = view.getSelectedKategoriId();
            if (id <= 0) {
                view.tampilkanError("Pilih baris kategori yang ingin dihapus.");
                return;
            }
            int konfirmasi = JOptionPane.showConfirmDialog(
                    view,
                    "Yakin ingin menghapus kategori ini secara permanen?",
                    "Konfirmasi Hapus",
                    JOptionPane.YES_NO_OPTION
            );
            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }
            if (hapusKategori(id)) {
                view.tampilkanPesan("Kategori berhasil dihapus.");
                view.resetForm();
                muatData();
            } else {
                view.tampilkanError("Kategori gagal dihapus.");
            }
        });
    }
}