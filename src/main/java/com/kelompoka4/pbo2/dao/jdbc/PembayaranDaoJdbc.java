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
        String sql = "INSERT INTO pembayaran (id_pesanan, tanggal_bayar, metode, nominal_diterima, kembalian) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            LocalDateTime waktu = (pembayaran.getTanggalBayar() != null)
                    ? pembayaran.getTanggalBayar()
                    : LocalDateTime.now();
            MetodePembayaran metode = (pembayaran.getMetode() != null)
                    ? pembayaran.getMetode()
                    : MetodePembayaran.TUNAI;

            ps.setInt(1, pembayaran.getPesanan().getIdPesanan());
            ps.setTimestamp(2, Timestamp.valueOf(waktu));
            ps.setString(3, metode.name());
            ps.setDouble(4, pembayaran.getNominalDiterima());
            ps.setDouble(5, pembayaran.getKembalian());
            ps.executeUpdate();

            try (ResultSet rsKey = ps.getGeneratedKeys()) {
                if (rsKey.next()) {
                    pembayaran.setIdPembayaran(rsKey.getInt(1));
                } else {
                    throw new SQLException("Gagal mendapatkan ID pembayaran baru.");
                }
            }

            pembayaran.setTanggalBayar(waktu);
            pembayaran.setMetode(metode);
            return pembayaran;

        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan pembayaran: " + e.getMessage(), e);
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
