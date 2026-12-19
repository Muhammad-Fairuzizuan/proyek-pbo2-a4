/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kelompoka4.pbo2.controller;

import com.kelompoka4.pbo2.dao.KategoriDao;
import com.kelompoka4.pbo2.dao.MenuDao;
import com.kelompoka4.pbo2.dao.jdbc.KategoriDaoJdbc;
import com.kelompoka4.pbo2.dao.jdbc.MenuDaoJdbc;
import com.kelompoka4.pbo2.model.Role;
import com.kelompoka4.pbo2.view.LoginFrame;
import com.kelompoka4.pbo2.view.MainFrame;

/**
 *
 * @author Akmall
 */
public class LoginController {
    private final LoginFrame loginFrame;
    private static String namaUserAktif;
    private static Role roleAktif;

    public LoginController(LoginFrame loginFrame) {
        this.loginFrame = loginFrame;
        initListeners();
    }

    private void initListeners() {
        loginFrame.getBtnLogin().addActionListener(e -> prosesLogin());
    }

    public void prosesLogin() {
        String username = loginFrame.getTxtUsername().getText().trim();
        String password = new String(loginFrame.getTxtPassword().getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            loginFrame.tampilkanError("Username dan password wajib diisi.");
            return;
        }

        // TODO: ganti dengan autentikasi DAO pengguna bila model & DAO pengguna sudah dibuat
        namaUserAktif = username;
        roleAktif = Role.ADMIN;

        loginFrame.tampilkanPesan("Login berhasil sebagai " + namaUserAktif + " (" + roleAktif.name() + ").");

        KategoriDao kategoriDao = new KategoriDaoJdbc();
        MenuDao menuDao = new MenuDaoJdbc();

        MainFrame mainFrame = new MainFrame();
        mainFrame.setInfoPengguna(namaUserAktif, roleAktif);
        KategoriController kategoriController = new KategoriController(mainFrame.getKategoriPanel(), kategoriDao);
        MenuController menuController = new MenuController(mainFrame.getMenuPanel(), menuDao, kategoriDao);
        mainFrame.setOnKategoriOpened(kategoriController::muatData);
        mainFrame.setOnMenuOpened(() -> {
            menuController.muatKategoriCombo();
            menuController.muatData();
        });
        new LaporanController(mainFrame.getLaporanPanel());
        new PenggunaController(mainFrame.getPenggunaPanel());
        new PengeluaranController(mainFrame.getPengeluaranPanel());
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
        loginFrame.dispose();
    }

    public static String getNamaUserAktif() {
        return namaUserAktif;
    }

    public static Role getRoleAktif() {
        return roleAktif;
    }
}