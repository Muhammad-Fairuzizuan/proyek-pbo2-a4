package com.kelompoka4.pbo2.dao;

import com.kelompoka4.pbo2.model.Pesanan;
import java.util.List;
import java.util.Optional;

public interface PesananDao {
    List<Pesanan> cariSemua();
    Optional<Pesanan> cariBerdasarkanId(int idPesanan);
    Pesanan simpan(Pesanan pesanan);
    boolean ubah(Pesanan pesanan);
    boolean hapus(int idPesanan);
}
