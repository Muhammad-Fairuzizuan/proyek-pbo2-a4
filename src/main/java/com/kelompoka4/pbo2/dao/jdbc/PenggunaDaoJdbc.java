package com.kelompoka4.pbo2.dao.jdbc;

import com.kelompoka4.pbo2.config.Database;
import com.kelompoka4.pbo2.dao.DataAksesException;
import com.kelompoka4.pbo2.dao.PenggunaDao;
import com.kelompoka4.pbo2.model.Pengguna;
import com.kelompoka4.pbo2.model.Role;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PenggunaDaoJdbc implements PenggunaDao {

    private static final String SQL_CARI_SEMUA =
            "SELECT id_pengguna, nama_lengkap, username, password, role "
            + "FROM pengguna ORDER BY id_pengguna";
    private static final String SQL_CARI_ID =
            "SELECT id_pengguna, nama_lengkap, username, password, role "
            + "FROM pengguna WHERE id_pengguna = ?";
    private static final String SQL_CARI_USERNAME =
            "SELECT id_pengguna, nama_lengkap, username, password, role "
            + "FROM pengguna WHERE LOWER(TRIM(username)) = LOWER(TRIM(?)) LIMIT 1";
    private static final String SQL_CARI_DENGAN_HASH =
            "SELECT id_pengguna, nama_lengkap, username, password, role "
            + "FROM pengguna WHERE LOWER(TRIM(username)) = LOWER(TRIM(?)) AND password = ? LIMIT 1";
    private static final String SQL_SIMPAN =
            "INSERT INTO pengguna (nama_lengkap, username, password, role) VALUES (?, ?, ?, ?)";
    private static final String SQL_UBAH =
            "UPDATE pengguna SET nama_lengkap = ?, username = ?, password = ?, role = ? WHERE id_pengguna = ?";
    private static final String SQL_HAPUS =
            "DELETE FROM pengguna WHERE id_pengguna = ?";

    @Override
    public List<Pengguna> cariSemua() {
        List<Pengguna> daftar = new ArrayList<>();
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(SQL_CARI_SEMUA);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(petakanBaris(rs));
            }
            return daftar;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil daftar pengguna", e);
        }
    }

    @Override
    public Optional<Pengguna> cariBerdasarkanId(int idPengguna) {
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(SQL_CARI_ID)) {
            ps.setInt(1, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(petakanBaris(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari pengguna id=" + idPengguna, e);
        }
    }

    @Override
    public Optional<Pengguna> cariBerdasarkanUsername(String username) {
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(SQL_CARI_USERNAME)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(petakanBaris(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari pengguna berdasarkan username", e);
        }
    }

    @Override
    public Optional<Pengguna> cariDenganHash(String username, String hash) {
        if (username == null || username.isBlank() || hash == null || hash.isBlank()) {
            return Optional.empty();
        }
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(SQL_CARI_DENGAN_HASH)) {
            ps.setString(1, username.trim());
            ps.setString(2, hash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(petakanBaris(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari pengguna berdasarkan username dan hash", e);
        }
    }

    @Override
    public Pengguna simpan(Pengguna pengguna) {
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(SQL_SIMPAN, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pengguna.getNamaLengkap());
            ps.setString(2, pengguna.getUsername());
            ps.setString(3, pengguna.getPassword());
            ps.setString(4, pengguna.getRole().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    pengguna.setIdPengguna(keys.getInt(1));
                }
            }
            return pengguna;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataAksesException("Username '" + pengguna.getUsername() + "' sudah terdaftar.", e);
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan pengguna", e);
        }
    }

    @Override
    public boolean ubah(Pengguna pengguna) {
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(SQL_UBAH)) {
            ps.setString(1, pengguna.getNamaLengkap());
            ps.setString(2, pengguna.getUsername());
            ps.setString(3, pengguna.getPassword());
            ps.setString(4, pengguna.getRole().name());
            ps.setInt(5, pengguna.getIdPengguna());
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataAksesException("Username '" + pengguna.getUsername() + "' sudah digunakan pengguna lain.", e);
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengubah pengguna", e);
        }
    }

    @Override
    public boolean hapus(int idPengguna) {
        try (Connection conn = Database.buka();
             PreparedStatement ps = conn.prepareStatement(SQL_HAPUS)) {
            ps.setInt(1, idPengguna);
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataAksesException("Pengguna tidak dapat dihapus karena masih memiliki riwayat transaksi.", e);
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus pengguna id=" + idPengguna, e);
        }
    }

    private Pengguna petakanBaris(ResultSet rs) throws SQLException {
        return new Pengguna(
                rs.getInt("id_pengguna"),
                rs.getString("nama_lengkap"),
                rs.getString("username"),
                rs.getString("password"),
                Role.valueOf(rs.getString("role"))
        );
    }
}
