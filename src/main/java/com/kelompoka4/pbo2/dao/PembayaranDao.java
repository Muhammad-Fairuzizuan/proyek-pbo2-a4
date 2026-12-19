package com.kelompoka4.pbo2.dao;

import com.kelompoka4.pbo2.model.Pembayaran;
import java.util.List;
import java.util.Optional;

public interface PembayaranDao {
    List<Pembayaran> cariSemua();
    Optional<Pembayaran> cariBerdasarkanPesananId(int idPesanan);
    Pembayaran simpan(Pembayaran pembayaran);
}
