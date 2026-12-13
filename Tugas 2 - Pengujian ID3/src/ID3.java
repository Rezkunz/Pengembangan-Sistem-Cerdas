import java.util.*;

// Algoritma ID3 (Quinlan, 1986): membuat pohon keputusan dari data.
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

    public static double log2(double x) { return Math.log(x) / Math.log(2); }

    // Berapa kali tiap nilai muncul di satu kolom.
    public static Map<String, Integer> count(List<List<String>> rows, int col) {
        Map<String, Integer> m = new LinkedHashMap<>();
        for (List<String> r : rows) m.merge(r.get(col), 1, Integer::sum);
        return m;
    }

    // 0 = semua baris satu kelas. Makin besar, makin campur.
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

    // Seberapa banyak entropy turun kalau data dibagi menurut atribut ini.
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

    private Node build(List<List<String>> rows, List<Integer> attrs, int level, String path) {
        String indent = String.join("", Collections.nCopies(level, "  "));
        Map<String, Integer> classes = count(rows, target);
        String majority = majority(rows, target);

        if (verbose) {
            System.out.printf("%s> Simpul [%s], %d data, kelas %s, Entropy = %.4f%n",
                    indent, path, rows.size(), classes, entropy(rows));
        }

        if (classes.size() == 1) {
            if (verbose) System.out.println(indent + "  = daun: " + majority + " (murni)");
            return leaf(majority, rows.size());
        }
        // Atribut habis tapi kelas masih campur: ambil yang terbanyak.
        if (attrs.isEmpty()) {
            if (verbose) System.out.println(indent + "  = daun: " + majority + " (atribut habis, mayoritas)");
            return leaf(majority, rows.size());
        }

        int best = -1;
        double bestGain = -1;
        for (int a : attrs) {
            double g = gain(rows, a);
            if (verbose) System.out.printf("%s    Gain(%s) = %.4f%n", indent, header.get(a), g);
            // 1e-12 supaya gain yang sama tidak tertukar karena pembulatan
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

    public String classify(List<String> row) {
        Node n = root;
        while (!n.isLeaf()) {
            int col = header.indexOf(n.getData());
            Node next = n.getChildren().get(row.get(col));
            // Nilai ini tidak ada di data latih: pakai kelas terbanyak di simpul ini.
            if (next == null) return n.getMajorityClass();
            n = next;
        }
        return n.getData();
    }
}
