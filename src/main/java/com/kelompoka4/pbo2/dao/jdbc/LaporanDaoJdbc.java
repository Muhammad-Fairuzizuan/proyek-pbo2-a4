package com.kelompoka4.pbo2.dao.jdbc;

import com.kelompoka4.pbo2.config.Database;
import com.kelompoka4.pbo2.dao.DataAksesException;
import com.kelompoka4.pbo2.dao.LaporanDao;
import com.kelompoka4.pbo2.model.ItemLaporanTransaksi;
import com.kelompoka4.pbo2.model.RingkasanPenjualanMenu;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LaporanDaoJdbc implements LaporanDao {

    @Override
    public List<ItemLaporanTransaksi> cariDaftarTransaksi(LocalDate mulai, LocalDate akhir, String status) {
        List<ItemLaporanTransaksi> daftar = new ArrayList<>();
        boolean filterStatus = status != null && !status.isBlank() && !status.equalsIgnoreCase("SEMUA");

        StringBuilder sql = new StringBuilder(
                "SELECT p.id_pesanan, p.tanggal, u.nama_lengkap AS nama_kasir, p.status, "
                + "pb.metode, p.total_bayar, "
                + "COALESCE(pb.nominal_diterima, 0) AS nominal_diterima, "
                + "COALESCE(pb.kembalian, 0) AS kembalian "
                + "FROM pesanan p "
                + "JOIN pengguna u ON p.id_pengguna = u.id_pengguna "
                + "LEFT JOIN pembayaran pb ON p.id_pesanan = pb.id_pesanan "
                + "WHERE DATE(p.tanggal) BETWEEN ? AND ? "
        );

        if (filterStatus) {
            sql.append("AND p.status = ? ");
        }
        sql.append("ORDER BY p.tanggal DESC, p.id_pesanan DESC");

        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            ps.setDate(1, Date.valueOf(mulai));
            ps.setDate(2, Date.valueOf(akhir));
            if (filterStatus) {
                ps.setString(3, status.toUpperCase());
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("tanggal");
                    LocalDateTime tanggal = (ts != null) ? ts.toLocalDateTime() : null;

                    daftar.add(new ItemLaporanTransaksi(
                            rs.getInt("id_pesanan"),
                            tanggal,
                            rs.getString("nama_kasir"),
                            rs.getString("status"),
                            rs.getString("metode"),
                            rs.getDouble("total_bayar"),
                            rs.getDouble("nominal_diterima"),
                            rs.getDouble("kembalian")
                    ));
                }
            }
            return daftar;

        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil daftar transaksi laporan: " + e.getMessage(), e);
        }
    }

    @Override
    public List<RingkasanPenjualanMenu> cariRingkasanPerMenu(LocalDate mulai, LocalDate akhir) {
        List<RingkasanPenjualanMenu> daftar = new ArrayList<>();
        String sql = "SELECT m.id_menu, m.nama_menu, k.nama_kategori, "
                + "SUM(dp.jumlah) AS total_qty, "
                + "SUM(dp.subtotal) AS total_omzet "
                + "FROM detail_pesanan dp "
                + "JOIN pesanan p ON dp.id_pesanan = p.id_pesanan "
                + "JOIN menu m ON dp.id_menu = m.id_menu "
                + "JOIN kategori k ON m.id_kategori = k.id_kategori "
                + "WHERE DATE(p.tanggal) BETWEEN ? AND ? "
                + "AND p.status = 'LUNAS' "
                + "GROUP BY m.id_menu, m.nama_menu, k.nama_kategori "
                + "ORDER BY total_qty DESC, total_omzet DESC";

        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(mulai));
            ps.setDate(2, Date.valueOf(akhir));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new RingkasanPenjualanMenu(
                            rs.getString("nama_menu"),
                            rs.getString("nama_kategori"),
                            rs.getInt("total_qty"),
                            rs.getDouble("total_omzet")
                    ));
                }
            }
            return daftar;

        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil ringkasan penjualan per menu: " + e.getMessage(), e);
        }
    }

    @Override
    public double hitungTotalPengeluaran(LocalDate mulai, LocalDate akhir) {
        String sql = "SELECT COALESCE(SUM(nominal), 0) AS total FROM pengeluaran WHERE tanggal BETWEEN ? AND ?";

        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(mulai));
            ps.setDate(2, Date.valueOf(akhir));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
            return 0.0;

        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghitung total pengeluaran: " + e.getMessage(), e);
        }
    }
}
