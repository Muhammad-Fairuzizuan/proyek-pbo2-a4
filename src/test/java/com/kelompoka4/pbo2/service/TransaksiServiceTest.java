package com.kelompoka4.pbo2.service;

import com.kelompoka4.pbo2.dao.MenuDao;
import com.kelompoka4.pbo2.dao.PembayaranDao;
import com.kelompoka4.pbo2.dao.PesananDao;
import com.kelompoka4.pbo2.model.DetailPesanan;
import com.kelompoka4.pbo2.model.Kategori;
import com.kelompoka4.pbo2.model.Menu;
import com.kelompoka4.pbo2.model.MetodePembayaran;
import com.kelompoka4.pbo2.model.Pembayaran;
import com.kelompoka4.pbo2.model.Pengguna;
import com.kelompoka4.pbo2.model.Pesanan;
import com.kelompoka4.pbo2.model.Role;
import com.kelompoka4.pbo2.model.StatusPesanan;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransaksiServiceTest {

    private MenuDaoStub menuDao;
    private PesananDaoStub pesananDao;
    private PembayaranDaoStub pembayaranDao;
    private PesananService pesananService;
    private PembayaranService pembayaranService;

    private Pengguna kasir;
    private Menu americano;
    private Menu matchaLatte;
    private Menu menuNonaktif;

    @BeforeEach
    void setUp() {
        menuDao = new MenuDaoStub();
        pesananDao = new PesananDaoStub(menuDao);
        pembayaranDao = new PembayaranDaoStub(pesananDao);

        pesananService = new PesananService(pesananDao, menuDao);
        pembayaranService = new PembayaranService(pembayaranDao, pesananDao);

        kasir = new Pengguna(1, "Rina Wulandari", "kasir1", "hash", Role.KASIR);
        Kategori kopi = new Kategori(1, "Kopi Hitam");
        Kategori nonKopi = new Kategori(2, "Non-Kopi");

        americano = menuDao.simpan(new Menu(1, kopi, "Americano", 18000.0, 10, true));
        matchaLatte = menuDao.simpan(new Menu(2, nonKopi, "Matcha Latte", 24000.0, 3, true));
        menuNonaktif = menuDao.simpan(new Menu(3, kopi, "Es Kopi Musiman", 22000.0, 8, false));
    }

    private Pesanan buatKeranjangDasar() {
        Pesanan pesanan = new Pesanan();
        pesanan.setPengguna(kasir);
        pesanan.setTanggal(LocalDateTime.of(2026, 12, 20, 10, 0));
        return pesanan;
    }

    @Test
    void pesananValidBerhasilDisimpanTotalBenarDanStokBerkurang() {
        Pesanan pesanan = buatKeranjangDasar();
        pesanan.tambahDetail(new DetailPesanan(americano, 2));
        pesanan.tambahDetail(new DetailPesanan(matchaLatte, 1));

        Pesanan tersimpan = pesananService.buatPesanan(pesanan);

        assertTrue(tersimpan.getIdPesanan() > 0);
        assertEquals(60000.0, tersimpan.getTotalBayar(), 0.001);
        assertEquals(StatusPesanan.DISIMPAN, tersimpan.getStatus());
        assertEquals(1, pesananDao.cariSemua().size());
        assertEquals(8, menuDao.cariBerdasarkanId(americano.getIdMenu()).orElseThrow().getStok());
        assertEquals(2, menuDao.cariBerdasarkanId(matchaLatte.getIdMenu()).orElseThrow().getStok());
    }

    @Test
    void pesananDenganKeranjangKosongDitolak() {
        Pesanan pesananKosong = buatKeranjangDasar();

        assertThrows(IllegalArgumentException.class, () -> pesananService.buatPesanan(pesananKosong));
        assertTrue(pesananDao.cariSemua().isEmpty());
    }

    @Test
    void pesananDenganJumlahItemKurangAtauSamaDenganNolDitolak() {
        Pesanan pesananNol = buatKeranjangDasar();
        pesananNol.tambahDetail(new DetailPesanan(americano, 0));

        assertThrows(IllegalArgumentException.class, () -> pesananService.buatPesanan(pesananNol));

        Pesanan pesananNegatif = buatKeranjangDasar();
        pesananNegatif.tambahDetail(new DetailPesanan(americano, -1));

        assertThrows(IllegalArgumentException.class, () -> pesananService.buatPesanan(pesananNegatif));
        assertEquals(10, menuDao.cariBerdasarkanId(americano.getIdMenu()).orElseThrow().getStok());
        assertTrue(pesananDao.cariSemua().isEmpty());
    }

    @Test
    void pesananMelebihiStokDitolakDanStokTidakBerubah() {
        Pesanan pesanan = buatKeranjangDasar();
        pesanan.tambahDetail(new DetailPesanan(americano, 2));
        pesanan.tambahDetail(new DetailPesanan(matchaLatte, 5));

        assertThrows(IllegalArgumentException.class, () -> pesananService.buatPesanan(pesanan));
        assertEquals(10, menuDao.cariBerdasarkanId(americano.getIdMenu()).orElseThrow().getStok());
        assertEquals(3, menuDao.cariBerdasarkanId(matchaLatte.getIdMenu()).orElseThrow().getStok());
        assertTrue(pesananDao.cariSemua().isEmpty());
    }

    @Test
    void pesananDenganMenuTidakAktifDitolak() {
        Pesanan pesanan = buatKeranjangDasar();
        pesanan.tambahDetail(new DetailPesanan(menuNonaktif, 1));

        assertThrows(IllegalArgumentException.class, () -> pesananService.buatPesanan(pesanan));
        assertEquals(8, menuDao.cariBerdasarkanId(menuNonaktif.getIdMenu()).orElseThrow().getStok());
        assertTrue(pesananDao.cariSemua().isEmpty());
    }

    @Test
    void pembayaranTunaiValidHitungKembalianDanUbahStatusLunas() {
        Pesanan pesanan = buatKeranjangDasar();
        pesanan.tambahDetail(new DetailPesanan(americano, 2));
        Pesanan tersimpan = pesananService.buatPesanan(pesanan);

        Pembayaran pembayaran = new Pembayaran();
        pembayaran.setPesanan(tersimpan);
        pembayaran.setMetode(MetodePembayaran.TUNAI);
        pembayaran.setNominalDiterima(50000.0);

        Pembayaran hasil = pembayaranService.prosesPembayaran(pembayaran);

        assertTrue(hasil.getIdPembayaran() > 0);
        assertEquals(14000.0, hasil.getKembalian(), 0.001);
        assertTrue(pembayaranDao.cariBerdasarkanPesananId(tersimpan.getIdPesanan()).isPresent());
        assertEquals(StatusPesanan.LUNAS,
                pesananDao.cariBerdasarkanId(tersimpan.getIdPesanan()).orElseThrow().getStatus());
    }

    @Test
    void pembayaranDenganNominalKurangDariTotalBayarDitolak() {
        Pesanan pesanan = buatKeranjangDasar();
        pesanan.tambahDetail(new DetailPesanan(matchaLatte, 2));
        Pesanan tersimpan = pesananService.buatPesanan(pesanan);

        Pembayaran pembayaran = new Pembayaran();
        pembayaran.setPesanan(tersimpan);
        pembayaran.setMetode(MetodePembayaran.TUNAI);
        pembayaran.setNominalDiterima(40000.0);

        assertThrows(IllegalArgumentException.class, () -> pembayaranService.prosesPembayaran(pembayaran));
        assertTrue(pembayaranDao.cariSemua().isEmpty());
        assertEquals(StatusPesanan.DISIMPAN,
                pesananDao.cariBerdasarkanId(tersimpan.getIdPesanan()).orElseThrow().getStatus());
    }

    private static class MenuDaoStub implements MenuDao {

        private final Map<Integer, Menu> data = new LinkedHashMap<>();
        private int nextId = 1;

        @Override
        public List<Menu> cariSemua() {
            return new ArrayList<>(data.values());
        }

        @Override
        public Optional<Menu> cariBerdasarkanId(int idMenu) {
            return Optional.ofNullable(data.get(idMenu));
        }

        @Override
        public List<Menu> cariBerdasarkanKategori(int idKategori) {
            List<Menu> hasil = new ArrayList<>();
            for (Menu m : data.values()) {
                if (m.getKategori() != null && m.getKategori().getIdKategori() == idKategori) {
                    hasil.add(m);
                }
            }
            return hasil;
        }

        @Override
        public List<Menu> cari(String kataKunci) {
            if (kataKunci == null || kataKunci.isBlank()) {
                return cariSemua();
            }
            String kunci = kataKunci.trim().toLowerCase();
            List<Menu> hasil = new ArrayList<>();
            for (Menu m : data.values()) {
                if (m.getNamaMenu() != null && m.getNamaMenu().toLowerCase().contains(kunci)) {
                    hasil.add(m);
                }
            }
            return hasil;
        }

        @Override
        public Optional<Menu> cariBerdasarkanNama(String nama) {
            if (nama == null || nama.isBlank()) {
                return Optional.empty();
            }
            for (Menu m : data.values()) {
                if (m.getNamaMenu() != null && m.getNamaMenu().equalsIgnoreCase(nama.trim())) {
                    return Optional.of(m);
                }
            }
            return Optional.empty();
        }

        @Override
        public Menu simpan(Menu item) {
            if (item.getIdMenu() <= 0) {
                item.setIdMenu(nextId++);
            } else if (item.getIdMenu() >= nextId) {
                nextId = item.getIdMenu() + 1;
            }
            data.put(item.getIdMenu(), item);
            return item;
        }

        @Override
        public boolean ubah(Menu item) {
            if (!data.containsKey(item.getIdMenu())) {
                return false;
            }
            data.put(item.getIdMenu(), item);
            return true;
        }

        @Override
        public boolean hapus(int idMenu) {
            return data.remove(idMenu) != null;
        }
    }

    private static class PesananDaoStub implements PesananDao {

        private final MenuDaoStub menuDao;
        private final Map<Integer, Pesanan> data = new LinkedHashMap<>();
        private int nextId = 1;

        PesananDaoStub(MenuDaoStub menuDao) {
            this.menuDao = menuDao;
        }

        @Override
        public List<Pesanan> cariSemua() {
            return new ArrayList<>(data.values());
        }

        @Override
        public Optional<Pesanan> cariBerdasarkanId(int idPesanan) {
            return Optional.ofNullable(data.get(idPesanan));
        }

        @Override
        public Pesanan simpan(Pesanan pesanan) {
            // Simulasi transaksi atomik PesananDaoJdbc: simpan header + detail + kurangi stok
            for (DetailPesanan detail : pesanan.getDaftarDetail()) {
                Menu menu = menuDao.cariBerdasarkanId(detail.getMenu().getIdMenu())
                        .orElseThrow(() -> new IllegalStateException("Menu tidak ditemukan di stub."));
                if (menu.getStok() < detail.getJumlah()) {
                    throw new IllegalStateException("Stok menu tidak mencukupi di stub.");
                }
                menu.setStok(menu.getStok() - detail.getJumlah());
            }
            if (pesanan.getIdPesanan() <= 0) {
                pesanan.setIdPesanan(nextId++);
            }
            data.put(pesanan.getIdPesanan(), pesanan);
            return pesanan;
        }

        @Override
        public boolean ubah(Pesanan pesanan) {
            if (!data.containsKey(pesanan.getIdPesanan())) {
                return false;
            }
            data.put(pesanan.getIdPesanan(), pesanan);
            return true;
        }

        @Override
        public boolean hapus(int idPesanan) {
            return data.remove(idPesanan) != null;
        }
    }

    private static class PembayaranDaoStub implements PembayaranDao {

        private final PesananDaoStub pesananDao;
        private final Map<Integer, Pembayaran> data = new LinkedHashMap<>();
        private int nextId = 1;

        PembayaranDaoStub(PesananDaoStub pesananDao) {
            this.pesananDao = pesananDao;
        }

        @Override
        public List<Pembayaran> cariSemua() {
            return new ArrayList<>(data.values());
        }

        @Override
        public Optional<Pembayaran> cariBerdasarkanPesananId(int idPesanan) {
            for (Pembayaran p : data.values()) {
                if (p.getPesanan() != null && p.getPesanan().getIdPesanan() == idPesanan) {
                    return Optional.of(p);
                }
            }
            return Optional.empty();
        }

        @Override
        public Pembayaran simpan(Pembayaran pembayaran) {
            // Simulasi transaksi atomik PembayaranDaoJdbc: simpan pembayaran + ubah status LUNAS
            if (pembayaran.getIdPembayaran() <= 0) {
                pembayaran.setIdPembayaran(nextId++);
            }
            data.put(pembayaran.getIdPembayaran(), pembayaran);
            if (pembayaran.getPesanan() != null) {
                pesananDao.cariBerdasarkanId(pembayaran.getPesanan().getIdPesanan())
                        .ifPresent(p -> p.setStatus(StatusPesanan.LUNAS));
                pembayaran.getPesanan().setStatus(StatusPesanan.LUNAS);
            }
            return pembayaran;
        }
    }
}
