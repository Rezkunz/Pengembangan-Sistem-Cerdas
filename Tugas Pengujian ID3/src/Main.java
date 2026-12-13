import java.io.File;
import java.util.*;

/**
 * Pengujian ID3.
 *
 * Pemakaian:
 *   java -cp bin Main                        -> uji semua CSV di folder data/
 *   java -cp bin Main data/play_tennis.csv   -> uji satu file
 *   java -cp bin Main data/play_tennis.csv -v               -> tampilkan perhitungan entropy & gain
 *   java -cp bin Main data/play_tennis.csv -test data/play_tennis_test.csv
 *   java -cp bin Main data/play_tennis.csv -i               -> prediksi interaktif
 */
public class Main {

    public static void main(String[] args) throws Exception {
        List<String> files = new ArrayList<>();
        boolean verbose = false, interactive = false;
        String testFile = null;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-v": verbose = true; break;
                case "-i": interactive = true; break;
                case "-test": testFile = args[++i]; break;
                default: files.add(args[i]);
            }
        }
        if (files.isEmpty()) {
            File[] list = new File("data").listFiles((d, n) -> n.endsWith(".csv") && !n.contains("_test"));
            if (list == null || list.length == 0) {
                System.out.println("Tidak ada CSV di folder data/. Jalankan dari folder 'Tugas Pengujian ID3'.");
                return;
            }
            Arrays.sort(list);
            for (File f : list) files.add(f.getPath());
        }

        for (String f : files) {
            runTest(f, verbose, testFile, interactive);
        }
    }

    private static void runTest(String path, boolean verbose, String testFile, boolean interactive)
            throws Exception {
        Dataset ds = Dataset.loadCSV(path);
        line('=');
        System.out.println("DATASET: " + path + "  (" + ds.size() + " baris, "
                + (ds.getHeader().size() - 1) + " atribut, target = " + ds.targetName() + ")");
        line('=');
        ds.print();

        ID3 id3 = new ID3(ds.getHeader());
        System.out.printf("%nEntropy awal seluruh data = %.4f%n", id3.entropy(ds.getRows()));
        System.out.println("Information Gain tiap atribut di akar:");
        for (int a = 0; a < ds.targetIndex(); a++) {
            System.out.printf("   Gain(%s) = %.4f%n", ds.getHeader().get(a), id3.gain(ds.getRows(), a));
        }

        if (verbose) System.out.println("\nProses pembentukan pohon (rekursif):");
        id3.setVerbose(verbose);
        long t0 = System.nanoTime();
        Node root = id3.train(ds.getRows());
        long ms = (System.nanoTime() - t0) / 1_000_000;

        System.out.println("\nPohon keputusan ID3:");
        root.print("", true);
        System.out.println("Jumlah aturan (daun): " + root.countLeaves()
                + ", kedalaman: " + root.depth() + ", waktu training: " + ms + " ms");

        System.out.println("\nAturan IF-THEN:");
        List<String> rules = new ArrayList<>();
        root.collectRules("", ds.targetName(), rules);
        for (String r : rules) System.out.println("   " + r);

        // Pengujian 1: akurasi pada data latih
        System.out.println("\nPENGUJIAN 1 - Akurasi pada data latih:");
        evaluate(id3, ds.getRows(), ds.targetIndex(), false);

        // Pengujian 2: Leave-One-Out Cross Validation
        System.out.println("\nPENGUJIAN 2 - Leave-One-Out Cross Validation (latih n-1, uji 1 baris):");
        looCV(ds);

        // Pengujian 3: file data uji terpisah
        Dataset test = testFile == null ? null : Dataset.loadCSV(testFile);
        if (test != null && test.getHeader().equals(ds.getHeader())) {
            System.out.println("\nPENGUJIAN 3 - Data uji terpisah: " + testFile);
            evaluate(id3, test.getRows(), test.targetIndex(), true);
        }

        if (interactive) interactive(id3, ds);
        System.out.println();
    }

    private static double evaluate(ID3 id3, List<List<String>> rows, int target, boolean show) {
        int correct = 0;
        Map<String, Map<String, Integer>> confusion = new TreeMap<>();
        for (List<String> r : rows) {
            String pred = id3.classify(r);
            String actual = r.get(target);
            if (pred.equals(actual)) correct++;
            confusion.computeIfAbsent(actual, k -> new TreeMap<>()).merge(pred, 1, Integer::sum);
            if (show) {
                System.out.printf("   %-45s aktual=%-8s prediksi=%-8s %s%n",
                        r.subList(0, target), actual, pred, pred.equals(actual) ? "BENAR" : "SALAH");
            }
        }
        double acc = 100.0 * correct / rows.size();
        System.out.printf("   Akurasi: %d/%d = %.2f%%%n", correct, rows.size(), acc);
        printConfusion(confusion);
        return acc;
    }

    private static void looCV(Dataset ds) {
        int correct = 0;
        List<List<String>> all = ds.getRows();
        Map<String, Map<String, Integer>> confusion = new TreeMap<>();
        for (int i = 0; i < all.size(); i++) {
            List<List<String>> train = new ArrayList<>(all);
            List<String> test = train.remove(i);
            ID3 m = new ID3(ds.getHeader());
            m.train(train);
            String pred = m.classify(test);
            String actual = test.get(ds.targetIndex());
            if (pred.equals(actual)) correct++;
            confusion.computeIfAbsent(actual, k -> new TreeMap<>()).merge(pred, 1, Integer::sum);
        }
        System.out.printf("   Akurasi: %d/%d = %.2f%%%n", correct, all.size(), 100.0 * correct / all.size());
        printConfusion(confusion);
    }

    private static void printConfusion(Map<String, Map<String, Integer>> conf) {
        Set<String> labels = new TreeSet<>(conf.keySet());
        for (Map<String, Integer> m : conf.values()) labels.addAll(m.keySet());
        System.out.println("   Confusion matrix (baris = aktual, kolom = prediksi):");
        StringBuilder head = new StringBuilder(String.format("   %-12s", ""));
        for (String l : labels) head.append(String.format("%-10s", l));
        System.out.println(head);
        for (String a : labels) {
            StringBuilder sb = new StringBuilder(String.format("   %-12s", a));
            for (String p : labels) {
                sb.append(String.format("%-10d", conf.getOrDefault(a, Map.of()).getOrDefault(p, 0)));
            }
            System.out.println(sb);
        }
    }

    private static void interactive(ID3 id3, Dataset ds) {
        Scanner sc = new Scanner(System.in);
        System.out.println("\nPREDIKSI INTERAKTIF (ketik 'q' untuk keluar)");
        while (true) {
            List<String> row = new ArrayList<>();
            for (int a = 0; a < ds.targetIndex(); a++) {
                Set<String> values = ID3.count(ds.getRows(), a).keySet();
                System.out.print("   " + ds.getHeader().get(a) + " " + values + ": ");
                if (!sc.hasNextLine()) return;
                String v = sc.nextLine().trim();
                if (v.equalsIgnoreCase("q")) return;
                row.add(v);
            }
            row.add("?");
            System.out.println("   => " + ds.targetName() + " = " + id3.classify(row) + "\n");
        }
    }

    private static void line(char c) {
        System.out.println(String.valueOf(c).repeat(70));
    }
}
