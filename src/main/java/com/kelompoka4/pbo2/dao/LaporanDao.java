package com.kelompoka4.pbo2.dao;

import com.kelompoka4.pbo2.model.ItemLaporanTransaksi;
import com.kelompoka4.pbo2.model.RingkasanPenjualanMenu;

import java.time.LocalDate;
import java.util.List;

public interface LaporanDao {
    List<ItemLaporanTransaksi> cariDaftarTransaksi(LocalDate mulai, LocalDate akhir, String status);

    List<RingkasanPenjualanMenu> cariRingkasanPerMenu(LocalDate mulai, LocalDate akhir);

    double hitungTotalPengeluaran(LocalDate mulai, LocalDate akhir);
}
