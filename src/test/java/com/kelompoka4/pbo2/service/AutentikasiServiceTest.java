package com.kelompoka4.pbo2.service;

import com.kelompoka4.pbo2.dao.PenggunaDao;
import com.kelompoka4.pbo2.model.Pengguna;
import com.kelompoka4.pbo2.model.Role;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AutentikasiServiceTest {

    /** Nilai baku SHA-256 untuk teks "abc" dari standar FIPS 180-2. */
    private static final String HASH_ABC =
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";

    /** Hash SHA-256 untuk "admin123" sesuai data contoh pada database/kakeko.sql. */
    private static final String HASH_ADMIN123 =
            "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9";

    private AutentikasiService service;

    @BeforeEach
    void siapkan() {
        PenggunaDaoStub daoPalsu = new PenggunaDaoStub();
        String hashAdmin = AutentikasiService.hash("admin123".toCharArray());
        daoPalsu.simpan(new Pengguna(1, "Administrator KaKeKo", "admin", hashAdmin, Role.ADMIN));
        service = new AutentikasiService(daoPalsu);
    }

    @Test
    void hashSesuaiStandarSha256() {
        assertEquals(HASH_ABC, AutentikasiService.hash("abc".toCharArray()));
        assertEquals(HASH_ADMIN123, AutentikasiService.hash("admin123".toCharArray()));
    }

    @Test
    void loginBerhasilDenganSpasiDiUsername() throws LoginGagalException {
        Pengguna pengguna = service.login(" admin ", "admin123".toCharArray());

        assertEquals("Administrator KaKeKo", pengguna.getNamaLengkap());
        assertEquals(Role.ADMIN, pengguna.getRole());
        assertEquals("", pengguna.getPassword());
    }

    @Test
    void kataSandiSalahDitolak() {
        LoginGagalException e = assertThrows(LoginGagalException.class,
                () -> service.login("admin", "salah".toCharArray()));
        assertEquals("Username atau kata sandi salah.", e.getMessage());
    }

    @Test
    void usernameTidakDitemukanDitolakDenganPesanUmum() {
        LoginGagalException e = assertThrows(LoginGagalException.class,
                () -> service.login("tidakada", "admin123".toCharArray()));
        assertEquals("Username atau kata sandi salah.", e.getMessage());
    }

    @Test
    void isianKosongDitolak() {
        assertThrows(LoginGagalException.class, () -> service.login("", new char[0]));
        assertThrows(LoginGagalException.class, () -> service.login("   ", "admin123".toCharArray()));
        assertThrows(LoginGagalException.class, () -> service.login("admin", new char[0]));
        assertThrows(LoginGagalException.class, () -> service.login("admin", null));
    }

    private static class PenggunaDaoStub implements PenggunaDao {

        private final Map<Integer, Pengguna> data = new LinkedHashMap<>();
        private int nextId = 1;

        @Override
        public List<Pengguna> cariSemua() {
            return new ArrayList<>(data.values());
        }

        @Override
        public Optional<Pengguna> cariBerdasarkanId(int idPengguna) {
            return Optional.ofNullable(data.get(idPengguna));
        }

        @Override
        public Optional<Pengguna> cariBerdasarkanUsername(String username) {
            if (username == null || username.isBlank()) {
                return Optional.empty();
            }
            String kunci = username.trim();
            for (Pengguna p : data.values()) {
                if (p.getUsername() != null && p.getUsername().equalsIgnoreCase(kunci)) {
                    return Optional.of(p);
                }
            }
            return Optional.empty();
        }

        @Override
        public Optional<Pengguna> cariDenganHash(String username, String hash) {
            if (username == null || username.isBlank() || hash == null || hash.isBlank()) {
                return Optional.empty();
            }
            String kunci = username.trim();
            for (Pengguna p : data.values()) {
                if (p.getUsername() != null
                        && p.getUsername().equalsIgnoreCase(kunci)
                        && hash.equals(p.getPassword())) {
                    return Optional.of(p);
                }
            }
            return Optional.empty();
        }

        @Override
        public Pengguna simpan(Pengguna pengguna) {
            if (pengguna.getIdPengguna() <= 0) {
                pengguna.setIdPengguna(nextId++);
            } else if (pengguna.getIdPengguna() >= nextId) {
                nextId = pengguna.getIdPengguna() + 1;
            }
            data.put(pengguna.getIdPengguna(), pengguna);
            return pengguna;
        }

        @Override
        public boolean ubah(Pengguna pengguna) {
            if (!data.containsKey(pengguna.getIdPengguna())) {
                return false;
            }
            data.put(pengguna.getIdPengguna(), pengguna);
            return true;
        }

        @Override
        public boolean hapus(int idPengguna) {
            return data.remove(idPengguna) != null;
        }
    }
}
