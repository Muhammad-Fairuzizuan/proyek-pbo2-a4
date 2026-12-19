package com.kelompoka4.pbo2.dao.jdbc;
 //Author @Fachri Albar
import com.kelompoka4.pbo2.config.Database;
import com.kelompoka4.pbo2.dao.DataAksesException;
import com.kelompoka4.pbo2.dao.KategoriDao;
import com.kelompoka4.pbo2.model.kategori;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class KategoriDaoJdbc implements KategoriDao {
    private static final String SQL_CARI_SEMUA =
            "SELECT id_kategori, nama_kategori FROM kategori ORDER BY id_kategori";
    private static final String SQL_CARI_ID =
            "SELECT id_kategori, nama_kategori FROM kategori WHERE id_kategori = ?";
    private static final String SQL_CARI =
            "SELECT id_kategori, nama_kategori FROM kategori WHERE LOWER(nama_kategori) LIKE LOWER(?) ORDER BY id_kategori";
    private static final String SQL_CARI_NAMA =
            "SELECT id_kategori, nama_kategori FROM kategori WHERE LOWER(TRIM(nama_kategori)) = LOWER(TRIM(?)) LIMIT 1";
    private static final String SQL_SIMPAN =
            "INSERT INTO kategori (nama_kategori) VALUES (?)";
    private static final String SQL_UBAH =
            "UPDATE kategori SET nama_kategori = ? WHERE id_kategori = ?";
    private static final String SQL_HAPUS =
            "DELETE FROM kategori WHERE id_kategori = ?";

    @Override
    public List<kategori> cariSemua() {
        List<kategori> daftar = new ArrayList<>();
        try (Connection conn = Database.buka();
                PreparedStatement ps = conn.prepareStatement(SQL_CARI_SEMUA);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(petakanBaris(rs));
            }
            return daftar;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil daftar kategori", e);
        }
    }

    @Override
    public Optional<kategori> cariBerdasarkanId(int idKategori) {
        try (Connection conn = Database.buka();
                PreparedStatement ps = conn.prepareStatement(SQL_CARI_ID)) {
            ps.setInt(1, idKategori);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(petakanBaris(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari kategori id=" + idKategori, e);
        }
    }

    @Override
    public List<kategori> cari(String kataKunci) {
        List<kategori> daftar = new ArrayList<>();
        String pola = "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";
        try (Connection conn = Database.buka();
                PreparedStatement ps = conn.prepareStatement(SQL_CARI)) {
            ps.setString(1, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(petakanBaris(rs));
                }
            }
            return daftar;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari kategori kataKunci=" + kataKunci, e);
        }
    }

    @Override
    public Optional<kategori> cariBerdasarkanNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            return Optional.empty();
        }
        try (Connection conn = Database.buka();
                PreparedStatement ps = conn.prepareStatement(SQL_CARI_NAMA)) {
            ps.setString(1, nama.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(petakanBaris(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari kategori nama=" + nama, e);
        }
    }

    @Override
    public kategori simpan(kategori item) {
        try (Connection conn = Database.buka();
                PreparedStatement ps = conn.prepareStatement(
                        SQL_SIMPAN, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, item.getNamaKategori());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    item.setIdKategori(keys.getInt(1));
                }
            }
            return item;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan kategori", e);
        }
    }

    @Override
    public boolean ubah(kategori item) {
        try (Connection conn = Database.buka();
                PreparedStatement ps = conn.prepareStatement(SQL_UBAH)) {
            ps.setString(1, item.getNamaKategori());
            ps.setInt(2, item.getIdKategori());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengubah kategori", e);
        }
    }

    @Override
    public boolean hapus(int idKategori) {
        try (Connection conn = Database.buka();
                PreparedStatement ps = conn.prepareStatement(SQL_HAPUS)) {
            ps.setInt(1, idKategori);
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DataAksesException("Kategori tidak dapat dihapus karena masih dipakai oleh data menu.", e);
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus kategori id=" + idKategori, e);
        }
    }

    private kategori petakanBaris(ResultSet rs) throws SQLException {
        kategori item = new kategori();
        item.setIdKategori(rs.getInt("id_kategori"));
        item.setNamaKategori(rs.getString("nama_kategori"));
        return item;
    }
}
