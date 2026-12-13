import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Simpul pohon non-biner untuk ID3.
 * Simpul atribut menyimpan nama atribut dan anak per nilai atribut
 * (contoh: Outlook -> {Sunny, Overcast, Rain}). Simpul daun menyimpan kelas.
 */
public class Node {
    private String data;
    private NodeType type;
    private Node parent;
    private final Map<String, Node> children = new LinkedHashMap<>();
    private int samples;               // jumlah baris data yang sampai ke simpul ini
    private String majorityClass;      // kelas terbanyak (cadangan untuk nilai tak dikenal)

    public Node(String data, NodeType type) {
        this.data = data;
        this.type = type;
    }

    public String getData() { return data; }
    public void setData(String data) { this.data = data; }
    public NodeType getType() { return type; }
    public Node getParent() { return parent; }
    public Map<String, Node> getChildren() { return children; }
    public boolean isLeaf() { return type == NodeType.LEAFNODE; }
    public int getSamples() { return samples; }
    public void setSamples(int samples) { this.samples = samples; }
    public String getMajorityClass() { return majorityClass; }
    public void setMajorityClass(String c) { this.majorityClass = c; }

    public void addChild(String value, Node child) {
        child.parent = this;
        children.put(value, child);
    }

    public void removeChildren() { children.clear(); }

    /** Cetak pohon dengan format seperti contoh slide 4-4. */
    public void print(String prefix, boolean isTail) {
        System.out.println(prefix + (isTail ? "\\-- " : "|-- ") + label());
        List<Map.Entry<String, Node>> list = new ArrayList<>(children.entrySet());
        String childPrefix = prefix + (isTail ? "    " : "|   ");
        for (int i = 0; i < list.size(); i++) {
            boolean last = i == list.size() - 1;
            Map.Entry<String, Node> e = list.get(i);
            System.out.println(childPrefix + (last ? "\\-- " : "|-- ") + e.getKey());
            e.getValue().print(childPrefix + (last ? "    " : "|   "), true);
        }
    }

    private String label() {
        return isLeaf() ? data + "  (" + samples + " data)" : "[" + data + "]";
    }

    /** Hitung jumlah simpul daun (banyaknya aturan). */
    public int countLeaves() {
        if (isLeaf()) return 1;
        int n = 0;
        for (Node c : children.values()) n += c.countLeaves();
        return n;
    }

    public int depth() {
        if (isLeaf()) return 0;
        int d = 0;
        for (Node c : children.values()) d = Math.max(d, c.depth());
        return d + 1;
    }

    /** Ubah setiap jalur akar->daun menjadi aturan IF ... THEN ... */
    public void collectRules(String cond, String target, List<String> out) {
        if (isLeaf()) {
            out.add("IF " + (cond.isEmpty() ? "(selalu)" : cond) + " THEN " + target + " = " + data);
            return;
        }
        for (Map.Entry<String, Node> e : children.entrySet()) {
            String c = data + " = " + e.getKey();
            e.getValue().collectRules(cond.isEmpty() ? c : cond + " AND " + c, target, out);
        }
    }
}
