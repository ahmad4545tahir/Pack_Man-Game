import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

// Food
class Food {
    private int row, col;
    private boolean eaten = false;

    public Food(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public boolean isEaten() { return eaten; }
    public void eat() { eaten = true; }
}

// GameBoard
class GameBoard {
    private char[][] grid;
    private ArrayList<Food> foods = new ArrayList<>();

    private static final String[] LAYOUT = {
            "###########",
            "#.........#",
            "#.##.#.##.#",
            "#.........#",
            "#.#.###.#.#",
            "#.........#",
            "#.##.#.##.#",
            "#.........#",
            "###########"
    };

    public GameBoard() {
        grid = new char[LAYOUT.length][];
        for (int r = 0; r < LAYOUT.length; r++) {
            grid[r] = LAYOUT[r].replace('.', ' ').toCharArray();
        }
    }

    public int getRows() { return grid.length; }
    public int getCols() { return grid[0].length; }

    public boolean isWall(int r, int c) {
        return grid[r][c] == '#';
    }


    public void addFood(Food f) { foods.add(f); }

    public boolean eatFoodAt(int r, int c) {
        for (Food f : foods) {
            if (!f.isEaten() && f.getRow() == r && f.getCol() == c) {
                f.eat();
                return true;
            }
        }
        return false;
    }

    public boolean allFoodEaten() {
        for (Food f : foods) {
            if (!f.isEaten()) return false;
        }
        return true;
    }

    public void draw(Graphics g, int size) {
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                if (isWall(r, c)) {
                    g.setColor(Color.BLUE);
                    g.fillRect(c * size + 2, r * size + 2, size - 4, size - 4);
                }
            }
        }
        g.setColor(Color.WHITE);
        for (Food f : foods) {
            if (!f.isEaten()) {
                g.fillOval(f.getCol() * size + size / 2 - 4, f.getRow() * size + size / 2 - 4, 8, 8);
            }
        }
    }
}

// Pacman
class Pacman {
    private int row, col, score = 0;

    public Pacman(int row, int col) {
        this.row = row;
        this.col = col;
    }
    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getScore() { return score; }
    public void move(int dr, int dc, GameBoard board) {
        int newR = row + dr;
        int newC = col + dc;
        if (!board.isWall(newR, newC)) {
            row = newR;
            col = newC;
            if (board.eatFoodAt(row, col)) {
                score += 10;
            }
        }
    }
}

// Ghost
class Ghost {
    private int row, col;
    private Random rand = new Random();

    public Ghost(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }

    public void move(GameBoard board) {
        int[][] dirs = { {-1, 0}, {1, 0}, {0, -1}, {0, 1} };
        for (int tries = 0; tries < 10; tries++) {
            int[] d = dirs[rand.nextInt(4)];
            int newR = row + d[0];
            int newC = col + d[1];
            if (!board.isWall(newR, newC)) {
                row = newR;
                col = newC;
                return;
            }
        }
    }
}

//  (main class)
public class PacmanGame extends JPanel {
    private static final int SIZE = 48;
    private GameBoard board;
    private Pacman pacman;
    private ArrayList<Ghost> ghosts;
    private String state;
    private int dr, dc, ticks;
    private final javax.swing.Timer timer = new javax.swing.Timer(250, e -> update());

    public PacmanGame() {
        newGame();
        setPreferredSize(new Dimension(board.getCols() * SIZE, board.getRows() * SIZE + 40));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W, KeyEvent.VK_UP -> setDirection(-1, 0);
                    case KeyEvent.VK_S, KeyEvent.VK_DOWN -> setDirection(1, 0);
                    case KeyEvent.VK_A, KeyEvent.VK_LEFT -> setDirection(0, -1);
                    case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> setDirection(0, 1);
                    case KeyEvent.VK_R -> newGame();
                    case KeyEvent.VK_Q -> System.exit(0);
                }
            }
        });
    }

    private void newGame() {
        board = new GameBoard();
        pacman = new Pacman(7, 5);
        ghosts = new ArrayList<>();
        ghosts.add(new Ghost(1, 1));
        ghosts.add(new Ghost(1, 9));

        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                boolean free = !board.isWall(r, c);
                boolean pacHere = (r == pacman.getRow() && c == pacman.getCol());
                boolean ghostHere = false;
                for (Ghost g : ghosts) {
                    if (g.getRow() == r && g.getCol() == c) ghostHere = true;
                }
                if (free && !pacHere && !ghostHere) {
                    board.addFood(new Food(r, c));
                }
            }
        }

        state = "RUNNING";
        dr = 0;
        dc = 0;
        ticks = 0;
        timer.restart();
        repaint();
    }

    // The game starts moving after the first key press
    private void setDirection(int row, int col) {
        dr = row;
        dc = col;
    }

    private boolean pacmanCaught() {
        for (Ghost g : ghosts) {
            if (g.getRow() == pacman.getRow() && g.getCol() == pacman.getCol()) {
                return true;
            }
        }
        return false;
    }

    private void update() {
        if (dr == 0 && dc == 0) return;
        ticks++;
        pacman.move(dr, dc, board);

        if (pacmanCaught()) {
            state = "GAME OVER";
        } else if (board.allFoodEaten()) {
            state = "WON";
        } else if (ticks % 2 == 0) {   // ghosts are slower than Pacman
            for (Ghost g : ghosts) g.move(board);
            if (pacmanCaught()) state = "GAME OVER";
        }

        if (!state.equals("RUNNING")) timer.stop();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        board.draw(g, SIZE);

        g.setColor(Color.YELLOW);
        int angle = dc == -1 ? 180 : dr == -1 ? 90 : dr == 1 ? 270 : 0;
        g.fillArc(pacman.getCol() * SIZE + 5, pacman.getRow() * SIZE + 5,
                SIZE - 10, SIZE - 10, angle + 35, 290);

        g.setColor(Color.RED);
        for (Ghost ghost : ghosts) {
            int x = ghost.getCol() * SIZE + 6, y = ghost.getRow() * SIZE + 6, s = SIZE - 12;
            g.fillArc(x, y, s, s, 0, 180);
            g.fillRect(x, y + s / 2, s, s / 2);
        }

        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.setColor(Color.WHITE);
        int textY = board.getRows() * SIZE + 27;
        g.drawString("Score: " + pacman.getScore(), 10, textY);
        if (state.equals("WON")) g.drawString("YOU WIN! Press R", 280, textY);
        if (state.equals("GAME OVER")) g.drawString("GAME OVER! Press R", 280, textY);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Pacman");
            PacmanGame game = new PacmanGame();
            frame.add(game);
            frame.pack();
            frame.setResizable(false);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            game.requestFocusInWindow();
        });
    }
}
