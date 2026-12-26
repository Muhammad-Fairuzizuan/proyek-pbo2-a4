package com.kelompoka4.pbo2.model;

public class RingkasanPenjualanMenu {

    private String namaMenu;
    private String namaKategori;
    private int totalQty;
    private double totalOmzet;

    public RingkasanPenjualanMenu() {
    }

    public RingkasanPenjualanMenu(String namaMenu, String namaKategori,
            int totalQty, double totalOmzet) {
        this.namaMenu = namaMenu;
        this.namaKategori = namaKategori;
        this.totalQty = totalQty;
        this.totalOmzet = totalOmzet;
    }

    public String getNamaMenu() {
        return namaMenu;
    }

    public void setNamaMenu(String namaMenu) {
        this.namaMenu = namaMenu;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public int getTotalQty() {
        return totalQty;
    }

    public void setTotalQty(int totalQty) {
        this.totalQty = totalQty;
    }

    public double getTotalOmzet() {
        return totalOmzet;
    }

    public void setTotalOmzet(double totalOmzet) {
        this.totalOmzet = totalOmzet;
    }
}
