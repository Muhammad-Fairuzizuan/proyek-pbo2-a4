package com.kelompoka4.pbo2.dao.jdbc;

import com.kelompoka4.pbo2.config.Database;
import com.kelompoka4.pbo2.dao.DataAksesException;
import com.kelompoka4.pbo2.dao.PembayaranDao;
import com.kelompoka4.pbo2.model.MetodePembayaran;
import com.kelompoka4.pbo2.model.Pembayaran;
import com.kelompoka4.pbo2.model.Pesanan;
import com.kelompoka4.pbo2.model.StatusPesanan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PembayaranDaoJdbc implements PembayaranDao {

    @Override
    public Pembayaran simpan(Pembayaran pembayaran) {
        String sqlBayar = "INSERT INTO pembayaran (id_pesanan, tanggal_bayar, metode, nominal_diterima, kembalian) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sqlUpdateStatus = "UPDATE pesanan SET status = ? WHERE id_pesanan = ?";

        Connection conn = null;
        try {
            conn = Database.buka();
            conn.setAutoCommit(false); // Mulai transaksi JDBC

            LocalDateTime waktu = (pembayaran.getTanggalBayar() != null)
                    ? pembayaran.getTanggalBayar()
                    : LocalDateTime.now();
            MetodePembayaran metode = (pembayaran.getMetode() != null)
                    ? pembayaran.getMetode()
                    : MetodePembayaran.TUNAI;
            int idPesanan = pembayaran.getPesanan().getIdPesanan();

            // 1. Simpan pembayaran
            try (PreparedStatement psBayar = conn.prepareStatement(sqlBayar, Statement.RETURN_GENERATED_KEYS)) {
                psBayar.setInt(1, idPesanan);
                psBayar.setTimestamp(2, Timestamp.valueOf(waktu));
                psBayar.setString(3, metode.name());
                psBayar.setDouble(4, pembayaran.getNominalDiterima());
                psBayar.setDouble(5, pembayaran.getKembalian());
                psBayar.executeUpdate();

                try (ResultSet rsKey = psBayar.getGeneratedKeys()) {
                    if (rsKey.next()) {
                        pembayaran.setIdPembayaran(rsKey.getInt(1));
                    } else {
                        throw new SQLException("Gagal mendapatkan ID pembayaran baru.");
                    }
                }
            }

            // 2. Ubah status pesanan jadi LUNAS dalam 1 Connection yang sama
            try (PreparedStatement psStatus = conn.prepareStatement(sqlUpdateStatus)) {
                psStatus.setString(1, StatusPesanan.LUNAS.name());
                psStatus.setInt(2, idPesanan);
                if (psStatus.executeUpdate() == 0) {
                    throw new SQLException("Pesanan tidak ditemukan untuk ID: " + idPesanan);
                }
            }

            conn.commit();
            pembayaran.setTanggalBayar(waktu);
            pembayaran.setMetode(metode);
            pembayaran.getPesanan().setStatus(StatusPesanan.LUNAS);
            return pembayaran;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw new DataAksesException("Gagal menyimpan pembayaran: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
                try {
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    @Override
    public List<Pembayaran> cariSemua() {
        List<Pembayaran> daftar = new ArrayList<>();
        String sql = "SELECT pb.id_pembayaran, pb.id_pesanan, pb.tanggal_bayar, pb.metode, "
                + "pb.nominal_diterima, pb.kembalian, "
                + "p.tanggal AS tanggal_pesanan, p.total_bayar, p.status "
                + "FROM pembayaran pb "
                + "JOIN pesanan p ON pb.id_pesanan = p.id_pesanan "
                + "ORDER BY pb.tanggal_bayar DESC, pb.id_pembayaran DESC";

        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(petakanPembayaran(rs));
            }
            return daftar;

        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil daftar pembayaran: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Pembayaran> cariBerdasarkanPesananId(int idPesanan) {
        String sql = "SELECT pb.id_pembayaran, pb.id_pesanan, pb.tanggal_bayar, pb.metode, "
                + "pb.nominal_diterima, pb.kembalian, "
                + "p.tanggal AS tanggal_pesanan, p.total_bayar, p.status "
                + "FROM pembayaran pb "
                + "JOIN pesanan p ON pb.id_pesanan = p.id_pesanan "
                + "WHERE pb.id_pesanan = ?";

        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPesanan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(petakanPembayaran(rs));
                }
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari pembayaran untuk pesanan ID "
                    + idPesanan + ": " + e.getMessage(), e);
        }
    }

    private Pembayaran petakanPembayaran(ResultSet rs) throws SQLException {
        Pesanan pesanan = new Pesanan();
        pesanan.setIdPesanan(rs.getInt("id_pesanan"));
        Timestamp tsPesanan = rs.getTimestamp("tanggal_pesanan");
        if (tsPesanan != null) {
            pesanan.setTanggal(tsPesanan.toLocalDateTime());
        }
        pesanan.setTotalBayar(rs.getDouble("total_bayar"));
        pesanan.setStatus(StatusPesanan.valueOf(rs.getString("status")));

        Timestamp tsBayar = rs.getTimestamp("tanggal_bayar");
        LocalDateTime tanggalBayar = (tsBayar != null) ? tsBayar.toLocalDateTime() : null;

        return new Pembayaran(
                rs.getInt("id_pembayaran"),
                pesanan,
                tanggalBayar,
                MetodePembayaran.valueOf(rs.getString("metode")),
                rs.getDouble("nominal_diterima"),
                rs.getDouble("kembalian")
        );
    }
}
