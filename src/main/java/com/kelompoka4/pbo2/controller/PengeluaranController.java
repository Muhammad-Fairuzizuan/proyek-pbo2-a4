/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kelompoka4.pbo2.controller;

import com.kelompoka4.pbo2.dao.DataAksesException;
import com.kelompoka4.pbo2.dao.LaporanDao;
import com.kelompoka4.pbo2.dao.jdbc.LaporanDaoJdbc;
import com.kelompoka4.pbo2.model.Pengeluaran;
import com.kelompoka4.pbo2.model.Pengguna;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
/**
 * 
 * @author Akmall
 */
public class PengeluaranController {

    private static final int MAX_KETERANGAN = 150;
    private static final LocalDate TANGGAL_MIN = LocalDate.of(2000, 1, 1);
    private static final LocalDate TANGGAL_MAX = LocalDate.of(2099, 12, 31);

    private final JPanel view;
    private final LaporanDao laporanDao;

    public PengeluaranController() {
        this(null, new LaporanDaoJdbc());
    }

    public PengeluaranController(JPanel view) {
        this(view, new LaporanDaoJdbc());
    }

    public PengeluaranController(JPanel view, LaporanDao laporanDao) {
        this.view = view;
        this.laporanDao = laporanDao;
        if (this.view != null) {
            initListeners();
            muatData();
        }
    }

    private void initListeners() {
        // TODO: pasang ActionListener pada komponen view bila sudah tersedia
    }

    public void muatData() {
        try {
            cariSemua();
            // TODO: isi tabel pada view saat PengeluaranDao tersedia
        } catch (DataAksesException ex) {
            tampilkanDataAksesError(ex);
        }
    }

    public List<Pengeluaran> cariSemua() {
        // TODO: delegasikan ke pengeluaranDao.cariSemua() saat PengeluaranDao tersedia
        return Collections.emptyList();
    }

    public Optional<Pengeluaran> cariBerdasarkanId(int idPengeluaran) {
        if (idPengeluaran <= 0) {
            return Optional.empty();
        }
        // TODO: delegasikan ke pengeluaranDao.cariBerdasarkanId(idPengeluaran)
        return Optional.empty();
    }

    public double hitungTotalPengeluaran() {
        if (laporanDao == null) {
            return 0.0;
        }
        return laporanDao.hitungTotalPengeluaran(TANGGAL_MIN, TANGGAL_MAX);
    }

    public boolean simpan(String keterangan, double nominal, LocalDate tanggal) {
        return simpan(LoginController.getPenggunaAktif(), keterangan, nominal, tanggal);
    }

    public boolean simpan(Pengguna pengguna, String keterangan, double nominal, LocalDate tanggal) {
        if (keterangan == null || keterangan.isBlank()
                || !Double.isFinite(nominal) || nominal <= 0
                || tanggal == null) {
            tampilkanError("Keterangan, nominal (lebih dari 0), dan tanggal wajib diisi.");
            return false;
        }
        if (keterangan.trim().length() > MAX_KETERANGAN) {
            tampilkanError("Keterangan pengeluaran maksimal " + MAX_KETERANGAN + " karakter.");
            return false;
        }
        if (pengguna == null || pengguna.getIdPengguna() <= 0) {
            tampilkanError("Pengguna pencatat pengeluaran tidak valid (id_pengguna harus lebih dari 0).");
            return false;
        }
        // TODO: delegasikan ke pengeluaranDao.simpan(new Pengeluaran(0, pengguna, tanggal, keterangan.trim(), nominal))
        tampilkanError("PengeluaranDao belum tersedia dari tim DAO, data belum disimpan ke database.");
        return false;
    }

    public boolean ubah(int idPengeluaran, String keterangan, double nominal, LocalDate tanggal) {
        return ubah(idPengeluaran, LoginController.getPenggunaAktif(), keterangan, nominal, tanggal);
    }

    public boolean ubah(int idPengeluaran, Pengguna pengguna, String keterangan, double nominal, LocalDate tanggal) {
        if (idPengeluaran <= 0
                || keterangan == null || keterangan.isBlank()
                || !Double.isFinite(nominal) || nominal <= 0
                || tanggal == null) {
            tampilkanError("Pilih data pengeluaran dan pastikan input valid.");
            return false;
        }
        if (keterangan.trim().length() > MAX_KETERANGAN) {
            tampilkanError("Keterangan pengeluaran maksimal " + MAX_KETERANGAN + " karakter.");
            return false;
        }
        if (pengguna == null || pengguna.getIdPengguna() <= 0) {
            tampilkanError("Pengguna pencatat pengeluaran tidak valid (id_pengguna harus lebih dari 0).");
            return false;
        }
        // TODO: delegasikan ke pengeluaranDao.ubah(new Pengeluaran(idPengeluaran, pengguna, tanggal, keterangan.trim(), nominal))
        tampilkanError("PengeluaranDao belum tersedia dari tim DAO, data belum diubah di database.");
        return false;
    }

    public boolean hapus(int idPengeluaran) {
        if (idPengeluaran <= 0) {
            tampilkanError("Pilih data pengeluaran yang ingin dihapus.");
            return false;
        }
        // TODO: delegasikan ke pengeluaranDao.hapus(idPengeluaran)
        tampilkanError("PengeluaranDao belum tersedia dari tim DAO, data belum dihapus dari database.");
        return false;
    }

    private void tampilkanDataAksesError(DataAksesException ex) {
        String pesan = ex.getMessage();
        if (ex.getCause() != null
                && ex.getCause().getMessage() != null
                && (pesan == null || !pesan.contains(ex.getCause().getMessage()))) {
            pesan = (pesan == null ? "" : pesan) + "\n\nDetail: " + ex.getCause().getMessage();
        }
        tampilkanError(pesan);
    }

    private void tampilkanError(String pesan) {
        if (view != null) {
            JOptionPane.showMessageDialog(view, pesan, "Validasi Pengeluaran", JOptionPane.ERROR_MESSAGE);
        }
    }
}