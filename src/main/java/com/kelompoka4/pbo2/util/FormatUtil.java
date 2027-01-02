package com.kelompoka4.pbo2.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Utilitas pemformatan mata uang Rupiah, angka, dan tanggal dengan lokal Indonesia.
 */
public final class FormatUtil {

    public static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");
    public static final DateTimeFormatter FORMAT_TANGGAL_WAKTU =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private FormatUtil() {
    }

    public static String formatRupiah(double nilai) {
        return String.format(LOCALE_ID, "Rp %,.0f", nilai);
    }

    public static String formatAngka(double nilai) {
        return String.format(LOCALE_ID, "%,.0f", nilai);
    }

    public static String formatTanggalWaktu(LocalDateTime waktu) {
        return waktu != null ? waktu.format(FORMAT_TANGGAL_WAKTU) : "-";
    }

    public static String formatTanggal(LocalDate tanggal) {
        return tanggal != null ? tanggal.format(DateTimeFormatter.ISO_LOCAL_DATE) : "-";
    }
}
