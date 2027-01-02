package com.kelompoka4.pbo2.dao.jdbc;

import com.kelompoka4.pbo2.config.Database;
import com.kelompoka4.pbo2.dao.DataAksesException;
import com.kelompoka4.pbo2.dao.PesananDao;
import com.kelompoka4.pbo2.model.DetailPesanan;
import com.kelompoka4.pbo2.model.Menu;
import com.kelompoka4.pbo2.model.Pengguna;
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

public class PesananDaoJdbc implements PesananDao {

    @Override
    public Pesanan simpan(Pesanan pesanan) {
        String sqlHeader = "INSERT INTO pesanan (id_pengguna, tanggal, total_bayar, status) "
                + "VALUES (?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_pesanan (id_pesanan, id_menu, jumlah, harga_satuan, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sqlKurangiStok = "UPDATE menu SET stok = stok - ? WHERE id_menu = ? AND stok >= ?";

        Connection conn = null;
        try {
            conn = Database.buka();
            conn.setAutoCommit(false); // Mulai transaksi JDBC

            LocalDateTime waktu = (pesanan.getTanggal() != null) ? pesanan.getTanggal() : LocalDateTime.now();
            StatusPesanan status = (pesanan.getStatus() != null) ? pesanan.getStatus() : StatusPesanan.DISIMPAN;

            // 1. Simpan header ke tabel pesanan
            try (PreparedStatement psHeader = conn.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS)) {
                psHeader.setInt(1, pesanan.getPengguna().getIdPengguna());
                psHeader.setTimestamp(2, Timestamp.valueOf(waktu));
                psHeader.setDouble(3, pesanan.getTotalBayar());
                psHeader.setString(4, status.name());
                psHeader.executeUpdate();

                try (ResultSet rsKey = psHeader.getGeneratedKeys()) {
                    if (rsKey.next()) {
                        pesanan.setIdPesanan(rsKey.getInt(1));
                    } else {
                        throw new SQLException("Gagal mendapatkan ID pesanan baru.");
                    }
                }
            }

            // 2. Simpan detail & kurangi stok menu dalam 1 Connection yang sama
            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psStok = conn.prepareStatement(sqlKurangiStok)) {

                for (DetailPesanan detail : pesanan.getDaftarDetail()) {
                    int idMenu = detail.getMenu().getIdMenu();
                    int jumlah = detail.getJumlah();

                    psDetail.setInt(1, pesanan.getIdPesanan());
                    psDetail.setInt(2, idMenu);
                    psDetail.setInt(3, jumlah);
                    psDetail.setDouble(4, detail.getHargaSatuan());
                    psDetail.setDouble(5, detail.getSubtotal());
                    psDetail.executeUpdate();

                    try (ResultSet rsDetailKey = psDetail.getGeneratedKeys()) {
                        if (rsDetailKey.next()) {
                            detail.setIdDetail(rsDetailKey.getInt(1));
                        }
                    }

                    // 3. Kurangi stok secara atomik
                    psStok.setInt(1, jumlah);
                    psStok.setInt(2, idMenu);
                    psStok.setInt(3, jumlah);
                    if (psStok.executeUpdate() == 0) {
                        throw new SQLException("Stok menu tidak mencukupi untuk ID menu: " + idMenu);
                    }
                }
            }

            conn.commit(); // Commit jika header, semua detail, dan pengurangan stok berhasil
            pesanan.setTanggal(waktu);
            pesanan.setStatus(status);
            return pesanan;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback jika ada error atau stok kurang
                } catch (SQLException rollbackEx) {
                    throw new DataAksesException("Gagal melakukan rollback transaksi pesanan.", rollbackEx);
                }
            }
            throw new DataAksesException("Gagal menyimpan pesanan: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    @Override
    public List<Pesanan> cariSemua() {
        List<Pesanan> daftar = new ArrayList<>();
        String sql = "SELECT p.id_pesanan, p.id_pengguna, u.nama_lengkap, p.tanggal, p.total_bayar, p.status "
                + "FROM pesanan p "
                + "JOIN pengguna u ON p.id_pengguna = u.id_pengguna "
                + "ORDER BY p.tanggal DESC, p.id_pesanan DESC";

        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Pesanan pesanan = petakanPesanan(rs);
                pesanan.setDaftarDetail(cariDetailBerdasarkanPesananId(conn, pesanan.getIdPesanan()));
                daftar.add(pesanan);
            }
            return daftar;

        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil daftar pesanan: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Pesanan> cariBerdasarkanId(int idPesanan) {
        String sql = "SELECT p.id_pesanan, p.id_pengguna, u.nama_lengkap, p.tanggal, p.total_bayar, p.status "
                + "FROM pesanan p "
                + "JOIN pengguna u ON p.id_pengguna = u.id_pengguna "
                + "WHERE p.id_pesanan = ?";

        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPesanan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pesanan pesanan = petakanPesanan(rs);
                    pesanan.setDaftarDetail(cariDetailBerdasarkanPesananId(conn, pesanan.getIdPesanan()));
                    return Optional.of(pesanan);
                }
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari pesanan ID " + idPesanan + ": " + e.getMessage(), e);
        }
    }

    @Override
    public boolean ubah(Pesanan pesanan) {
        String sql = "UPDATE pesanan SET id_pengguna = ?, tanggal = ?, total_bayar = ?, status = ? "
                + "WHERE id_pesanan = ?";

        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, pesanan.getPengguna().getIdPengguna());
            ps.setTimestamp(2, Timestamp.valueOf(pesanan.getTanggal()));
            ps.setDouble(3, pesanan.getTotalBayar());
            ps.setString(4, pesanan.getStatus().name());
            ps.setInt(5, pesanan.getIdPesanan());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengubah pesanan: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean hapus(int idPesanan) {
        String sql = "DELETE FROM pesanan WHERE id_pesanan = ?";

        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPesanan);
            // detail_pesanan ikut terhapus otomatis karena ON DELETE CASCADE di kakeko.sql
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus pesanan: " + e.getMessage(), e);
        }
    }

    private Pesanan petakanPesanan(ResultSet rs) throws SQLException {
        Pengguna pengguna = new Pengguna();
        pengguna.setIdPengguna(rs.getInt("id_pengguna"));
        pengguna.setNamaLengkap(rs.getString("nama_lengkap"));

        Timestamp ts = rs.getTimestamp("tanggal");
        LocalDateTime tanggal = (ts != null) ? ts.toLocalDateTime() : null;

        return new Pesanan(
                rs.getInt("id_pesanan"),
                pengguna,
                tanggal,
                rs.getDouble("total_bayar"),
                StatusPesanan.valueOf(rs.getString("status"))
        );
    }

    private List<DetailPesanan> cariDetailBerdasarkanPesananId(Connection conn, int idPesanan) throws SQLException {
        List<DetailPesanan> daftarDetail = new ArrayList<>();
        String sql = "SELECT dp.id_detail, dp.id_menu, m.nama_menu, m.harga, m.stok, m.aktif, "
                + "dp.jumlah, dp.harga_satuan, dp.subtotal "
                + "FROM detail_pesanan dp "
                + "JOIN menu m ON dp.id_menu = m.id_menu "
                + "WHERE dp.id_pesanan = ? "
                + "ORDER BY dp.id_detail ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPesanan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Menu menu = new Menu();
                    menu.setIdMenu(rs.getInt("id_menu"));
                    menu.setNamaMenu(rs.getString("nama_menu"));
                    menu.setHarga(rs.getDouble("harga"));
                    menu.setStok(rs.getInt("stok"));
                    menu.setAktif(rs.getBoolean("aktif"));

                    DetailPesanan detail = new DetailPesanan(
                            rs.getInt("id_detail"),
                            menu,
                            rs.getInt("jumlah"),
                            rs.getDouble("harga_satuan"),
                            rs.getDouble("subtotal")
                    );
                    daftarDetail.add(detail);
                }
            }
        }
        return daftarDetail;
    }
}
