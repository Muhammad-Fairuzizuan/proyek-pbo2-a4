package com.kelompoka4.pbo2.service;

import com.kelompoka4.pbo2.dao.MenuDao;
import com.kelompoka4.pbo2.dao.PesananDao;
import com.kelompoka4.pbo2.model.DetailPesanan;
import com.kelompoka4.pbo2.model.Menu;
import com.kelompoka4.pbo2.model.Pesanan;
import com.kelompoka4.pbo2.model.StatusPesanan;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PesananService {

    private final PesananDao pesananDao;
    private final MenuDao menuDao;

    public PesananService(PesananDao pesananDao, MenuDao menuDao) {
        this.pesananDao = pesananDao;
        this.menuDao = menuDao;
    }

    public List<Pesanan> ambilSemua() {
        return pesananDao.cariSemua();
    }

    public Optional<Pesanan> cariById(int idPesanan) {
        return pesananDao.cariBerdasarkanId(idPesanan);
    }

    public Pesanan buatPesanan(Pesanan pesanan) {
        if (pesanan == null) {
            throw new IllegalArgumentException("Data pesanan tidak valid");
        }
        List<DetailPesanan> daftarDetail = pesanan.getDaftarDetail();
        if (daftarDetail == null || daftarDetail.isEmpty()) {
            throw new IllegalArgumentException("Keranjang pesanan tidak boleh kosong");
        }

        Map<Integer, Integer> jumlahPerMenu = new LinkedHashMap<>();
        Map<Integer, Menu> menuTercari = new HashMap<>();

        for (DetailPesanan detail : daftarDetail) {
            if (detail == null || detail.getMenu() == null) {
                throw new IllegalArgumentException("Detail pesanan tidak valid");
            }
            if (detail.getJumlah() <= 0) {
                throw new IllegalArgumentException("Jumlah item harus lebih dari 0");
            }

            int idMenu = detail.getMenu().getIdMenu();
            Menu menuDb = menuDao.cariBerdasarkanId(idMenu)
                    .orElseThrow(() -> new IllegalArgumentException("Menu tidak ditemukan"));

            if (!menuDb.isAktif()) {
                throw new IllegalArgumentException("Menu tidak aktif: " + menuDb.getNamaMenu());
            }

            int totalDiminta = jumlahPerMenu.getOrDefault(idMenu, 0) + detail.getJumlah();
            if (totalDiminta > menuDb.getStok()) {
                throw new IllegalArgumentException("Stok menu tidak mencukupi: " + menuDb.getNamaMenu());
            }

            jumlahPerMenu.put(idMenu, totalDiminta);
            menuTercari.put(idMenu, menuDb);
        }

        for (DetailPesanan detail : daftarDetail) {
            Menu menuDb = menuTercari.get(detail.getMenu().getIdMenu());
            detail.setHargaSatuan(menuDb.getHarga());
        }

        pesanan.hitungTotal();
        if (pesanan.getStatus() == null) {
            pesanan.setStatus(StatusPesanan.DISIMPAN);
        }

        for (Map.Entry<Integer, Integer> entry : jumlahPerMenu.entrySet()) {
            Menu menuDb = menuTercari.get(entry.getKey());
            menuDb.setStok(menuDb.getStok() - entry.getValue());
            menuDao.ubah(menuDb);
        }

        return pesananDao.simpan(pesanan);
    }

    public boolean perbaruiPesanan(Pesanan pesanan) {
        if (pesanan == null || pesanan.getIdPesanan() <= 0) {
            throw new IllegalArgumentException("ID pesanan tidak valid");
        }
        return pesananDao.ubah(pesanan);
    }

    public boolean hapusPesanan(int idPesanan) {
        return pesananDao.hapus(idPesanan);
    }
}
