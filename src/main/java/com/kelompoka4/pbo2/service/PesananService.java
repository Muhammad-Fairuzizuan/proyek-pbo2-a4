package com.kelompoka4.pbo2.service;

import com.kelompoka4.pbo2.dao.MenuDao;
import com.kelompoka4.pbo2.dao.PesananDao;
import com.kelompoka4.pbo2.model.DetailPesanan;
import com.kelompoka4.pbo2.model.Menu;
import com.kelompoka4.pbo2.model.Pesanan;
import com.kelompoka4.pbo2.model.StatusPesanan;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PesananService {

    private final PesananDao pesananDao;
    private final MenuDao menuDao;

    public PesananService(PesananDao pesananDao, MenuDao menuDao) {
        this.pesananDao = pesananDao;
        this.menuDao = menuDao;
    }

    public Pesanan buatPesanan(Pesanan pesanan) {
        // 1. Validasi pesanan & detail tidak kosong
        if (pesanan == null || pesanan.getDaftarDetail() == null || pesanan.getDaftarDetail().isEmpty()) {
            throw new IllegalArgumentException("Pesanan dan daftar detail tidak boleh kosong.");
        }
        if (pesanan.getPengguna() == null) {
            throw new IllegalArgumentException("Data kasir/pengguna pada pesanan wajib diisi.");
        }

        List<Menu> daftarMenuUpdate = new ArrayList<>();
        List<Integer> daftarQtyKurang = new ArrayList<>();

        // 2. Validasi tiap item detail
        for (DetailPesanan detail : pesanan.getDaftarDetail()) {
            if (detail == null || detail.getMenu() == null) {
                throw new IllegalArgumentException("Detail pesanan atau menu tidak valid.");
            }
            if (detail.getJumlah() <= 0) {
                throw new IllegalArgumentException("Jumlah pesanan harus lebih dari 0.");
            }

            Menu menu = menuDao.cariBerdasarkanId(detail.getMenu().getIdMenu())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Menu dengan ID " + detail.getMenu().getIdMenu() + " tidak ditemukan."
                    ));

            if (!menu.isAktif()) {
                throw new IllegalArgumentException("Menu '" + menu.getNamaMenu() + "' sedang tidak aktif.");
            }
            if (menu.getStok() < detail.getJumlah()) {
                throw new IllegalArgumentException(
                        "Stok menu '" + menu.getNamaMenu() + "' tidak mencukupi. Sisa stok: " + menu.getStok()
                );
            }

            // 3. Salin harga & hitung subtotal
            detail.setMenu(menu);
            detail.setHargaSatuan(menu.getHarga());
            detail.hitungSubtotal();

            daftarMenuUpdate.add(menu);
            daftarQtyKurang.add(detail.getJumlah());
        }

        // 4. Hitung total & lengkapi header pesanan
        pesanan.hitungTotal();
        if (pesanan.getTanggal() == null) {
            pesanan.setTanggal(LocalDateTime.now());
        }
        if (pesanan.getStatus() == null) {
            pesanan.setStatus(StatusPesanan.DISIMPAN);
        }

        // 5. Simpan pesanan (header + detail dalam transaksi JDBC)
        Pesanan tersimpan = pesananDao.simpan(pesanan);

        // 6. Kurangi stok menu melalui menuDao.ubah(...)
        for (int i = 0; i < daftarMenuUpdate.size(); i++) {
            Menu menu = daftarMenuUpdate.get(i);
            menu.setStok(menu.getStok() - daftarQtyKurang.get(i));
            menuDao.ubah(menu);
        }

        return tersimpan;
    }
}
