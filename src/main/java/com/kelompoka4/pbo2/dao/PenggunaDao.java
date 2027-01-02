package com.kelompoka4.pbo2.dao;

import com.kelompoka4.pbo2.model.Pengguna;
import java.util.List;
import java.util.Optional;

public interface PenggunaDao {

    List<Pengguna> cariSemua();

    Optional<Pengguna> cariBerdasarkanId(int idPengguna);

    Optional<Pengguna> cariBerdasarkanUsername(String username);

    Optional<Pengguna> cariDenganHash(String username, String hash);

    Pengguna simpan(Pengguna pengguna);

    boolean ubah(Pengguna pengguna);

    boolean hapus(int idPengguna);
}
