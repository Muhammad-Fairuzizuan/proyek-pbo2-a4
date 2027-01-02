package com.kelompoka4.pbo2.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import javax.swing.table.TableModel;

/**
 * Utilitas ekspor data tabel Swing ke file CSV ber-encoding UTF-8 BOM.
 */
public final class EksporCsv {

    private EksporCsv() {
    }

    public static File pastikanEkstensiCsv(File file) {
        if (file == null) {
            throw new IllegalArgumentException("File tujuan ekspor tidak boleh null.");
        }
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            return new File(file.getPath() + ".csv");
        }
        return file;
    }

    public static void ekspor(TableModel model, File file) throws IOException {
        if (model == null) {
            throw new IllegalArgumentException("Model tabel tidak boleh null.");
        }
        File target = pastikanEkstensiCsv(file);

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(target), StandardCharsets.UTF_8))) {
            // Sisipkan UTF-8 BOM agar Excel langsung mengenali encoding karakter UTF-8
            writer.write('\uFEFF');

            int colCount = model.getColumnCount();
            for (int c = 0; c < colCount; c++) {
                if (c > 0) {
                    writer.write(',');
                }
                writer.write(escapeCsv(model.getColumnName(c)));
            }
            writer.newLine();

            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < colCount; c++) {
                    if (c > 0) {
                        writer.write(',');
                    }
                    Object val = model.getValueAt(r, c);
                    writer.write(escapeCsv(val != null ? val.toString() : ""));
                }
                writer.newLine();
            }
        }
    }

    public static String escapeCsv(String nilai) {
        if (nilai == null) {
            return "";
        }
        if (nilai.contains(",") || nilai.contains("\"")
                || nilai.contains("\n") || nilai.contains("\r")) {
            return "\"" + nilai.replace("\"", "\"\"") + "\"";
        }
        return nilai;
    }
}
