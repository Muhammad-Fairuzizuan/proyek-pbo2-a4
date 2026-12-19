package com.kelompoka4.pbo2.dao;

import com.kelompoka4.pbo2.model.Kategori;
import java.util.List;
import java.util.Optional;

public interface KategoriDao {

    List<Kategori> cariSemua();

    Optional<Kategori> cariBerdasarkanId(int idKategori);

    List<Kategori> cari(String kataKunci);

    Optional<Kategori> cariBerdasarkanNama(String nama);

    Kategori simpan(Kategori item);

    boolean ubah(Kategori item);

    boolean hapus(int idKategori);
}
