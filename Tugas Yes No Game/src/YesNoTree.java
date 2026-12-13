import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Pohon keputusan biner untuk Yes/No Game.
 * Berisi operasi rekursif (traversal, hitung, tinggi, cari jalur)
 * serta penyimpanan/pemuatan pohon ke file .ser (serialization).
 */
public class YesNoTree implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;      // nama domain pengetahuan, mis. "Hewan"
    private final String subject;   // kata benda untuk kalimat, mis. "hewan"
    private Node root;
    private int gamesPlayed;
    private int computerWins;

    public YesNoTree(String name, String subject, Node root) {
        this.name = name;
        this.subject = subject;
        this.root = root;
    }

    public String getName() { return name; }
    public String getSubject() { return subject; }
    public Node getRoot() { return root; }
    public int getGamesPlayed() { return gamesPlayed; }
    public int getComputerWins() { return computerWins; }

    public void recordGame(boolean computerWon) {
        gamesPlayed++;
        if (computerWon) computerWins++;
    }

    // ---------------- Traversal (rekursif) ----------------

    public void preOrder(Node n, List<String> out) {
        if (n == null) return;
        out.add(n.getText());
        preOrder(n.getYes(), out);
        preOrder(n.getNo(), out);
    }

    public void inOrder(Node n, List<String> out) {
        if (n == null) return;
        inOrder(n.getYes(), out);
        out.add(n.getText());
        inOrder(n.getNo(), out);
    }

    public void postOrder(Node n, List<String> out) {
        if (n == null) return;
        postOrder(n.getYes(), out);
        postOrder(n.getNo(), out);
        out.add(n.getText());
    }

    // ---------------- Statistik pohon ----------------

    public int countNodes(Node n) {
        if (n == null) return 0;
        return 1 + countNodes(n.getYes()) + countNodes(n.getNo());
    }

    public int countLeaves(Node n) {
        if (n == null) return 0;
        if (n.isLeaf()) return 1;
        return countLeaves(n.getYes()) + countLeaves(n.getNo());
    }

    /** Tinggi = jumlah pertanyaan maksimum sebelum komputer menebak. */
    public int height(Node n) {
        if (n == null || n.isLeaf()) return 0;
        return 1 + Math.max(height(n.getYes()), height(n.getNo()));
    }

    public List<String> allAnswers() {
        List<String> out = new ArrayList<>();
        collectLeaves(root, out);
        return out;
    }

    private void collectLeaves(Node n, List<String> out) {
        if (n == null) return;
        if (n.isLeaf()) { out.add(n.getText()); return; }
        collectLeaves(n.getYes(), out);
        collectLeaves(n.getNo(), out);
    }

    /**
     * Cari jalur pertanyaan menuju sebuah jawaban (DFS rekursif).
     * Mengembalikan null jika jawaban belum dikenal.
     */
    public List<String> findPath(Node n, String answer) {
        if (n == null) return null;
        if (n.isLeaf()) {
            return n.getText().equalsIgnoreCase(answer) ? new ArrayList<>() : null;
        }
        List<String> p = findPath(n.getYes(), answer);
        if (p != null) { p.add(0, n.getText() + " -> YA"); return p; }
        p = findPath(n.getNo(), answer);
        if (p != null) { p.add(0, n.getText() + " -> TIDAK"); return p; }
        return null;
    }

    // ---------------- Tampilan pohon ----------------

    public void print() {
        print(root, "", true, "");
    }

    private void print(Node n, String prefix, boolean tail, String edge) {
        if (n == null) return;
        String label = n.isLeaf() ? "[" + n.getText() + "]" : n.getText();
        System.out.println(prefix + (tail ? "\\-- " : "|-- ") + edge + label);
        String child = prefix + (tail ? "    " : "|   ");
        if (!n.isLeaf()) {
            print(n.getYes(), child, false, "(ya) ");
            print(n.getNo(), child, true, "(tidak) ");
        }
    }

    // ---------------- Persistensi ----------------

    public void save(File f) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(f))) {
            out.writeObject(this);
        }
    }

    public static YesNoTree load(File f) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            return (YesNoTree) in.readObject();
        }
    }
}
