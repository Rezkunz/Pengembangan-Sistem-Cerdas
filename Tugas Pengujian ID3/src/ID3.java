import java.util.*;

/**
 * Implementasi algoritma ID3 (Quinlan, 1986).
 *
 * Langkah:
 *  1. Jika semua data di simpul punya kelas sama -> daun.
 *  2. Jika atribut habis -> daun dengan kelas mayoritas.
 *  3. Hitung Information Gain tiap atribut:
 *        Entropy(S) = - sum p_i log2 p_i
 *        Gain(S, A) = Entropy(S) - sum (|Sv|/|S|) * Entropy(Sv)
 *  4. Pilih atribut dengan gain terbesar, buat cabang untuk tiap nilainya,
 *     lalu ulangi secara rekursif pada subset data.
 */
public class ID3 {
    private final List<String> header;
    private final int target;
    private boolean verbose;
    private Node root;

    public ID3(List<String> header) {
        this.header = header;
        this.target = header.size() - 1;
    }

    public void setVerbose(boolean v) { this.verbose = v; }
    public Node getRoot() { return root; }

    public Node train(List<List<String>> rows) {
        List<Integer> attrs = new ArrayList<>();
        for (int i = 0; i < target; i++) attrs.add(i);
        root = build(rows, attrs, 0, "SEMUA DATA");
        return root;
    }

    // ------------------------------------------------------------------
    // Rumus
    // ------------------------------------------------------------------

    public static double log2(double x) { return Math.log(x) / Math.log(2); }

    /** Hitung frekuensi nilai pada kolom tertentu. */
    public static Map<String, Integer> count(List<List<String>> rows, int col) {
        Map<String, Integer> m = new LinkedHashMap<>();
        for (List<String> r : rows) m.merge(r.get(col), 1, Integer::sum);
        return m;
    }

    public double entropy(List<List<String>> rows) {
        double e = 0;
        int n = rows.size();
        for (int c : count(rows, target).values()) {
            double p = (double) c / n;
            e -= p * log2(p);
        }
        return e;
    }

    public static Map<String, List<List<String>>> split(List<List<String>> rows, int col) {
        Map<String, List<List<String>>> m = new LinkedHashMap<>();
        for (List<String> r : rows) m.computeIfAbsent(r.get(col), k -> new ArrayList<>()).add(r);
        return m;
    }

    public double gain(List<List<String>> rows, int attr) {
        double remainder = 0;
        for (List<List<String>> sub : split(rows, attr).values()) {
            remainder += (double) sub.size() / rows.size() * entropy(sub);
        }
        return entropy(rows) - remainder;
    }

    private static String majority(List<List<String>> rows, int col) {
        return count(rows, col).entrySet().stream()
                .max(Map.Entry.comparingByValue()).get().getKey();
    }

    // ------------------------------------------------------------------
    // Pembentukan pohon (rekursif)
    // ------------------------------------------------------------------

    private Node build(List<List<String>> rows, List<Integer> attrs, int level, String path) {
        String indent = "  ".repeat(level);
        Map<String, Integer> classes = count(rows, target);
        String majority = majority(rows, target);

        if (verbose) {
            System.out.printf("%s> Simpul [%s], %d data, kelas %s, Entropy = %.4f%n",
                    indent, path, rows.size(), classes, entropy(rows));
        }

        // Kasus dasar 1: semua data satu kelas
        if (classes.size() == 1) {
            if (verbose) System.out.println(indent + "  = daun: " + majority + " (murni)");
            return leaf(majority, rows.size());
        }
        // Kasus dasar 2: atribut habis
        if (attrs.isEmpty()) {
            if (verbose) System.out.println(indent + "  = daun: " + majority + " (atribut habis, mayoritas)");
            return leaf(majority, rows.size());
        }

        // Cari atribut dengan gain terbesar
        int best = -1;
        double bestGain = -1;
        for (int a : attrs) {
            double g = gain(rows, a);
            if (verbose) System.out.printf("%s    Gain(%s) = %.4f%n", indent, header.get(a), g);
            if (g > bestGain + 1e-12) { bestGain = g; best = a; }
        }
        if (verbose) System.out.println(indent + "  => pilih atribut: " + header.get(best));

        Node node = new Node(header.get(best), level == 0 ? NodeType.ROOTNODE : NodeType.BRANCH);
        node.setSamples(rows.size());
        node.setMajorityClass(majority);

        List<Integer> remaining = new ArrayList<>(attrs);
        remaining.remove(Integer.valueOf(best));
        for (Map.Entry<String, List<List<String>>> e : split(rows, best).entrySet()) {
            String p = header.get(best) + "=" + e.getKey();
            node.addChild(e.getKey(), build(e.getValue(), remaining, level + 1, p));
        }
        return node;
    }

    private Node leaf(String cls, int n) {
        Node l = new Node(cls, NodeType.LEAFNODE);
        l.setSamples(n);
        l.setMajorityClass(cls);
        return l;
    }

    // ------------------------------------------------------------------
    // Prediksi
    // ------------------------------------------------------------------

    /** Klasifikasi satu baris. Nilai atribut yang belum pernah dilihat -> kelas mayoritas simpul. */
    public String classify(List<String> row) {
        Node n = root;
        while (!n.isLeaf()) {
            int col = header.indexOf(n.getData());
            Node next = n.getChildren().get(row.get(col));
            if (next == null) return n.getMajorityClass();
            n = next;
        }
        return n.getData();
    }
}
