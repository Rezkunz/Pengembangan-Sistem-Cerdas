import java.io.Serializable;

// Satu simpul pohon: pertanyaan (punya cabang ya/tidak) atau hewan (tanpa cabang).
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

    // Tebakan yang salah diganti pertanyaan baru, dengan hewan lama dan hewan baru sebagai cabangnya.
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

    void setChildren(Node yes, Node no) {
        this.yes = yes;
        this.no = no;
    }

    public String getText() { return text; }
    public Node getYes() { return yes; }
    public Node getNo() { return no; }
}
