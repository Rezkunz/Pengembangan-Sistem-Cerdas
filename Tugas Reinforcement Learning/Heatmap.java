import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Heatmap {
    static int k = 160; // ukuran kotak
    static String[] panah = {"\u2191", "\u2196", "\u2197", "\u2190", "\u2192"};

    static void simpan(String file) throws Exception {
        BufferedImage img = new BufferedImage(QLearning.lebar * k, QLearning.tinggi * k, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        for (int y = 0; y < QLearning.tinggi; y++) {
            for (int x = 0; x < QLearning.lebar; x++) {
                gambarKotak(g, x, y);
            }
        }

        // bingkai oranye untuk jalur optimal
        g.setColor(new Color(240, 110, 30));
        g.setStroke(new BasicStroke(8));
        int x = QLearning.startX, y = QLearning.startY;
        g.drawRect(x * k + 5, y * k + 5, k - 10, k - 10);
        while (!QLearning.goal(x, y)) {
            int a = QLearning.policy(x, y);
            x += QLearning.dx[a];
            y += QLearning.dy[a];
            g.drawRect(x * k + 5, y * k + 5, k - 10, k - 10);
        }

        ImageIO.write(img, "png", new File(file));
    }

    static void gambarKotak(Graphics2D g, int x, int y) {
        int a = QLearning.policy(x, y);
        double q = QLearning.Q[y][x][a];
        boolean goal = QLearning.goal(x, y);

        // makin besar Q, makin hijau tua
        float t = (float) Math.max(0, Math.min(1, q / 100));
        g.setColor(goal ? Color.WHITE : Color.getHSBColor(0.38f, 0.1f + 0.8f * t, 1f - 0.6f * t));
        g.fillRect(x * k, y * k, k, k);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawRect(x * k, y * k, k, k);

        g.setColor(goal || q < 60 ? Color.BLACK : Color.WHITE);
        if (goal) {
            tulis(g, "GOAL", 34, x, y, 92);
            return;
        }
        tulis(g, String.format("%.1f", q), 22, x, y, 38);
        tulis(g, panah[a], 56, x, y, 98);
        if (x == QLearning.startX && y == QLearning.startY) tulis(g, "START", 20, x, y, 138);
        if (QLearning.bek[y][x] == 15) tulis(g, "Bek bugar", 20, x, y, 138);
        if (QLearning.bek[y][x] == 8) tulis(g, "Bek sedang", 20, x, y, 138);
        if (QLearning.bek[y][x] == 2) tulis(g, "Bek lelah", 20, x, y, 138);
    }

    static void tulis(Graphics2D g, String s, int ukuran, int x, int y, int turun) {
        g.setFont(new Font("SansSerif", Font.BOLD, ukuran));
        int w = g.getFontMetrics().stringWidth(s);
        g.drawString(s, x * k + (k - w) / 2, y * k + turun);
    }
}
