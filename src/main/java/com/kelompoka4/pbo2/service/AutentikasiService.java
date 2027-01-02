package com.kelompoka4.pbo2.service;

import com.kelompoka4.pbo2.dao.PenggunaDao;
import com.kelompoka4.pbo2.model.Pengguna;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Objects;

/**
 * Memeriksa username dan kata sandi. Kata sandi tidak pernah disimpan atau dibandingkan
 * dalam bentuk asli, melainkan sebagai hash SHA-256.
 * Catatan: aplikasi sungguhan sebaiknya memakai hash lambat bergaram seperti bcrypt atau Argon2.
 */
public class AutentikasiService {

    private final PenggunaDao dao;

    public AutentikasiService(PenggunaDao dao) {
        this.dao = Objects.requireNonNull(dao, "PenggunaDao tidak boleh null.");
    }

    public Pengguna login(String username, char[] kataSandi) throws LoginGagalException {
        if (username == null || username.isBlank() || kataSandi == null || kataSandi.length == 0) {
            throw new LoginGagalException("Username dan kata sandi wajib diisi.");
        }
        Pengguna ditemukan = dao.cariDenganHash(username.trim(), hash(kataSandi))
                // Pesan sengaja tidak menyebutkan bagian mana yang salah
                .orElseThrow(() -> new LoginGagalException("Username atau kata sandi salah."));
        // Salin objek Pengguna tanpa membawa hash kata sandi ke sesi aplikasi
        return new Pengguna(
                ditemukan.getIdPengguna(),
                ditemukan.getNamaLengkap(),
                ditemukan.getUsername(),
                "",
                ditemukan.getRole()
        );
    }

    /**
     * Hash SHA-256 dalam bentuk 64 karakter heksadesimal lowercase,
     * sama dengan SHA2(teks, 256) di MySQL.
     */
    public static String hash(char[] kataSandi) {
        if (kataSandi == null) {
            throw new IllegalArgumentException("Kata sandi tidak boleh null.");
        }
        ByteBuffer buffer = StandardCharsets.UTF_8.encode(CharBuffer.wrap(kataSandi));
        byte[] data = new byte[buffer.remaining()];
        buffer.get(data);
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(sha256.digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia.", e);
        } finally {
            Arrays.fill(data, (byte) 0); // hapus salinan kata sandi dari memori
            if (buffer.hasArray()) {
                Arrays.fill(buffer.array(), (byte) 0);
            }
        }
    }
}
