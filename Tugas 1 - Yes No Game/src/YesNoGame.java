import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Komputer menebak hewan yang dipikirkan pemain lewat pertanyaan ya/tidak.
// Kalau salah, ia minta satu pertanyaan pembeda lalu mengingatnya.
public class YesNoGame {

    private static final Scanner in = new Scanner(System.in);
    private static final File DATA_FILE = new File("data", "pohon_hewan.ser");

    private YesNoTree tree;

    public static void main(String[] args) {
        new YesNoGame().run();
    }

    private void run() {
        System.out.println("==============================================");
        System.out.println("          YES / NO GAME: TEBAK HEWAN");
        System.out.println("==============================================");
        loadTree();

        while (true) {
            System.out.println();
            System.out.println("Hewan yang dikenal: " + tree.countLeaves(tree.getRoot()));
            System.out.println("1. Main");
            System.out.println("2. Lihat pohon pengetahuan");
            System.out.println("3. Daftar semua hewan");
            System.out.println("4. Hapus hewan");
            System.out.println("5. Cari jalur menuju sebuah hewan");
            System.out.println("6. Traversal (pre-order, in-order, post-order)");
            System.out.println("7. Statistik pohon");
            System.out.println("8. Reset pohon ke awal");
            System.out.println("0. Keluar");
            String c = ask("Pilih menu: ");
            switch (c) {
                case "1": play(); break;
                case "2": tree.print(); break;
                case "3": printList(tree.allAnswers()); break;
                case "4": deleteAnimal(); break;
                case "5": searchPath(); break;
                case "6": showTraversal(); break;
                case "7": showStats(); break;
                case "8": resetTree(); break;
                case "0": System.out.println("Sampai jumpa!"); return;
                default: System.out.println("Pilihan tidak dikenal, ketik angka 0-8.");
            }
        }
    }

    private void play() {
        do {
            System.out.println("\nPikirkan seekor hewan, lalu jawab y (ya) atau n (tidak).");
            Node current = tree.getRoot();
            int questions = 0;

            while (!current.isLeaf()) {
                boolean yes = askYesNo(current.getText() + " (y/n) ");
                current = yes ? current.getYes() : current.getNo();
                questions++;
            }

            boolean correct = askYesNo("Apakah hewannya " + current.getText() + "? (y/n) ");
            if (correct) {
                System.out.println("Saya menang! (" + (questions + 1) + " pertanyaan)");
            } else {
                System.out.println("Kamu menang. Saya menyerah.");
                learn(current);
            }
            tree.recordGame(correct);
            save();
        } while (askYesNo("\nMain lagi? (y/n) "));
    }

    private void learn(Node wrongLeaf) {
        String answer = askNonEmpty("Hewan apa yang kamu pikirkan? ");

        // Satu hewan cukup di satu cabang, jadi tunjukkan jalurnya saja.
        List<String> existing = tree.findPath(tree.getRoot(), answer);
        if (existing != null) {
            System.out.println("Saya sudah kenal " + answer + ", tetapi lewat jalur ini:");
            for (String s : existing) System.out.println("   " + s);
            System.out.println("Mungkin ada jawaban yang tertukar.");
            return;
        }

        String question = askNonEmpty("Pertanyaan ya/tidak apa yang membedakan " + answer
                + " dengan " + wrongLeaf.getText() + "? ");
        if (!question.endsWith("?")) question = question + "?";

        boolean ansYes = askYesNo("Untuk " + answer + ", apa jawaban pertanyaan itu? (y/n) ");
        wrongLeaf.learn(question, answer, ansYes);
        System.out.println("Terima kasih! Sekarang saya tahu tentang " + answer + ".");
    }

    private void deleteAnimal() {
        String target = askNonEmpty("Hewan yang mau dihapus: ");
        if (tree.findPath(tree.getRoot(), target) == null) {
            System.out.println("'" + target + "' tidak ada di pohon. Cek daftarnya di menu 3.");
        } else if (!tree.removeAnswer(target)) {
            System.out.println("Tidak bisa menghapus satu-satunya hewan di pohon.");
        } else {
            save();
            System.out.println("'" + target + "' dan pertanyaan pembedanya sudah dihapus.");
        }
    }

    private void searchPath() {
        String target = askNonEmpty("Hewan yang dicari: ");
        List<String> path = tree.findPath(tree.getRoot(), target);
        if (path == null) {
            System.out.println("'" + target + "' belum dikenal. Ajari saya lewat permainan!");
        } else {
            System.out.println("Jalur menuju " + target + ":");
            for (String s : path) System.out.println("   " + s);
        }
    }

    private void showTraversal() {
        List<String> pre = new ArrayList<>(), ino = new ArrayList<>(), post = new ArrayList<>();
        tree.preOrder(tree.getRoot(), pre);
        tree.inOrder(tree.getRoot(), ino);
        tree.postOrder(tree.getRoot(), post);
        System.out.println("Pre-order  (akar, ya, tidak):");
        printList(pre);
        System.out.println("In-order   (ya, akar, tidak):");
        printList(ino);
        System.out.println("Post-order (ya, tidak, akar):");
        printList(post);
    }

    private void printList(List<String> list) {
        for (int i = 0; i < list.size(); i++) {
            System.out.println("   " + (i + 1) + ". " + list.get(i));
        }
    }

    private void showStats() {
        Node r = tree.getRoot();
        int nodes = tree.countNodes(r);
        int leaves = tree.countLeaves(r);
        System.out.println("Jumlah simpul       : " + nodes);
        System.out.println("Jumlah pertanyaan   : " + (nodes - leaves));
        System.out.println("Jumlah hewan (daun) : " + leaves);
        System.out.println("Tinggi pohon        : " + tree.height(r)
                + " (maksimum pertanyaan sebelum menebak)");
        System.out.println("Permainan dimainkan : " + tree.getGamesPlayed()
                + ", komputer menang " + tree.getComputerWins() + " kali");
    }

    private void loadTree() {
        if (DATA_FILE.exists()) {
            try {
                tree = YesNoTree.load(DATA_FILE);
                return;
            } catch (Exception e) {
                System.out.println("Gagal memuat " + DATA_FILE.getPath() + ", memakai pohon awal.");
            }
        }
        tree = new YesNoTree(AnimalKnowledge.initialTree());
    }

    private void resetTree() {
        if (!askYesNo("Yakin hapus semua yang sudah dipelajari? (y/n) ")) return;
        tree = new YesNoTree(AnimalKnowledge.initialTree());
        save();
        System.out.println("Pohon dikembalikan ke awal.");
    }

    private void save() {
        try {
            DATA_FILE.getParentFile().mkdirs();
            tree.save(DATA_FILE);
        } catch (Exception e) {
            System.out.println("Peringatan: gagal menyimpan pohon: " + e.getMessage());
        }
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) { System.out.println(); System.exit(0); }
        return in.nextLine().trim();
    }

    private static String askNonEmpty(String prompt) {
        String s = ask(prompt);
        while (s.isEmpty()) s = ask("Tidak boleh kosong. " + prompt);
        return s;
    }

    private static boolean askYesNo(String prompt) {
        while (true) {
            String a = ask(prompt).toLowerCase();
            if (a.equals("y") || a.equals("ya") || a.equals("yes")) return true;
            if (a.equals("n") || a.equals("t") || a.equals("tidak") || a.equals("no")) return false;
            System.out.println("Jawab dengan y (ya) atau n (tidak).");
        }
    }
}
