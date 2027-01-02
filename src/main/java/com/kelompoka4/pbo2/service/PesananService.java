package com.kelompoka4.pbo2.service;

import com.kelompoka4.pbo2.dao.MenuDao;
import com.kelompoka4.pbo2.dao.PesananDao;
import com.kelompoka4.pbo2.model.DetailPesanan;
import com.kelompoka4.pbo2.model.Menu;
import com.kelompoka4.pbo2.model.Pesanan;
import com.kelompoka4.pbo2.model.StatusPesanan;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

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

        Map<Integer, Integer> totalDimintaPerMenu = new LinkedHashMap<>();

        // 2. Validasi tiap item detail (termasuk akumulasi jika menu yang sama muncul lebih dari sekali)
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

            int totalDiminta = totalDimintaPerMenu.getOrDefault(menu.getIdMenu(), 0) + detail.getJumlah();
            if (menu.getStok() < totalDiminta) {
                throw new IllegalArgumentException(
                        "Stok menu '" + menu.getNamaMenu() + "' tidak mencukupi. Sisa stok: " + menu.getStok()
                );
            }
            totalDimintaPerMenu.put(menu.getIdMenu(), totalDiminta);

            // 3. Salin harga & hitung subtotal
            detail.setMenu(menu);
            detail.setHargaSatuan(menu.getHarga());
            detail.hitungSubtotal();
        }

        // 4. Hitung total & lengkapi header pesanan
        pesanan.hitungTotal();
        if (pesanan.getTanggal() == null) {
            pesanan.setTanggal(LocalDateTime.now());
        }
        if (pesanan.getStatus() == null) {
            pesanan.setStatus(StatusPesanan.DISIMPAN);
        }

        // 5. Simpan header, detail, dan kurangi stok secara atomik di PesananDao
        return pesananDao.simpan(pesanan);
    }
}
