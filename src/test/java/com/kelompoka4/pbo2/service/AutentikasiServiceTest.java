package com.kelompoka4.pbo2.service;

import com.kelompoka4.pbo2.controller.LoginController;
import com.kelompoka4.pbo2.dao.PenggunaDao;
import com.kelompoka4.pbo2.model.Pengguna;
import com.kelompoka4.pbo2.model.Role;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AutentikasiServiceTest {

    private AutentikasiService service;
    private Pengguna admin;

    @BeforeEach
    void setUp() {
        String hash = AutentikasiService.hashPassword("admin123");
        admin = new Pengguna(1, "Administrator", "admin", hash, Role.ADMIN);
        PenggunaDao stubDao = new PenggunaDaoStub(admin);
        service = new AutentikasiService(stubDao);
    }

    @Test
    void autentikasiBerhasilDenganKredensialBenar() {
        char[] password = "admin123".toCharArray();
        Optional<Pengguna> hasil = service.autentikasi("admin", password);

        assertTrue(hasil.isPresent());
        assertEquals("admin", hasil.get().getUsername());
        assertEquals(Role.ADMIN, hasil.get().getRole());
        assertEquals("", hasil.get().getPassword());
        assertFalse(admin.getPassword().isEmpty());
    }

    @Test
    void autentikasiGagalDenganPasswordSalahAtauKosong() {
        assertTrue(service.autentikasi("admin", "salah".toCharArray()).isEmpty());
        assertTrue(service.autentikasi("admin", new char[0]).isEmpty());
        assertTrue(service.autentikasi("", "admin123".toCharArray()).isEmpty());
        assertTrue(service.autentikasi("tidakada", "admin123".toCharArray()).isEmpty());
    }

    @Test
    void hashDanVerifikasiKompatibelDenganLoginController() {
        String hash = LoginController.hashPassword("kasir123");
        assertEquals(AutentikasiService.hashPassword("kasir123"), hash);
        assertTrue(LoginController.verifikasiPassword("kasir123", hash));
        assertFalse(LoginController.verifikasiPassword("salah", hash));
    }

    private static class PenggunaDaoStub implements PenggunaDao {

        private final Pengguna user;

        PenggunaDaoStub(Pengguna user) {
            this.user = user;
        }

        @Override
        public List<Pengguna> cariSemua() {
            return Collections.singletonList(user);
        }

        @Override
        public Optional<Pengguna> cariBerdasarkanId(int idPengguna) {
            return user.getIdPengguna() == idPengguna ? Optional.of(user) : Optional.empty();
        }

        @Override
        public Optional<Pengguna> cariBerdasarkanUsername(String username) {
            if (username != null && user.getUsername().equalsIgnoreCase(username.trim())) {
                return Optional.of(user);
            }
            return Optional.empty();
        }

        @Override
        public Optional<Pengguna> cariDenganHash(String username, String hash) {
            if (username != null && hash != null
                    && user.getUsername().equalsIgnoreCase(username.trim())
                    && hash.equals(user.getPassword())) {
                return Optional.of(user);
            }
            return Optional.empty();
        }

        @Override
        public Pengguna simpan(Pengguna pengguna) {
            return pengguna;
        }

        @Override
        public boolean ubah(Pengguna pengguna) {
            return false;
        }

        @Override
        public boolean hapus(int idPengguna) {
            return false;
        }
    }
}
