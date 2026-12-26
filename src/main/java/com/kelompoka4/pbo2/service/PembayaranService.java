package com.kelompoka4.pbo2.service;

import com.kelompoka4.pbo2.dao.PembayaranDao;
import com.kelompoka4.pbo2.dao.PesananDao;
import com.kelompoka4.pbo2.model.MetodePembayaran;
import com.kelompoka4.pbo2.model.Pembayaran;
import com.kelompoka4.pbo2.model.Pesanan;
import com.kelompoka4.pbo2.model.StatusPesanan;

import java.time.LocalDateTime;

public class PembayaranService {

    private final PembayaranDao pembayaranDao;
    private final PesananDao pesananDao;

    public PembayaranService(PembayaranDao pembayaranDao, PesananDao pesananDao) {
        this.pembayaranDao = pembayaranDao;
        this.pesananDao = pesananDao;
    }

    public Pembayaran bayarTunai(int idPesanan, double nominalDiterima) {
        return prosesPembayaran(idPesanan, MetodePembayaran.TUNAI, nominalDiterima);
    }

    public Pembayaran prosesPembayaran(Pembayaran pembayaran) {
        if (pembayaran == null || pembayaran.getPesanan() == null) {
            throw new IllegalArgumentException("Data pembayaran dan pesanan wajib diisi.");
        }
        return prosesPembayaran(
                pembayaran.getPesanan().getIdPesanan(),
                pembayaran.getMetode(),
                pembayaran.getNominalDiterima()
        );
    }

    public Pembayaran prosesPembayaran(int idPesanan, MetodePembayaran metode, double nominalDiterima) {
        // 1. Validasi pesanan valid
        Pesanan pesanan = pesananDao.cariBerdasarkanId(idPesanan)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Pesanan dengan ID " + idPesanan + " tidak ditemukan."
                ));

        if (pesanan.getStatus() == StatusPesanan.LUNAS) {
            throw new IllegalStateException("Pesanan ID " + idPesanan + " sudah lunas.");
        }
        if (pesanan.getStatus() == StatusPesanan.DIBATALKAN) {
            throw new IllegalStateException("Pesanan yang sudah dibatalkan tidak dapat dibayar.");
        }

        // 2. Validasi metode pembayaran wajib TUNAI
        if (metode != MetodePembayaran.TUNAI) {
            throw new IllegalArgumentException("Metode pembayaran yang didukung saat ini hanya TUNAI.");
        }

        // 3. Validasi nominal diterima >= total bayar
        double totalBayar = pesanan.getTotalBayar();
        if (nominalDiterima < totalBayar) {
            throw new IllegalArgumentException(
                    "Nominal diterima (" + nominalDiterima + ") kurang dari total bayar (" + totalBayar + ")."
            );
        }

        // 4. Hitung kembalian & buat objek Pembayaran
        double kembalian = nominalDiterima - totalBayar;
        Pembayaran pembayaran = new Pembayaran(
                0,
                pesanan,
                LocalDateTime.now(),
                MetodePembayaran.TUNAI,
                nominalDiterima,
                kembalian
        );

        // 5. Simpan pembayaran
        Pembayaran tersimpan = pembayaranDao.simpan(pembayaran);

        // 6. Ubah status pesanan menjadi LUNAS
        pesanan.setStatus(StatusPesanan.LUNAS);
        pesananDao.ubah(pesanan);

        return tersimpan;
    }
}
