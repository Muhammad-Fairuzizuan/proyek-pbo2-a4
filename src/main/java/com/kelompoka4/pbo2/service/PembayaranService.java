package com.kelompoka4.pbo2.service;

import com.kelompoka4.pbo2.dao.PembayaranDao;
import com.kelompoka4.pbo2.dao.PesananDao;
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
        if (pembayaran == null || pesananRef == null || pesananRef.getIdPesanan() <= 0 || pembayaran.getNominalDiterima() <= 0) {
            throw new IllegalArgumentException("Data pembayaran tidak valid");
        }
        Pembayaran tersimpan = pembayaranDao.simpan(pembayaran);
        pesananDao.cariBerdasarkanId(pesananRef.getIdPesanan()).ifPresent(pesanan -> {
            pesanan.setStatus(StatusPesanan.LUNAS);
            pesananDao.ubah(pesanan);
        });
        return tersimpan;
    }
}
