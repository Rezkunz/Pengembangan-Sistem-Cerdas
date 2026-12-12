import java.util.Random;

public class QLearning {
    static double alpha = 0.1;
    static double gamma = 0.9;
    static int episode = 20000;

    static int lebar = 7;
    static int tinggi = 5;
    static int startX = 3, startY = 4;
    static int goalX = 3, goalY = 0;

    // 15 = bek bugar, 8 = bek sedang, 2 = bek lelah
    static int[][] bek = {
        {0,  0, 15, 0, 2, 0, 0},
        {0, 15,  0, 8, 0, 2, 0},
        {0,  0,  0, 0, 0, 0, 0},
        {0,  0,  0, 0, 0, 2, 0},
        {0,  0,  0, 0, 0, 0, 0}
    };

    static String[] aksi = {"maju", "serong kiri", "serong kanan", "geser kiri", "geser kanan"};
    static int[] dx = {0, -1, 1, -1, 1};
    static int[] dy = {-1, -1, -1, 0, 0};

    static double[][][] Q = new double[tinggi][lebar][aksi.length];

    public static void main(String[] args) throws Exception {
        train();
        printQ();
        printJalur();

        System.out.println("\nPerbandingan jalur");
        hitungJalur("Kiri  ", new int[][] {{2, 3}, {1, 2}, {2, 1}, {3, 0}});
        hitungJalur("Tengah", new int[][] {{3, 3}, {3, 2}, {3, 1}, {3, 0}});
        hitungJalur("Kanan ", new int[][] {{4, 3}, {5, 2}, {4, 1}, {3, 0}});

        Heatmap.simpan("heatmap.png");
    }

    static void train() {
        Random rand = new Random();
        for (int i = 0; i < episode; i++) {
            int x = rand.nextInt(lebar);
            int y = rand.nextInt(tinggi);

            while (!goal(x, y)) {
                int a = rand.nextInt(aksi.length);
                int nx = x + dx[a];
                int ny = y + dy[a];
                double r;

                if (nx < 0 || nx >= lebar || ny < 0) {
                    // bola keluar lapangan, posisi tidak berubah
                    r = -5;
                    nx = x;
                    ny = y;
                } else {
                    r = reward(nx, ny);
                }

                double maxQ = Q[ny][nx][policy(nx, ny)];
                Q[y][x][a] = Q[y][x][a] + alpha * (r + gamma * maxQ - Q[y][x][a]);
                x = nx;
                y = ny;
            }
        }
    }

    static boolean goal(int x, int y) {
        return x == goalX && y == goalY;
    }

    static double reward(int x, int y) {
        if (goal(x, y)) return 100;

        double r = -1 - bek[y][x];
        // bek di kotak sebelah ikut menekan, setengah dari penaltinya
        for (int by = 0; by < tinggi; by++) {
            for (int bx = 0; bx < lebar; bx++) {
                boolean sebelah = Math.abs(bx - x) <= 1 && Math.abs(by - y) <= 1;
                if (sebelah && !(bx == x && by == y)) r -= 0.5 * bek[by][bx];
            }
        }
        return r;
    }

    // aksi dengan nilai Q terbesar
    static int policy(int x, int y) {
        int best = 0;
        for (int a = 1; a < aksi.length; a++) {
            if (Q[y][x][a] > Q[y][x][best]) best = a;
        }
        return best;
    }

    static void printQ() {
        System.out.println("Tabel Q (maju, serong kiri, serong kanan, geser kiri, geser kanan)");
        for (int y = 0; y < tinggi; y++) {
            for (int x = 0; x < lebar; x++) {
                System.out.print("(" + x + "," + y + ")");
                for (double q : Q[y][x]) System.out.printf("%8.2f", q);
                System.out.println();
            }
        }
    }

    static void printJalur() {
        System.out.println("\nJalur optimal");
        int x = startX, y = startY;
        double total = 0;
        while (!goal(x, y)) {
            int a = policy(x, y);
            int nx = x + dx[a];
            int ny = y + dy[a];
            System.out.println("(" + x + "," + y + ") " + aksi[a] + " ke (" + nx + "," + ny + "), reward " + reward(nx, ny));
            total += reward(nx, ny);
            x = nx;
            y = ny;
        }
        System.out.println("GOAL, total reward " + total);
    }

    static void hitungJalur(String nama, int[][] jalur) {
        double total = 0;
        for (int[] p : jalur) total += reward(p[0], p[1]);
        System.out.println(nama + " " + total);
    }
}
