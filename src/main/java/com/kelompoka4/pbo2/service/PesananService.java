package com.kelompoka4.pbo2.service;

import com.kelompoka4.pbo2.dao.MenuDao;
import com.kelompoka4.pbo2.dao.PesananDao;
import com.kelompoka4.pbo2.model.Pesanan;
import java.util.List;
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
        if (pesanan == null || pesanan.getTotalBayar() < 0) {
            throw new IllegalArgumentException("Data pesanan tidak valid");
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
