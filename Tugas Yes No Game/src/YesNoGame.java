import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Yes/No Game (pengembangan dari Oracle AiML 3-4).
 *
 * Komputer menebak apa yang dipikirkan pemain dengan pertanyaan ya/tidak.
 * Jika tebakan salah, pemain menang dan komputer "belajar" dengan
 * meminta pertanyaan pembeda, lalu menyimpan pohon ke file .ser.
 *
 * Pengembangan dibanding demo dosen:
 *  1. Beberapa domain pengetahuan (Hewan, Main Olahraga Outdoor, Diagnosis Komputer).
 *  2. Pohon disimpan per domain (file .ser terpisah) sehingga tetap ingat saat dibuka lagi.
 *  3. Menampilkan bentuk pohon, traversal pre/in/post-order, dan statistik.
 *  4. Mencari jalur pertanyaan menuju suatu jawaban.
 *  5. Skor permainan (berapa kali komputer menang).
 */
public class YesNoGame {

    private static final Scanner in = new Scanner(System.in);
    private static final File DATA_DIR = new File("data");

    private YesNoTree tree;
    private File file;

    public static void main(String[] args) {
        new YesNoGame().run();
    }

    private void run() {
        DATA_DIR.mkdirs();
        System.out.println("==============================================");
        System.out.println("              YES / NO GAME");
        System.out.println("   Pohon keputusan biner yang bisa belajar");
        System.out.println("==============================================");
        chooseDomain();

        while (true) {
            System.out.println();
            System.out.println("Domain aktif: " + tree.getName()
                    + "  (" + tree.countLeaves(tree.getRoot()) + " jawaban dikenal)");
            System.out.println("1. Main");
            System.out.println("2. Lihat pohon keputusan");
            System.out.println("3. Traversal (pre-order, in-order, post-order)");
            System.out.println("4. Statistik pohon");
            System.out.println("5. Cari jalur menuju sebuah jawaban");
            System.out.println("6. Ganti domain");
            System.out.println("7. Reset domain ini ke awal");
            System.out.println("0. Keluar");
            String c = ask("Pilih menu: ");
            switch (c) {
                case "1": play(); break;
                case "2": tree.print(); break;
                case "3": showTraversal(); break;
                case "4": showStats(); break;
                case "5": searchPath(); break;
                case "6": chooseDomain(); break;
                case "7": resetDomain(); break;
                case "0": System.out.println("Sampai jumpa!"); return;
                default: System.out.println("Pilihan tidak dikenal.");
            }
        }
    }

    // ------------------------------------------------------------------
    // Permainan
    // ------------------------------------------------------------------

    private void play() {
        do {
            System.out.println("\nPikirkan sebuah " + tree.getSubject() + ", lalu jawab y/n.");
            Node current = tree.getRoot();
            int questions = 0;

            // Turun dari akar sampai daun mengikuti jawaban pemain
            while (!current.isLeaf()) {
                boolean yes = askYesNo(current.getText() + " (y/n) ");
                current = yes ? current.getYes() : current.getNo();
                questions++;
            }

            boolean correct = askYesNo("Apakah jawabannya " + current.getText() + "? (y/n) ");
            if (correct) {
                System.out.println("Saya menang! (" + (questions + 1) + " pertanyaan)");
                tree.recordGame(true);
            } else {
                System.out.println("Kamu menang. Saya menyerah.");
                learn(current);
                tree.recordGame(false);
            }
            save();
        } while (askYesNo("\nMain lagi? (y/n) "));
    }

    private void learn(Node wrongLeaf) {
        String answer = ask("Apa yang kamu pikirkan? ");
        while (answer.isEmpty()) answer = ask("Jawaban tidak boleh kosong: ");

        List<String> existing = tree.findPath(tree.getRoot(), answer);
        if (existing != null) {
            System.out.println("Catatan: '" + answer + "' sudah ada di pohon lewat jalur lain:");
            for (String s : existing) System.out.println("   " + s);
            System.out.println("Mungkin ada jawaban pertanyaan yang tertukar. Tetap saya pelajari.");
        }

        String question = ask("Pertanyaan apa yang membedakan " + answer
                + " dengan " + wrongLeaf.getText() + "? ");
        while (question.isEmpty()) question = ask("Pertanyaan tidak boleh kosong: ");
        if (!question.endsWith("?")) question = question + "?";

        boolean ansYes = askYesNo("Untuk " + answer + ", apa jawaban pertanyaan itu? (y/n) ");
        wrongLeaf.learn(question, answer, ansYes);
        System.out.println("Terima kasih! Sekarang saya tahu tentang " + answer + ".");
    }

    // ------------------------------------------------------------------
    // Fitur tambahan
    // ------------------------------------------------------------------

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
        System.out.println("Jumlah simpul        : " + nodes);
        System.out.println("Jumlah pertanyaan    : " + (nodes - leaves));
        System.out.println("Jumlah jawaban (daun): " + leaves);
        System.out.println("Tinggi pohon         : " + tree.height(r)
                + " (maksimum pertanyaan sebelum menebak)");
        System.out.println("Permainan dimainkan  : " + tree.getGamesPlayed()
                + ", komputer menang " + tree.getComputerWins() + " kali");
        System.out.println("Semua jawaban dikenal: " + tree.allAnswers());
    }

    private void searchPath() {
        String target = ask("Jawaban yang dicari: ");
        List<String> path = tree.findPath(tree.getRoot(), target);
        if (path == null) {
            System.out.println("'" + target + "' belum dikenal. Ajari saya lewat permainan!");
        } else {
            System.out.println("Jalur menuju " + target + ":");
            for (String s : path) System.out.println("   " + s);
        }
    }

    // ------------------------------------------------------------------
    // Domain, simpan dan muat
    // ------------------------------------------------------------------

    private void chooseDomain() {
        System.out.println("\nPilih domain pengetahuan:");
        System.out.println("1. Tebak Hewan");
        System.out.println("2. Main Olahraga Outdoor? (data Play Sport, Quinlan 1986)");
        System.out.println("3. Diagnosis Komputer Tidak Menyala");
        String c = ask("Pilih (1-3): ");
        String key;
        switch (c) {
            case "2": key = "playsport"; break;
            case "3": key = "komputer"; break;
            default:  key = "hewan";
        }
        file = new File(DATA_DIR, key + ".ser");
        if (file.exists()) {
            try {
                tree = YesNoTree.load(file);
                System.out.println("Pohon '" + tree.getName() + "' dimuat dari " + file.getPath());
                return;
            } catch (Exception e) {
                System.out.println("Gagal memuat " + file.getPath() + ", memakai pohon awal.");
            }
        }
        tree = initialTree(key);
        save();
    }

    private void resetDomain() {
        if (!askYesNo("Yakin hapus semua yang sudah dipelajari di domain ini? (y/n) ")) return;
        String key = file.getName().replace(".ser", "");
        tree = initialTree(key);
        save();
        System.out.println("Domain direset.");
    }

    /** Pohon awal untuk tiap domain. */
    private YesNoTree initialTree(String key) {
        switch (key) {
            case "playsport":
                // Pohon manual yang konsisten dengan 14 baris tabel Play Outdoor Sport (slide 3-4).
                Node sunny = new Node("Apakah kelembapannya tinggi (High)?",
                        new Node("Tidak main"), new Node("Main"));
                Node rain = new Node("Apakah anginnya kencang (Strong)?",
                        new Node("Tidak main"), new Node("Main"));
                Node notOvercast = new Node("Apakah cuacanya cerah (Sunny)?", sunny, rain);
                Node root = new Node("Apakah cuacanya berawan (Overcast)?",
                        new Node("Main"), notOvercast);
                return new YesNoTree("Main Olahraga Outdoor", "kondisi cuaca", root);
            case "komputer":
                Node plugged = new Node("Apakah kabel daya sudah tercolok?",
                        new Node("Power supply rusak, bawa ke servis"),
                        new Node("Colokkan kabel daya"));
                Node power = new Node("Apakah lampu power menyala?",
                        new Node("Periksa kabel monitor / RAM"), plugged);
                return new YesNoTree("Diagnosis Komputer", "masalah komputer", power);
            default:
                // Sesuai tugas: awalnya komputer hanya tahu satu pertanyaan.
                Node r = new Node("Apakah ia mamalia?", new Node("Anjing"), new Node("Ikan"));
                return new YesNoTree("Tebak Hewan", "hewan", r);
        }
    }

    private void save() {
        try {
            tree.save(file);
        } catch (Exception e) {
            System.out.println("Peringatan: gagal menyimpan pohon: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Input helper
    // ------------------------------------------------------------------

    private static String ask(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) { System.out.println(); System.exit(0); }
        return in.nextLine().trim();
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
