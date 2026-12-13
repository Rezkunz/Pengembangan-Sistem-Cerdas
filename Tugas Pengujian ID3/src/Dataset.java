import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Data tabel dari file CSV. Baris pertama = header,
 * kolom terakhir = kelas/outcome (sesuai ketentuan tugas AiML 4-4).
 */
public class Dataset {
    private final List<String> header;
    private final List<List<String>> rows;

    public Dataset(List<String> header, List<List<String>> rows) {
        this.header = header;
        this.rows = rows;
    }

    public static Dataset loadCSV(String path) throws IOException {
        List<String> header = null;
        List<List<String>> rows = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.replace("﻿", "").trim();   // buang BOM dan spasi
                if (line.isEmpty()) continue;
                List<String> cells = new ArrayList<>();
                for (String c : line.split(",")) cells.add(c.trim());
                if (header == null) {
                    header = cells;
                } else if (cells.size() == header.size()) {
                    rows.add(cells);
                } else {
                    System.out.println("Baris dilewati (jumlah kolom tidak cocok): " + line);
                }
            }
        }
        if (header == null || header.size() < 2 || rows.isEmpty()) {
            throw new IllegalArgumentException("Dataset kosong atau header tidak lengkap: " + path);
        }
        return new Dataset(header, rows);
    }

    public List<String> getHeader() { return header; }
    public List<List<String>> getRows() { return rows; }
    public int size() { return rows.size(); }
    public int targetIndex() { return header.size() - 1; }
    public String targetName() { return header.get(targetIndex()); }

    /** Tampilkan tabel dengan kolom rata kiri. */
    public void print() {
        int[] w = new int[header.size()];
        for (int i = 0; i < w.length; i++) w[i] = header.get(i).length();
        for (List<String> r : rows)
            for (int i = 0; i < w.length; i++) w[i] = Math.max(w[i], r.get(i).length());
        printRow(header, w);
        char[] line = new char[Arrays.stream(w).sum() + 3 * w.length + 1];
        Arrays.fill(line, '-');
        System.out.println(new String(line));
        for (List<String> r : rows) printRow(r, w);
    }

    private void printRow(List<String> r, int[] w) {
        StringBuilder sb = new StringBuilder("| ");
        for (int i = 0; i < w.length; i++) sb.append(String.format("%-" + w[i] + "s | ", r.get(i)));
        System.out.println(sb.toString().trim());
    }
}
