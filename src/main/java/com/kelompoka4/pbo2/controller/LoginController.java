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
import com.kelompoka4.pbo2.service.AutentikasiService;
import com.kelompoka4.pbo2.service.LoginGagalException;
import com.kelompoka4.pbo2.service.PembayaranService;
import com.kelompoka4.pbo2.service.PesananService;
import com.kelompoka4.pbo2.view.LoginFrame;
import com.kelompoka4.pbo2.view.MainFrame;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Locale;

/**
 *
 * @author Akmall
 */
public class LoginController {

    public static final int MAX_GAGAL_LOGIN = 3;

    private final LoginFrame loginFrame;
    private final AutentikasiService autentikasiService;
    private int jumlahGagalLogin = 0;
    private static Pengguna penggunaAktif;
    private static String namaUserAktif;
    private static Role roleAktif;

    public LoginController(LoginFrame loginFrame) {
        this(loginFrame, new AutentikasiService(new PenggunaDaoJdbc()));
    }

    public LoginController(LoginFrame loginFrame, PenggunaDao penggunaDao) {
        this(loginFrame, new AutentikasiService(penggunaDao));
    }

    public LoginController(LoginFrame loginFrame, AutentikasiService autentikasiService) {
        this.loginFrame = loginFrame;
        this.autentikasiService = autentikasiService;
        bersihkanSesi();
        initListeners();
    }

    private void initListeners() {
        loginFrame.getBtnLogin().addActionListener(e -> prosesLogin());
    }

    public void prosesLogin() {
        String username = loginFrame.getTxtUsername().getText().trim();
        char[] passwordChars = loginFrame.getTxtPassword().getPassword();
        Pengguna pengguna = null;

        try {
            if (username.isEmpty() || passwordChars.length == 0) {
                loginFrame.tampilkanPesanStatus("Username dan password wajib diisi.");
                return;
            }

            pengguna = autentikasiService.login(username, passwordChars);
            jumlahGagalLogin = 0;
            loginFrame.tampilkanPesanStatus("");
        } catch (LoginGagalException ex) {
            jumlahGagalLogin++;
            if (jumlahGagalLogin >= MAX_GAGAL_LOGIN) {
                loginFrame.tampilkanError(
                        "Batas maksimal gagal login (" + MAX_GAGAL_LOGIN
                        + " kali) tercapai. Aplikasi akan ditutup.");
                tutupAplikasi();
                return;
            }
            int sisa = MAX_GAGAL_LOGIN - jumlahGagalLogin;
            loginFrame.tampilkanPesanStatus(
                    ex.getMessage() + " Sisa percobaan: " + sisa + ".");
            loginFrame.kosongkanPassword();
            return;
        } catch (DataAksesException ex) {
            String pesan = ex.getMessage();
            if (ex.getCause() != null && ex.getCause().getMessage() != null) {
                pesan += "\n\nDetail: " + ex.getCause().getMessage();
            }
            loginFrame.tampilkanError(pesan);
            return;
        } finally {
            if (passwordChars != null) {
                Arrays.fill(passwordChars, '\0');
            }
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

    protected void tutupAplikasi() {
        loginFrame.dispose();
        System.exit(0);
    }

    public int getJumlahGagalLogin() {
        return jumlahGagalLogin;
    }

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null) {
            throw new IllegalArgumentException("Password tidak boleh null.");
        }
        char[] chars = plainPassword.toCharArray();
        try {
            return AutentikasiService.hash(chars);
        } finally {
            Arrays.fill(chars, '\0');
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