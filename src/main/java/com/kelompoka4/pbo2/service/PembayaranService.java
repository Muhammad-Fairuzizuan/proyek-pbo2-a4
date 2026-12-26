package com.kelompoka4.pbo2.service;

import com.kelompoka4.pbo2.dao.PembayaranDao;
import com.kelompoka4.pbo2.dao.PesananDao;
import com.kelompoka4.pbo2.model.MetodePembayaran;
import com.kelompoka4.pbo2.model.Pembayaran;
import com.kelompoka4.pbo2.model.Pesanan;
import com.kelompoka4.pbo2.model.StatusPesanan;
import java.util.List;
import java.util.Optional;

public class PembayaranService {

    private final PembayaranDao pembayaranDao;
    private final PesananDao pesananDao;

    public PembayaranService(PembayaranDao pembayaranDao, PesananDao pesananDao) {
        this.pembayaranDao = pembayaranDao;
        this.pesananDao = pesananDao;
    }

    public List<Pembayaran> ambilSemua() {
        return pembayaranDao.cariSemua();
    }

    public Optional<Pembayaran> cariByPesanan(int idPesanan) {
        return pembayaranDao.cariBerdasarkanPesananId(idPesanan);
    }

    public Pembayaran prosesPembayaran(Pembayaran pembayaran) {
        Pesanan pesananRef = pembayaran != null ? pembayaran.getPesanan() : null;
        if (pembayaran == null || pesananRef == null || pesananRef.getIdPesanan() <= 0) {
            throw new IllegalArgumentException("Data pembayaran tidak valid");
        }

        Pesanan pesanan = pesananDao.cariBerdasarkanId(pesananRef.getIdPesanan())
                .orElseThrow(() -> new IllegalArgumentException("Pesanan tidak ditemukan"));

        if (pesanan.getStatus() == StatusPesanan.LUNAS) {
            throw new IllegalArgumentException("Pesanan sudah lunas");
        }

        if (pembayaran.getNominalDiterima() <= 0
                || pembayaran.getNominalDiterima() < pesanan.getTotalBayar()) {
            throw new IllegalArgumentException("Nominal diterima kurang dari total bayar");
        }

        double kembalian = pembayaran.getNominalDiterima() - pesanan.getTotalBayar();
        pembayaran.setKembalian(kembalian);
        if (pembayaran.getMetode() == null) {
            pembayaran.setMetode(MetodePembayaran.TUNAI);
        }
        pembayaran.setPesanan(pesanan);

        Pembayaran tersimpan = pembayaranDao.simpan(pembayaran);
        pesanan.setStatus(StatusPesanan.LUNAS);
        pesanan.setPembayaran(tersimpan);
        pesananDao.ubah(pesanan);
        return tersimpan;
    }
}
