/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kelompoka4.pbo2.dao.memori;

import com.kelompoka4.pbo2.dao.KategoriDao;
import com.kelompoka4.pbo2.model.Kategori;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author Fachri Albar (2410010211)
 */
public class KategoriDaoMemori implements KategoriDao {
    private final List<Kategori> daftarKategori = new ArrayList<>();
    private int autoIncrementId = 1;

    public KategoriDaoMemori() {
        simpan(new Kategori(0, "Kopi Espresso"));
        simpan(new Kategori(0, "Non-Kopi"));
        simpan(new Kategori(0, "Makanan Ringan"));
    }

    @Override
    public List<Kategori> cariSemua() {
        return new ArrayList<>(daftarKategori);
    }

    @Override
    public Optional<Kategori> cariBerdasarkanId(int idKategori) {
        for (Kategori k : daftarKategori) {
            if (k.getIdKategori() == idKategori) {
                return Optional.of(k);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Kategori> cari(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return cariSemua();
        }
        String kunci = kataKunci.trim().toLowerCase();
        List<Kategori> hasil = new ArrayList<>();
        for (Kategori k : daftarKategori) {
            if (k.getNamaKategori() != null
                    && k.getNamaKategori().toLowerCase().contains(kunci)) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    @Override
    public Optional<Kategori> cariBerdasarkanNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            return Optional.empty();
        }
        String target = nama.trim();
        for (Kategori k : daftarKategori) {
            if (k.getNamaKategori() != null
                    && k.getNamaKategori().trim().equalsIgnoreCase(target)) {
                return Optional.of(k);
            }
        }
        return Optional.empty();
    }

    @Override
    public Kategori simpan(Kategori item) {
        if (item.getIdKategori() <= 0) {
            item.setIdKategori(autoIncrementId++);
        }
        daftarKategori.add(item);
        return item;
    }

    @Override
    public boolean ubah(Kategori item) {
        for (int i = 0; i < daftarKategori.size(); i++) {
            if (daftarKategori.get(i).getIdKategori() == item.getIdKategori()) {
                daftarKategori.set(i, item);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean hapus(int idKategori) {
        return daftarKategori.removeIf(k -> k.getIdKategori() == idKategori);
    }
}
