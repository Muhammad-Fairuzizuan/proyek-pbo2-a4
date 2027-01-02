package com.kelompoka4.pbo2.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FormatUtilTest {

    @Test
    void formatRupiahMenggunakanFormatIndonesia() {
        assertEquals("Rp 0", FormatUtil.formatRupiah(0));
        assertEquals("Rp 25.000", FormatUtil.formatRupiah(25000));
        assertEquals("Rp 1.250.000", FormatUtil.formatRupiah(1250000));
    }

    @Test
    void formatAngkaTanpaPrefixRp() {
        assertEquals("50.000", FormatUtil.formatAngka(50000));
    }

    @Test
    void formatTanggalDanWaktuMenanganiNull() {
        assertEquals("-", FormatUtil.formatTanggalWaktu(null));
        assertEquals("-", FormatUtil.formatTanggal(null));
        assertEquals(
                "2027-01-02 19:45",
                FormatUtil.formatTanggalWaktu(LocalDateTime.of(2027, 1, 2, 19, 45))
        );
        assertEquals(
                "2027-01-02",
                FormatUtil.formatTanggal(LocalDate.of(2027, 1, 2))
        );
    }
}
