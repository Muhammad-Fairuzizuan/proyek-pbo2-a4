package com.kelompoka4.pbo2.model;

import java.time.LocalDateTime;

public class ItemLaporanTransaksi {

    private int idPesanan;
    private LocalDateTime tanggal;
    private String namaKasir;
    private String status;
    private String metode;
    private double totalBayar;
    private double nominalDiterima;
    private double kembalian;

    public ItemLaporanTransaksi() {
    }

    public ItemLaporanTransaksi(int idPesanan, LocalDateTime tanggal, String namaKasir,
            String status, String metode, double totalBayar,
            double nominalDiterima, double kembalian) {
        this.idPesanan = idPesanan;
        this.tanggal = tanggal;
        this.namaKasir = namaKasir;
        this.status = status;
        this.metode = metode;
        this.totalBayar = totalBayar;
        this.nominalDiterima = nominalDiterima;
        this.kembalian = kembalian;
    }

    public int getIdPesanan() {
        return idPesanan;
    }

    public void setIdPesanan(int idPesanan) {
        this.idPesanan = idPesanan;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        this.tanggal = tanggal;
    }

    public String getNamaKasir() {
        return namaKasir;
    }

    public void setNamaKasir(String namaKasir) {
        this.namaKasir = namaKasir;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMetode() {
        return metode;
    }

    public void setMetode(String metode) {
        this.metode = metode;
    }

    public double getTotalBayar() {
        return totalBayar;
    }

    public void setTotalBayar(double totalBayar) {
        this.totalBayar = totalBayar;
    }

    public double getNominalDiterima() {
        return nominalDiterima;
    }

    public void setNominalDiterima(double nominalDiterima) {
        this.nominalDiterima = nominalDiterima;
    }

    public double getKembalian() {
        return kembalian;
    }

    public void setKembalian(double kembalian) {
        this.kembalian = kembalian;
    }
}
