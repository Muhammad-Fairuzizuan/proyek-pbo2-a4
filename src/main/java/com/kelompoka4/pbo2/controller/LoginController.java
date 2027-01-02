/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kelompoka4.pbo2.controller;

import com.kelompoka4.pbo2.dao.DataAksesException;
import com.kelompoka4.pbo2.dao.KategoriDao;
import com.kelompoka4.pbo2.dao.LaporanDao;
import com.kelompoka4.pbo2.dao.MenuDao;
import com.kelompoka4.pbo2.dao.PembayaranDao;
import com.kelompoka4.pbo2.dao.PenggunaDao;
import com.kelompoka4.pbo2.dao.PesananDao;
import com.kelompoka4.pbo2.dao.jdbc.KategoriDaoJdbc;
import com.kelompoka4.pbo2.dao.jdbc.LaporanDaoJdbc;
import com.kelompoka4.pbo2.dao.jdbc.MenuDaoJdbc;
import com.kelompoka4.pbo2.dao.jdbc.PembayaranDaoJdbc;
import com.kelompoka4.pbo2.dao.jdbc.PenggunaDaoJdbc;
import com.kelompoka4.pbo2.dao.jdbc.PesananDaoJdbc;
import com.kelompoka4.pbo2.model.Pengguna;
import com.kelompoka4.pbo2.model.Role;
import com.kelompoka4.pbo2.service.PembayaranService;
import com.kelompoka4.pbo2.service.PesananService;
import com.kelompoka4.pbo2.view.LoginFrame;
import com.kelompoka4.pbo2.view.MainFrame;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/**
 *
 * @author Akmall
 */
public class LoginController {

    private final LoginFrame loginFrame;
    private final PenggunaDao penggunaDao;
    private static Pengguna penggunaAktif;
    private static String namaUserAktif;
    private static Role roleAktif;

    public LoginController(LoginFrame loginFrame) {
        this(loginFrame, new PenggunaDaoJdbc());
    }

    public LoginController(LoginFrame loginFrame, PenggunaDao penggunaDao) {
        this.loginFrame = loginFrame;
        this.penggunaDao = penggunaDao;
        bersihkanSesi();
        initListeners();
    }

    private void initListeners() {
        loginFrame.getBtnLogin().addActionListener(e -> prosesLogin());
    }

    public void prosesLogin() {
        String username = loginFrame.getTxtUsername().getText().trim();
        char[] passwordChars = loginFrame.getTxtPassword().getPassword();
        String plainPassword = new String(passwordChars);
        Arrays.fill(passwordChars, '\0');

        if (username.isEmpty() || plainPassword.isEmpty()) {
            loginFrame.tampilkanError("Username dan password wajib diisi.");
            return;
        }

        Pengguna pengguna;
        try {
            Optional<Pengguna> hasil = penggunaDao.cariBerdasarkanUsername(username);
            if (hasil.isEmpty() || !verifikasiPassword(plainPassword, hasil.get().getPassword())) {
                loginFrame.tampilkanError("Username atau password salah.");
                return;
            }
            pengguna = hasil.get();
        } catch (DataAksesException ex) {
            String pesan = ex.getMessage();
            if (ex.getCause() != null && ex.getCause().getMessage() != null) {
                pesan += "\n\nDetail: " + ex.getCause().getMessage();
            }
            loginFrame.tampilkanError(pesan);
            return;
        }

        penggunaAktif = pengguna;
        namaUserAktif = pengguna.getNamaLengkap();
        roleAktif = pengguna.getRole();

        loginFrame.tampilkanPesan(
                "Login berhasil sebagai " + namaUserAktif + " (" + roleAktif.name() + ").");

        KategoriDao kategoriDao = new KategoriDaoJdbc();
        MenuDao menuDao = new MenuDaoJdbc();
        PesananDao pesananDao = new PesananDaoJdbc();
        PembayaranDao pembayaranDao = new PembayaranDaoJdbc();
        LaporanDao laporanDao = new LaporanDaoJdbc();

        PesananService pesananService = new PesananService(pesananDao, menuDao);
        PembayaranService pembayaranService = new PembayaranService(pembayaranDao, pesananDao);

        MainFrame mainFrame = new MainFrame();
        KategoriController kategoriController =
                new KategoriController(mainFrame.getKategoriPanel(), kategoriDao);
        MenuController menuController =
                new MenuController(mainFrame.getMenuPanel(), menuDao, kategoriDao);
        TransaksiController transaksiController =
                new TransaksiController(
                        mainFrame.getTransaksiPanel(),
                        menuDao,
                        pesananService,
                        pembayaranService
                );
        LaporanController laporanController =
                new LaporanController(mainFrame.getLaporanPanel(), laporanDao);
        new PenggunaController(mainFrame.getPenggunaPanel());
        new PengeluaranController(mainFrame.getPengeluaranPanel(), laporanDao);

        // Pasang semua hook SEBELUM setInfoPengguna(...) agar halaman awal langsung memuat data
        mainFrame.setOnKategoriOpened(kategoriController::muatData);
        mainFrame.setOnMenuOpened(() -> {
            menuController.muatKategoriCombo();
            menuController.muatData();
        });
        mainFrame.setOnTransaksiOpened(transaksiController::muatDaftarMenu);
        mainFrame.setOnLaporanOpened(laporanController::tampilkanLaporan);

        mainFrame.setInfoPengguna(namaUserAktif, roleAktif);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
        loginFrame.dispose();
    }

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null) {
            throw new IllegalArgumentException("Password tidak boleh null.");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia.", e);
        }
    }

    public static boolean verifikasiPassword(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        byte[] computed = hashPassword(plainPassword).getBytes(StandardCharsets.UTF_8);
        byte[] expected = storedHash.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(computed, expected);
    }

    public static Pengguna getPenggunaAktif() {
        return penggunaAktif;
    }

    public static String getNamaUserAktif() {
        return namaUserAktif;
    }

    public static Role getRoleAktif() {
        return roleAktif;
    }

    public static void bersihkanSesi() {
        penggunaAktif = null;
        namaUserAktif = null;
        roleAktif = null;
    }
}