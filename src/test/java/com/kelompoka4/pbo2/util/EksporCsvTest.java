package com.kelompoka4.pbo2.util;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.table.DefaultTableModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EksporCsvTest {

    @TempDir
    Path tempDir;

    @Test
    void escapeCsvMenanganiKarakterKhusus() {
        assertEquals("", EksporCsv.escapeCsv(null));
        assertEquals("Kopi", EksporCsv.escapeCsv("Kopi"));
        assertEquals("\"Kopi, Susu\"", EksporCsv.escapeCsv("Kopi, Susu"));
        assertEquals("\"Kopi \"\"Spesial\"\"\"", EksporCsv.escapeCsv("Kopi \"Spesial\""));
        assertEquals("\"Baris 1\nBaris 2\"", EksporCsv.escapeCsv("Baris 1\nBaris 2"));
    }

    @Test
    void pastikanEkstensiCsvMenambahkanEkstensiJikaBelumAda() {
        File tanpa = new File(tempDir.toFile(), "laporan");
        assertTrue(EksporCsv.pastikanEkstensiCsv(tanpa).getName().endsWith(".csv"));

        File sudah = new File(tempDir.toFile(), "laporan.CSV");
        assertEquals("laporan.CSV", EksporCsv.pastikanEkstensiCsv(sudah).getName());
    }

    @Test
    void eksporMenulisUtf8BomHeaderDanIsiTabel() throws IOException {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Menu", "Harga"}, 0);
        model.addRow(new Object[]{"Kopi, Susu", "Rp 20.000"});

        File target = tempDir.resolve("hasil").toFile();
        EksporCsv.ekspor(model, target);

        File expected = tempDir.resolve("hasil.csv").toFile();
        assertTrue(expected.exists());
        String isi = Files.readString(expected.toPath(), StandardCharsets.UTF_8);
        assertTrue(isi.startsWith("\uFEFFMenu,Harga"));
        assertTrue(isi.contains("\"Kopi, Susu\",Rp 20.000"));
    }
}
