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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 *
 * @author Akmall
 */
public class TransaksiController {

    private final MenuDao menuDao;
    private final PesananDao pesananDao;
    private final PembayaranDao pembayaranDao;
    private final List<DetailPesanan> keranjang = new ArrayList<>();

    public TransaksiController() {
        this(new MenuDaoJdbc(), new PesananDaoJdbc(), new PembayaranDaoJdbc());
    }

    public TransaksiController(MenuDao menuDao) {
        this(menuDao, new PesananDaoJdbc(), new PembayaranDaoJdbc());
    }

    public TransaksiController(MenuDao menuDao, PesananDao pesananDao, PembayaranDao pembayaranDao) {
        this.menuDao = menuDao;
        this.pesananDao = pesananDao;
        this.pembayaranDao = pembayaranDao;
    }

    public List<Menu> ambilSemuaMenuAktif() {
        List<Menu> hasil = new ArrayList<>();
        for (Menu m : menuDao.cariSemua()) {
            if (m != null && m.isAktif()) {
                hasil.add(m);
            }
        }
        return hasil;
    }

    public boolean tambahPesanan(Menu menu, int jumlah) {
        if (menu == null || jumlah <= 0 || !menu.isTersedia() || jumlah > menu.getStok()) {
            return false;
        }
        for (DetailPesanan d : keranjang) {
            if (d.getMenu() != null && d.getMenu().getIdMenu() == menu.getIdMenu()) {
                int totalQty = d.getJumlah() + jumlah;
                if (totalQty > menu.getStok()) {
                    return false;
                }
                d.setJumlah(totalQty);
                return true;
            }
        }
        keranjang.add(new DetailPesanan(menu, jumlah));
        return true;
    }

    public void hapusPesanan(int idMenu) {
        keranjang.removeIf(d -> d.getMenu() != null && d.getMenu().getIdMenu() == idMenu);
    }

    public void resetKeranjang() {
        keranjang.clear();
    }

    public List<DetailPesanan> getKeranjang() {
        return List.copyOf(keranjang);
    }

    public double hitungTotal() {
        double total = 0.0;
        for (DetailPesanan d : keranjang) {
            total += d.hitungSubtotal();
        }
        return total;
    }

    public double hitungKembalian(double bayar) {
        return bayar - hitungTotal();
    }

    /**
     * Menyimpan keranjang sebagai pesanan berstatus DISIMPAN, memvalidasi harga dan stok
     * terbaru dari DB, lalu mengurangi stok setelah INSERT header+detail berhasil.
     * Jika pembaruan stok gagal di tengah jalan, stok yang sudah berubah dipulihkan
     * dan pesanan yang baru tersimpan dihapus kembali (detail ikut terhapus via CASCADE).
     */
    public Pesanan simpanPesanan(Pengguna kasir) {
        if (kasir == null || kasir.getIdPengguna() <= 0) {
            throw new IllegalArgumentException(
                    "Pengguna kasir aktif tidak valid (id_pengguna harus lebih dari 0).");
        }
        if (keranjang.isEmpty()) {
            throw new IllegalArgumentException("Keranjang pesanan masih kosong.");
        }

        Map<Integer, Menu> menuDbMap = new HashMap<>();
        Map<Integer, Integer> qtyPerMenu = new HashMap<>();
        List<DetailPesanan> detailSiapSimpan = new ArrayList<>();
        double totalBayar = 0.0;

        for (DetailPesanan item : keranjang) {
            if (item == null || item.getMenu() == null || item.getMenu().getIdMenu() <= 0) {
                throw new IllegalArgumentException("Data menu pada keranjang tidak valid.");
            }
            if (item.getJumlah() <= 0) {
                throw new IllegalArgumentException("Jumlah item harus lebih dari 0.");
            }

            int idMenu = item.getMenu().getIdMenu();
            Menu menuDb = menuDbMap.computeIfAbsent(idMenu, id ->
                    menuDao.cariBerdasarkanId(id).orElseThrow(() ->
                            new IllegalArgumentException("Menu ID " + id + " tidak ditemukan di database.")));

            if (!menuDb.isAktif()) {
                throw new IllegalArgumentException("Menu sedang nonaktif: " + menuDb.getNamaMenu());
            }

            int akumulasi = qtyPerMenu.getOrDefault(idMenu, 0) + item.getJumlah();
            if (akumulasi > menuDb.getStok()) {
                throw new IllegalArgumentException(
                        "Stok tidak mencukupi untuk " + menuDb.getNamaMenu()
                        + " (tersisa: " + menuDb.getStok() + ").");
            }
            qtyPerMenu.put(idMenu, akumulasi);

            DetailPesanan detail = new DetailPesanan(menuDb, item.getJumlah());
            detailSiapSimpan.add(detail);
            totalBayar += detail.hitungSubtotal();
        }

        Pesanan pesanan = new Pesanan();
        pesanan.setPengguna(kasir);
        pesanan.setTanggal(LocalDateTime.now());
        pesanan.setStatus(StatusPesanan.DISIMPAN);
        pesanan.setTotalBayar(totalBayar);
        pesanan.setDaftarDetail(detailSiapSimpan);

        Pesanan tersimpan = pesananDao.simpan(pesanan);

        Map<Integer, Integer> stokAwalBerubah = new HashMap<>();
        try {
            for (Map.Entry<Integer, Integer> entry : qtyPerMenu.entrySet()) {
                Menu menuDb = menuDbMap.get(entry.getKey());
                int stokAwal = menuDb.getStok();
                menuDb.setStok(stokAwal - entry.getValue());
                if (!menuDao.ubah(menuDb)) {
                    throw new DataAksesException("Gagal memperbarui stok menu: " + menuDb.getNamaMenu());
                }
                stokAwalBerubah.put(entry.getKey(), stokAwal);
            }
        } catch (DataAksesException ex) {
            for (Map.Entry<Integer, Integer> entry : stokAwalBerubah.entrySet()) {
                Menu menuDb = menuDbMap.get(entry.getKey());
                menuDb.setStok(entry.getValue());
                try {
                    menuDao.ubah(menuDb);
                } catch (DataAksesException ignored) {
                }
            }
            try {
                pesananDao.hapus(tersimpan.getIdPesanan());
            } catch (DataAksesException ignored) {
            }
            throw ex;
        }

        resetKeranjang();
        return tersimpan;
    }

    /**
     * Memproses pembayaran TUNAI untuk pesanan berstatus DISIMPAN lalu mengubah status ke LUNAS.
     */
    public Pembayaran bayarPesanan(Pesanan pesanan, double nominalDiterima) {
        if (pesanan == null || pesanan.getIdPesanan() <= 0) {
            throw new IllegalArgumentException("Pesanan belum tersimpan di database.");
        }
        if (!Double.isFinite(nominalDiterima) || nominalDiterima <= 0) {
            throw new IllegalArgumentException("Nominal diterima harus lebih dari 0.");
        }

        Pesanan pesananDb = pesananDao.cariBerdasarkanId(pesanan.getIdPesanan())
                .orElseThrow(() -> new IllegalArgumentException("Pesanan tidak ditemukan di database."));

        if (pesananDb.getStatus() == StatusPesanan.LUNAS) {
            throw new IllegalArgumentException("Pesanan #" + pesananDb.getIdPesanan() + " sudah lunas.");
        }
        if (pesananDb.getStatus() == StatusPesanan.DIBATALKAN) {
            throw new IllegalArgumentException("Pesanan yang dibatalkan tidak dapat dibayar.");
        }
        if (pembayaranDao.cariBerdasarkanPesananId(pesananDb.getIdPesanan()).isPresent()) {
            throw new IllegalArgumentException("Pesanan #" + pesananDb.getIdPesanan() + " sudah memiliki pembayaran.");
        }
        if (nominalDiterima < pesananDb.getTotalBayar()) {
            throw new IllegalArgumentException("Nominal diterima kurang dari total bayar.");
        }
        if (pesananDb.getPengguna() == null || pesananDb.getPengguna().getIdPengguna() <= 0) {
            throw new IllegalArgumentException("ID pengguna pada pesanan tidak valid.");
        }
        if (pesananDb.getTanggal() == null) {
            pesananDb.setTanggal(LocalDateTime.now());
        }

        double kembalian = Math.max(0.0, nominalDiterima - pesananDb.getTotalBayar());
        Pembayaran pembayaran = new Pembayaran(
                0,
                pesananDb,
                LocalDateTime.now(),
                MetodePembayaran.TUNAI,
                nominalDiterima,
                kembalian
        );

        Pembayaran tersimpan = pembayaranDao.simpan(pembayaran);

        pesananDb.setStatus(StatusPesanan.LUNAS);
        if (!pesananDao.ubah(pesananDb)) {
            throw new DataAksesException(
                    "Pembayaran tersimpan, tetapi gagal memperbarui status pesanan #"
                    + pesananDb.getIdPesanan() + " menjadi LUNAS.");
        }
        return tersimpan;
    }

    /**
     * Pembayaran langsung keranjang memakai pengguna aktif: menyimpan pesanan,
     * mencatat pembayaran TUNAI, mengubah status ke LUNAS, dan mengurangi stok.
     */
    public boolean bayar(double uangBayar) {
        Pengguna kasir = LoginController.getPenggunaAktif();
        if (keranjang.isEmpty() || !Double.isFinite(uangBayar)
                || kasir == null || kasir.getIdPengguna() <= 0) {
            return false;
        }

        Map<Integer, Menu> menuDbMap = new HashMap<>();
        Map<Integer, Integer> qtyPerMenu = new HashMap<>();
        double totalTerbaru = 0.0;

        for (DetailPesanan d : keranjang) {
            if (d == null || d.getMenu() == null || d.getMenu().getIdMenu() <= 0 || d.getJumlah() <= 0) {
                return false;
            }
            int idMenu = d.getMenu().getIdMenu();
            Menu menuDb = menuDbMap.get(idMenu);
            if (menuDb == null) {
                Optional<Menu> opt = menuDao.cariBerdasarkanId(idMenu);
                if (opt.isEmpty() || !opt.get().isAktif()) {
                    return false;
                }
                menuDb = opt.get();
                menuDbMap.put(idMenu, menuDb);
            }
            int akumulasi = qtyPerMenu.getOrDefault(idMenu, 0) + d.getJumlah();
            if (akumulasi > menuDb.getStok()) {
                return false;
            }
            qtyPerMenu.put(idMenu, akumulasi);
            totalTerbaru += menuDb.getHarga() * d.getJumlah();
        }
        if (uangBayar < totalTerbaru) {
            return false;
        }

        Pesanan tersimpan = simpanPesanan(kasir);
        bayarPesanan(tersimpan, uangBayar);
        return true;
    }

    public List<Pesanan> ambilSemuaPesanan() {
        return pesananDao.cariSemua();
    }

    public Optional<Pesanan> cariPesananById(int idPesanan) {
        if (idPesanan <= 0) {
            return Optional.empty();
        }
        return pesananDao.cariBerdasarkanId(idPesanan);
    }

    /**
     * Membatalkan pesanan DISIMPAN dan memulihkan stok menu dengan memuat ulang objek
     * Menu utuh dari MenuDao (karena PesananDaoJdbc tidak mengisi field kategori pada Menu).
     */
    public boolean batalkanPesanan(int idPesanan) {
        if (idPesanan <= 0) {
            return false;
        }
        Optional<Pesanan> opt = pesananDao.cariBerdasarkanId(idPesanan);
        if (opt.isEmpty()) {
            return false;
        }
        Pesanan pesanan = opt.get();
        if (pesanan.getStatus() == StatusPesanan.LUNAS) {
            throw new IllegalArgumentException("Pesanan yang sudah LUNAS tidak dapat dibatalkan.");
        }
        if (pesanan.getStatus() == StatusPesanan.DIBATALKAN) {
            throw new IllegalArgumentException("Pesanan sudah berstatus DIBATALKAN.");
        }
        if (pembayaranDao.cariBerdasarkanPesananId(idPesanan).isPresent()) {
            throw new IllegalArgumentException("Pesanan yang sudah memiliki pembayaran tidak dapat dibatalkan.");
        }
        if (pesanan.getPengguna() == null || pesanan.getPengguna().getIdPengguna() <= 0) {
            throw new IllegalArgumentException("ID pengguna pada pesanan tidak valid.");
        }
        if (pesanan.getTanggal() == null) {
            pesanan.setTanggal(LocalDateTime.now());
        }

        pesanan.setStatus(StatusPesanan.DIBATALKAN);
        if (!pesananDao.ubah(pesanan)) {
            return false;
        }

        if (pesanan.getDaftarDetail() != null) {
            Map<Integer, Integer> kembaliPerMenu = new HashMap<>();
            for (DetailPesanan d : pesanan.getDaftarDetail()) {
                if (d != null && d.getMenu() != null && d.getMenu().getIdMenu() > 0 && d.getJumlah() > 0) {
                    int idMenu = d.getMenu().getIdMenu();
                    kembaliPerMenu.put(idMenu, kembaliPerMenu.getOrDefault(idMenu, 0) + d.getJumlah());
                }
            }
            for (Map.Entry<Integer, Integer> entry : kembaliPerMenu.entrySet()) {
                menuDao.cariBerdasarkanId(entry.getKey()).ifPresent(menuDb -> {
                    menuDb.setStok(menuDb.getStok() + entry.getValue());
                    menuDao.ubah(menuDb);
                });
            }
        }
        return true;
    }
}