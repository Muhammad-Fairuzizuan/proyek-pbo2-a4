/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kelompoka4.pbo2.controller;

import com.kelompoka4.pbo2.dao.DataAksesException;
import com.kelompoka4.pbo2.dao.KategoriDao;
import com.kelompoka4.pbo2.dao.MenuDao;
import com.kelompoka4.pbo2.dao.jdbc.KategoriDaoJdbc;
import com.kelompoka4.pbo2.dao.jdbc.MenuDaoJdbc;
import com.kelompoka4.pbo2.model.Menu;
import com.kelompoka4.pbo2.model.Kategori;
import com.kelompoka4.pbo2.view.MenuPanel;
import java.util.List;
import java.util.Optional;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Akmall
 */
public class MenuController {
    private final MenuDao menuDao;
    private final KategoriDao kategoriDao;
    private final MenuPanel view;

    public MenuController(MenuPanel view) {
        this(view, new MenuDaoJdbc(), new KategoriDaoJdbc());
    }

    public MenuController(MenuPanel view, MenuDao menuDao, KategoriDao kategoriDao) {
        this.view = view;
        this.menuDao = menuDao;
        this.kategoriDao = kategoriDao;
        initListeners();
        muatKategoriCombo();
        muatData();
    }

    private void initListeners() {
        view.getBtnTambah().addActionListener(e -> tambahMenu());
        view.getBtnUbah().addActionListener(e -> ubahMenu());
        view.getBtnHapus().addActionListener(e -> hapusMenu());
        view.getBtnReset().addActionListener(e -> view.resetForm());
        view.getBtnCari().addActionListener(e -> cariMenu());
        view.getTxtCari().addActionListener(e -> cariMenu());
    }

    private void jalankan(Runnable aksi) {
        try {
            aksi.run();
        } catch (IllegalArgumentException ex) {
            view.tampilkanError(ex.getMessage());
        } catch (DataAksesException ex) {
            String detail = ex.getCause() == null ? "" : "\n\nDetail: " + ex.getCause().getMessage();
            view.tampilkanError(ex.getMessage() + detail);
        }
    }

    public void muatKategoriCombo() {
        jalankan(() -> {
            Object pilihanSebelumnya = view.getCmbKategori().getSelectedItem();
            DefaultComboBoxModel<Object> comboModel =
                    (DefaultComboBoxModel<Object>) view.getCmbKategori().getModel();
            comboModel.removeAllElements();
            for (Kategori kat : kategoriDao.cariSemua()) {
                comboModel.addElement(kat);
            }
            if (pilihanSebelumnya != null) {
                for (int i = 0; i < comboModel.getSize(); i++) {
                    Object item = comboModel.getElementAt(i);
                    if (pilihanSebelumnya instanceof Kategori prev && item instanceof Kategori curr) {
                        if (prev.getIdKategori() == curr.getIdKategori()) {
                            comboModel.setSelectedItem(item);
                            break;
                        }
                    } else if (item != null && item.toString().equalsIgnoreCase(pilihanSebelumnya.toString())) {
                        comboModel.setSelectedItem(item);
                        break;
                    }
                }
            }
        });
    }

    public void muatData() {
        jalankan(() -> tampilkanKeTabel(menuDao.cariSemua()));
    }

    public void cariMenu() {
        jalankan(() -> {
            String keyword = view.getTxtCari().getText().trim();
            List<Menu> hasil = keyword.isEmpty()
                    ? menuDao.cariSemua()
                    : menuDao.cari(keyword);
            tampilkanKeTabel(hasil);
        });
    }

    private void tampilkanKeTabel(List<Menu> daftar) {
        DefaultTableModel model = view.getTableModel();
        model.setRowCount(0);
        for (Menu m : daftar) {
            String namaKat = (m.getKategori() != null && m.getKategori().getNamaKategori() != null)
                    ? m.getKategori().getNamaKategori()
                    : "-";
            String statusText = m.isAktif() ? "Aktif" : "Nonaktif";
            model.addRow(new Object[]{
                m.getIdMenu(),
                m.getNamaMenu(),
                namaKat,
                String.format("Rp %,.0f", m.getHarga()),
                m.getStok(),
                statusText
            });
        }
    }

    private Kategori ambilKategoriTerpilih() {
        Object selected = view.getCmbKategori().getSelectedItem();
        if (selected instanceof Kategori kat) {
            return kat;
        }
        if (selected != null) {
            return kategoriDao.cariBerdasarkanNama(selected.toString()).orElse(null);
        }
        return null;
    }

    private boolean isDuplikatNamaMenu(String namaMenu, Integer excludeId) {
        Optional<Menu> existing = menuDao.cariBerdasarkanNama(namaMenu);
        if (existing.isEmpty()) {
            return false;
        }
        return excludeId == null || existing.get().getIdMenu() != excludeId;
    }

    public void tambahMenu() {
        jalankan(() -> {
            String nama = view.getTxtNamaMenu().getText().trim();
            Kategori kat = ambilKategoriTerpilih();
            if (nama.isEmpty() || kat == null) {
                throw new IllegalArgumentException("Nama menu dan kategori wajib diisi.");
            }
            if (isDuplikatNamaMenu(nama, null)) {
                throw new IllegalArgumentException("Nama menu sudah terdaftar.");
            }
            double harga;
            int stok;
            try {
                harga = Double.parseDouble(view.getTxtHarga().getText().trim());
                stok = Integer.parseInt(view.getTxtStok().getText().trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Format harga atau stok harus berupa angka.");
            }
            if (harga < 0 || stok < 0) {
                throw new IllegalArgumentException("Harga dan stok tidak boleh negatif.");
            }

            Menu baru = new Menu();
            baru.setNamaMenu(nama);
            baru.setKategori(kat);
            baru.setHarga(harga);
            baru.setStok(stok);
            baru.setAktif(view.getChkAktif().isSelected());

            menuDao.simpan(baru);
            view.tampilkanPesan("Menu berhasil ditambahkan.");
            view.resetForm();
            muatData();
        });
    }

    public void ubahMenu() {
        jalankan(() -> {
            int id = view.getSelectedMenuId();
            if (id <= 0) {
                throw new IllegalArgumentException("Pilih baris menu yang ingin diubah.");
            }
            String nama = view.getTxtNamaMenu().getText().trim();
            Kategori kat = ambilKategoriTerpilih();
            if (nama.isEmpty() || kat == null) {
                throw new IllegalArgumentException("Nama menu dan kategori wajib diisi.");
            }
            if (isDuplikatNamaMenu(nama, id)) {
                throw new IllegalArgumentException("Nama menu sudah digunakan oleh menu lain.");
            }
            double harga;
            int stok;
            try {
                harga = Double.parseDouble(view.getTxtHarga().getText().trim());
                stok = Integer.parseInt(view.getTxtStok().getText().trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Format harga atau stok harus berupa angka.");
            }
            if (harga < 0 || stok < 0) {
                throw new IllegalArgumentException("Harga dan stok tidak boleh negatif.");
            }

            Menu diubah = new Menu(id, kat, nama, harga, stok, view.getChkAktif().isSelected());
            if (menuDao.ubah(diubah)) {
                view.tampilkanPesan("Menu berhasil diubah.");
                view.resetForm();
                muatData();
            } else {
                view.tampilkanError("Menu tidak ditemukan.");
            }
        });
    }

    public void hapusMenu() {
        jalankan(() -> {
            int id = view.getSelectedMenuId();
            if (id <= 0) {
                throw new IllegalArgumentException("Pilih baris menu yang ingin dihapus.");
            }
            int konfirmasi = JOptionPane.showConfirmDialog(
                    view,
                    "Yakin ingin menghapus menu ini?",
                    "Konfirmasi Hapus",
                    JOptionPane.YES_NO_OPTION
            );
            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }
            if (menuDao.hapus(id)) {
                view.tampilkanPesan("Menu berhasil dihapus.");
                view.resetForm();
                muatData();
            } else {
                view.tampilkanError("Menu gagal dihapus.");
            }
        });
    }
}