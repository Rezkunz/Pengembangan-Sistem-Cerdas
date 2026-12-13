import java.io.Serializable;

/**
 * Simpul pada pohon biner Yes/No Game.
 * - Simpul internal  : berisi PERTANYAAN, punya cabang "ya" dan "tidak".
 * - Simpul daun (leaf): berisi JAWABAN/TEBAKAN (misalnya nama hewan).
 * Implements Serializable agar seluruh pohon bisa disimpan ke file .ser.
 */
public class Node implements Serializable {
    private static final long serialVersionUID = 1L;

    private String text;
    private Node yes;
    private Node no;

    public Node(String text) {
        this.text = text;
    }

    public Node(String question, Node yes, Node no) {
        this.text = question;
        this.yes = yes;
        this.no = no;
    }

    public boolean isLeaf() {
        return yes == null && no == null;
    }

    /**
     * Inti "belajar": daun yang salah ditebak diubah menjadi pertanyaan baru.
     * Tebakan lama dan jawaban baru menjadi dua anaknya.
     */
    public void learn(String newQuestion, String newAnswer, boolean answerIsYes) {
        Node oldGuess = new Node(this.text);
        Node newGuess = new Node(newAnswer);
        this.text = newQuestion;
        if (answerIsYes) {
            this.yes = newGuess;
            this.no = oldGuess;
        } else {
            this.yes = oldGuess;
            this.no = newGuess;
        }
    }

    public String getText() { return text; }
    public Node getYes() { return yes; }
    public Node getNo() { return no; }
}
