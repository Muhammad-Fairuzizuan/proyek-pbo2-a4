package com.kelompoka4.pbo2.service;

import com.kelompoka4.pbo2.dao.PenggunaDao;
import com.kelompoka4.pbo2.dao.jdbc.PenggunaDaoJdbc;
import com.kelompoka4.pbo2.model.Pengguna;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/**
 * Layanan autentikasi pengguna dengan hashing SHA-256 dan verifikasi constant-time.
 */
public class AutentikasiService {

    private final PenggunaDao penggunaDao;

    public AutentikasiService() {
        this(new PenggunaDaoJdbc());
    }

    public AutentikasiService(PenggunaDao penggunaDao) {
        this.penggunaDao = penggunaDao;
    }

    public Optional<Pengguna> autentikasi(String username, char[] password) {
        if (username == null || username.isBlank() || password == null || password.length == 0) {
            return Optional.empty();
        }
        Optional<Pengguna> hasil = penggunaDao.cariBerdasarkanUsername(username.trim());
        if (hasil.isEmpty()) {
            return Optional.empty();
        }
        Pengguna pengguna = hasil.get();
        if (!verifikasiPassword(password, pengguna.getPassword())) {
            return Optional.empty();
        }
        // Bersihkan hash password sebelum disimpan ke memori sesi
        Pengguna sesiPengguna = new Pengguna(
                pengguna.getIdPengguna(),
                pengguna.getNamaLengkap(),
                pengguna.getUsername(),
                "",
                pengguna.getRole()
        );
        return Optional.of(sesiPengguna);
    }

    public Optional<Pengguna> autentikasi(String username, String password) {
        if (password == null) {
            return Optional.empty();
        }
        char[] chars = password.toCharArray();
        try {
            return autentikasi(username, chars);
        } finally {
            Arrays.fill(chars, '\0');
        }
    }

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null) {
            throw new IllegalArgumentException("Password tidak boleh null.");
        }
        char[] chars = plainPassword.toCharArray();
        try {
            return hashPassword(chars);
        } finally {
            Arrays.fill(chars, '\0');
        }
    }

    public static String hashPassword(char[] plainPassword) {
        if (plainPassword == null) {
            throw new IllegalArgumentException("Password tidak boleh null.");
        }
        ByteBuffer byteBuffer = StandardCharsets.UTF_8.encode(CharBuffer.wrap(plainPassword));
        byte[] passwordBytes = new byte[byteBuffer.remaining()];
        byteBuffer.get(passwordBytes);
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(passwordBytes);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia.", e);
        } finally {
            Arrays.fill(passwordBytes, (byte) 0);
            if (byteBuffer.hasArray()) {
                Arrays.fill(byteBuffer.array(), (byte) 0);
            }
        }
    }

    public static boolean verifikasiPassword(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        char[] chars = plainPassword.toCharArray();
        try {
            return verifikasiPassword(chars, storedHash);
        } finally {
            Arrays.fill(chars, '\0');
        }
    }

    public static boolean verifikasiPassword(char[] plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        byte[] computed = hashPassword(plainPassword).getBytes(StandardCharsets.UTF_8);
        byte[] expected = storedHash.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(computed, expected);
    }
}
