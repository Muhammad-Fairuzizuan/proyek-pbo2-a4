/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kelompoka4.pbo2.controller;

import com.kelompoka4.pbo2.dao.DataAksesException;
import com.kelompoka4.pbo2.model.Pengguna;
import com.kelompoka4.pbo2.model.Role;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
/**
 * 
 * @author Akmall
 */
public class PenggunaController {

    private static final int MAX_NAMA_LENGKAP = 100;
    private static final int MAX_USERNAME = 50;

    private final JPanel view;

    public PenggunaController() {
        this.view = null;
    }

    public PenggunaController(JPanel view) {
        this.view = view;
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
            // TODO: isi tabel pada view saat PenggunaDao tersedia
        } catch (DataAksesException ex) {
            tampilkanDataAksesError(ex);
        }
    }

    public List<Pengguna> cariSemua() {
        // TODO: delegasikan ke penggunaDao.cariSemua() saat PenggunaDao tersedia
        return Collections.emptyList();
    }

    public Optional<Pengguna> cariBerdasarkanId(int idPengguna) {
        if (idPengguna <= 0) {
            return Optional.empty();
        }
        // TODO: delegasikan ke penggunaDao.cariBerdasarkanId(idPengguna)
        return Optional.empty();
    }

    public boolean simpan(String namaLengkap, String username, String password, Role role) {
        if (namaLengkap == null || namaLengkap.isBlank()
                || username == null || username.isBlank()
                || password == null || password.isBlank()
                || role == null) {
            tampilkanError("Nama lengkap, username, password, dan role wajib diisi.");
            return false;
        }
        if (namaLengkap.trim().length() > MAX_NAMA_LENGKAP) {
            tampilkanError("Nama lengkap maksimal " + MAX_NAMA_LENGKAP + " karakter.");
            return false;
        }
        if (username.trim().length() > MAX_USERNAME) {
            tampilkanError("Username maksimal " + MAX_USERNAME + " karakter.");
            return false;
        }
        // TODO: hash password dengan LoginController.hashPassword(password),
        // cek duplikat username, lalu simpan via penggunaDao.simpan(...)
        tampilkanError("PenggunaDao belum tersedia dari tim DAO, data belum disimpan ke database.");
        return false;
    }

    public boolean ubah(int idPengguna, String namaLengkap, String username, String passwordOpsional, Role role) {
        if (idPengguna <= 0
                || namaLengkap == null || namaLengkap.isBlank()
                || username == null || username.isBlank()
                || role == null) {
            tampilkanError("Pilih data pengguna dan pastikan field wajib terisi.");
            return false;
        }
        if (namaLengkap.trim().length() > MAX_NAMA_LENGKAP) {
            tampilkanError("Nama lengkap maksimal " + MAX_NAMA_LENGKAP + " karakter.");
            return false;
        }
        if (username.trim().length() > MAX_USERNAME) {
            tampilkanError("Username maksimal " + MAX_USERNAME + " karakter.");
            return false;
        }
        // TODO: jika passwordOpsional tidak kosong, hash ulang dengan LoginController.hashPassword(...);
        // jika kosong, pertahankan hash lama lalu panggil penggunaDao.ubah(...)
        tampilkanError("PenggunaDao belum tersedia dari tim DAO, data belum diubah di database.");
        return false;
    }

    public boolean hapus(int idPengguna) {
        if (idPengguna <= 0) {
            tampilkanError("Pilih data pengguna yang ingin dihapus.");
            return false;
        }
        Pengguna aktif = LoginController.getPenggunaAktif();
        if (aktif != null && aktif.getIdPengguna() == idPengguna) {
            tampilkanError("Pengguna yang sedang login tidak dapat dihapus.");
            return false;
        }
        // TODO: delegasikan ke penggunaDao.hapus(idPengguna)
        tampilkanError("PenggunaDao belum tersedia dari tim DAO, data belum dihapus dari database.");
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
            JOptionPane.showMessageDialog(view, pesan, "Validasi Pengguna", JOptionPane.ERROR_MESSAGE);
        }
    }
}