import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class SnakeGame {

    private static final int CELL_SIZE = 30;
    private static final int BOARD_SIZE = 600;
    private static final int GRID_COLS = BOARD_SIZE / CELL_SIZE;
    private static final int GRID_ROWS = BOARD_SIZE / CELL_SIZE;
    private static final int[][] STARTING_SNAKE = {
        {9, 10},
        {8, 10},
        {7, 10}
    };

    private static final Color BACKGROUND_COLOR = new Color(18, 10, 55);
    private static final Color GRID_COLOR = new Color(170, 145, 255, 180);
    private static final Color TETRIS_BLOCK_COLOR_1 = new Color(85, 220, 255, 140);
    private static final Color TETRIS_BLOCK_COLOR_2 = new Color(255, 160, 90, 140);
    private static final Color TETRIS_BLOCK_COLOR_3 = new Color(170, 115, 255, 140);
    private static final Color TETRIS_BLOCK_COLOR_4 = new Color(140, 255, 140, 140);
    private static final Color TETRIS_BLOCK_COLOR_5 = new Color(255, 215, 125, 140);
    private static final Color SNAKE_HEAD_COLOR = new Color(220, 220, 180);
    private static final Color[] SNAKE_BODY_COLORS = {
        new Color(140, 220, 235),
        new Color(190, 180, 210),
        new Color(220, 190, 150),
        new Color(170, 215, 180)
    };
    private static final Color SNAKE_BORDER_COLOR = new Color(35, 35, 55);
    private static final Color FOOD_COLOR = new Color(255, 102, 102);
    private static final Color INFO_PANEL_COLOR = new Color(0, 0, 0, 140);

    private static final int BASE_DELAY = 150;
    private static final int MIN_DELAY = 50;
    private static final int SCORE_SPEED_STEP = 1;
    private static final int SPEED_PERCENT_PER_STEP = 15;

    private enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Snake");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            GamePanel gamePanel = new GamePanel();
            frame.add(gamePanel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    private static class GamePanel extends JPanel {

        private final LinkedList<int[]> snake = new LinkedList<>();
        private final List<int[]> obstacles = new ArrayList<>();
        private final LinkedList<int[]> bird = new LinkedList<>();
        private final List<Integer> birdPath = new ArrayList<>();
        private Direction direction = Direction.RIGHT;
        private final Timer timer;
        private final Random random = new Random();
        private int foodX;
        private int foodY;
        private int rottenX;
        private int rottenY;
        private int score;
        private boolean gameOver;
        private int obstacleTimer = 0;
        private final int OBSTACLE_DURATION = 200; // ticks

        public GamePanel() {
            setPreferredSize(new Dimension(BOARD_SIZE, BOARD_SIZE));
            setFocusable(true);
            setFocusTraversalKeysEnabled(false);
            initializeSnake();
            spawnFood();

            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (gameOver) {
                        if (e.getKeyCode() == KeyEvent.VK_R) {
                            resetGame();
                        }
                        return;
                    }

                    switch (e.getKeyCode()) {
                        case KeyEvent.VK_UP -> changeDirection(Direction.UP);
                        case KeyEvent.VK_DOWN -> changeDirection(Direction.DOWN);
                        case KeyEvent.VK_LEFT -> changeDirection(Direction.LEFT);
                        case KeyEvent.VK_RIGHT -> changeDirection(Direction.RIGHT);
                    }
                }
            });

            timer = new Timer(150, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    moveSnake();
                    repaint();
                }
            });
            timer.start();
        }

        @Override
        public void addNotify() {
            super.addNotify();
            requestFocusInWindow();
        }

        private void initializeSnake() {
            snake.clear();
            obstacles.clear();
            bird.clear();
            for (int[] segment : STARTING_SNAKE) {
                snake.add(new int[]{segment[0], segment[1]});
            }
            direction = Direction.RIGHT;
            score = 0;
            gameOver = false;
            obstacleTimer = 0;
            spawnFood();
            spawnRottenApple();
            // Initialize bird: 5 cells starting from bottom right, facing left
            bird.add(new int[]{GRID_COLS - 1, GRID_ROWS - 1});
            bird.add(new int[]{GRID_COLS - 2, GRID_ROWS - 1});
            bird.add(new int[]{GRID_COLS - 3, GRID_ROWS - 1});
            bird.add(new int[]{GRID_COLS - 4, GRID_ROWS - 1});
            bird.add(new int[]{GRID_COLS - 5, GRID_ROWS - 1});
            generateBirdPath();
        }

        private void resetGame() {
            initializeSnake();
            updateTimerDelay();
            if (!timer.isRunning()) {
                timer.start();
            }
            requestFocusInWindow();
        }

        private void changeDirection(Direction newDirection) {
            if (direction != newDirection && !isOpposite(direction, newDirection)) {
                direction = newDirection;
            }
        }

        private boolean isOpposite(Direction a, Direction b) {
            return (a == Direction.UP && b == Direction.DOWN)
                    || (a == Direction.DOWN && b == Direction.UP)
                    || (a == Direction.LEFT && b == Direction.RIGHT)
                    || (a == Direction.RIGHT && b == Direction.LEFT);
        }

        private void moveSnake() {
            if (gameOver) {
                return;
            }

            obstacleTimer++;
            if (obstacleTimer >= OBSTACLE_DURATION) {
                obstacles.clear();
                int numLines = Math.max(1, score / 5);
                for (int i = 0; i < numLines; i++) {
                    spawnObstacles();
                }
                obstacleTimer = 0;
            }

            int[] head = snake.getFirst();
            int newX = head[0];
            int newY = head[1];

            switch (direction) {
                case UP -> newY--;
                case DOWN -> newY++;
                case LEFT -> newX--;
                case RIGHT -> newX++;
            }

            if (newX < 0 || newX >= GRID_COLS || newY < 0 || newY >= GRID_ROWS) {
                endGame();
                return;
            }

            if (collidesWithObstacle(newX, newY) || collidesWithSnake(newX, newY)) {
                endGame();
                return;
            }

            snake.addFirst(new int[]{newX, newY});

            if (newX == foodX && newY == foodY) {
                score++;
                spawnFood();
                updateTimerDelay();
                if (score % 5 == 0) {
                    int numToAdd = score / 5;
                    for (int i = 0; i < numToAdd; i++) {
                        spawnObstacles(); // Add multiple lines
                    }
                }
            } else if (rottenX != -1 && newX == rottenX && newY == rottenY) {
                // Eating rotten apple - shrink snake
                if (snake.size() == 2) { // Was 1 segment before adding head
                    endGame(); // Game over if snake was too small
                } else {
                    snake.removeLast(); // Remove one segment
                    if (snake.size() > 1) {
                        snake.removeLast(); // Remove another to shrink more
                    }
                }
                spawnRottenApple();
            } else {
                snake.removeLast();
            }

            // Check if snake hit bird
            int[] snakeHead = snake.getFirst();
            if (collidesWithBird(snakeHead[0], snakeHead[1])) {
                endGame();
                return;
            }

            // Move bird towards snake
            moveBird();

            // Check if bird hit snake
            int[] birdHead = bird.getFirst();
            if (collidesWithSnake(birdHead[0], birdHead[1])) {
                endGame();
                return;
            }
        }

        private boolean collidesWithSnake(int x, int y) {
            for (int[] segment : snake) {
                if (segment[0] == x && segment[1] == y) {
                    return true;
                }
            }
            return false;
        }

        private boolean collidesWithObstacle(int x, int y) {
            for (int[] obstacle : obstacles) {
                if (obstacle[0] == x && obstacle[1] == y) {
                    return true;
                }
            }
            return false;
        }

        private void generateBirdPath() {
            birdPath.clear();
            int totalMoves = 50;
            while (birdPath.size() < totalMoves) {
                int direction = random.nextInt(4); // 0=up, 1=down, 2=left, 3=right
                int steps = random.nextInt(5) + 3; // 3-7 steps in this direction
                for (int i = 0; i < steps && birdPath.size() < totalMoves; i++) {
                    birdPath.add(direction);
                }
            }
        }

        private boolean collidesWithBird(int x, int y) {
            for (int[] segment : bird) {
                if (segment[0] == x && segment[1] == y) {
                    return true;
                }
            }
            return false;
        }
        private void moveBird() {
            if (birdPath.isEmpty()) {
                generateBirdPath();
            }

            int[] birdHead = bird.getFirst();
            int dir = birdPath.remove(0); // Get next direction

            int newX = birdHead[0];
            int newY = birdHead[1];

            switch (dir) {
                case 0 -> newY--; // up
                case 1 -> newY++; // down
                case 2 -> newX--; // left
                case 3 -> newX++; // right
            }

            // Check bounds and bounce
            if (newX < 0) {
                dir = 3; // right
                newX = birdHead[0] + 1;
            } else if (newX >= GRID_COLS) {
                dir = 2; // left
                newX = birdHead[0] - 1;
            }
            if (newY < 0) {
                dir = 1; // down
                newY = birdHead[1] + 1;
            } else if (newY >= GRID_ROWS) {
                dir = 0; // up
                newY = birdHead[1] - 1;
            }

            // Check if new position is on obstacles
            if (!collidesWithObstacle(newX, newY)) {
                bird.addFirst(new int[]{newX, newY});
                if (bird.size() > 5) {
                    bird.removeLast();
                }
            }
            // Else, don't move, but still consume the path? Perhaps not, to avoid getting stuck.
            // For simplicity, if can't move, skip this step, but since path is predetermined, maybe regenerate if stuck.
            // But to keep simple, if can't move, put the direction back.
            else {
                birdPath.add(0, dir); // Put back the direction
            }
        }
        private void endGame() {
            gameOver = true;
            timer.stop();
        }

        private void spawnFood() {
            int[] head = snake.getFirst();
            List<int[]> candidateCells = new ArrayList<>();
            int maxDistance = 5; // Maximum distance from snake head

            for (int x = Math.max(0, head[0] - maxDistance); x <= Math.min(GRID_COLS - 1, head[0] + maxDistance); x++) {
                for (int y = Math.max(0, head[1] - maxDistance); y <= Math.min(GRID_ROWS - 1, head[1] + maxDistance); y++) {
                    if (!collidesWithSnake(x, y) && !collidesWithObstacle(x, y) && !collidesWithBird(x, y) && !(rottenX != -1 && x == rottenX && y == rottenY)) {
                        candidateCells.add(new int[]{x, y});
                    }
                }
            }

            if (candidateCells.isEmpty()) {
                // Fallback to any empty cell if no cells near head
                for (int x = 0; x < GRID_COLS; x++) {
                    for (int y = 0; y < GRID_ROWS; y++) {
                        if (!collidesWithSnake(x, y) && !collidesWithObstacle(x, y) && !collidesWithBird(x, y) && !(rottenX != -1 && x == rottenX && y == rottenY)) {
                            candidateCells.add(new int[]{x, y});
                        }
                    }
                }
            }

            if (candidateCells.isEmpty()) {
                gameOver = true;
                timer.stop();
                return;
            }

            int[] cell = candidateCells.get(random.nextInt(candidateCells.size()));
            foodX = cell[0];
            foodY = cell[1];
        }

        private void spawnRottenApple() {
            int[] head = snake.getFirst();
            List<int[]> candidateCells = new ArrayList<>();
            int maxDistance = 5;

            for (int x = Math.max(0, head[0] - maxDistance); x <= Math.min(GRID_COLS - 1, head[0] + maxDistance); x++) {
                for (int y = Math.max(0, head[1] - maxDistance); y <= Math.min(GRID_ROWS - 1, head[1] + maxDistance); y++) {
                    if (!collidesWithSnake(x, y) && !collidesWithObstacle(x, y) && !collidesWithBird(x, y) && !(x == foodX && y == foodY)) {
                        candidateCells.add(new int[]{x, y});
                    }
                }
            }

            if (candidateCells.isEmpty()) {
                // Fallback to any empty cell
                for (int x = 0; x < GRID_COLS; x++) {
                    for (int y = 0; y < GRID_ROWS; y++) {
                        if (!collidesWithSnake(x, y) && !collidesWithObstacle(x, y) && !collidesWithBird(x, y) && !(x == foodX && y == foodY)) {
                            candidateCells.add(new int[]{x, y});
                        }
                    }
                }
            }

            if (candidateCells.isEmpty()) {
                // If no space, don't spawn rotten apple
                rottenX = -1;
                rottenY = -1;
                return;
            }

            int[] cell = candidateCells.get(random.nextInt(candidateCells.size()));
            rottenX = cell[0];
            rottenY = cell[1];
        }

        private void spawnObstacles() {
            // Clear existing obstacles first
            obstacles.clear();

            boolean horizontal = random.nextBoolean();
            int length = random.nextInt(3) + 3; // 3-5 obstacles

            int startX, startY;
            boolean validPosition = false;
            int attempts = 0;

            do {
                if (horizontal) {
                    startX = random.nextInt(GRID_COLS - length);
                    startY = random.nextInt(GRID_ROWS);
                } else {
                    startX = random.nextInt(GRID_COLS);
                    startY = random.nextInt(GRID_ROWS - length);
                }

                validPosition = true;
                for (int i = 0; i < length; i++) {
                    int x = horizontal ? startX + i : startX;
                    int y = horizontal ? startY : startY + i;
                    if (collidesWithSnake(x, y) || (x == foodX && y == foodY) || (rottenX != -1 && x == rottenX && y == rottenY) || collidesWithBird(x, y)) {
                        validPosition = false;
                        break;
                    }
                }
                attempts++;
            } while (!validPosition && attempts < 50);

            if (validPosition) {
                for (int i = 0; i < length; i++) {
                    int x = horizontal ? startX + i : startX;
                    int y = horizontal ? startY : startY + i;
                    obstacles.add(new int[]{x, y});
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            drawBackground(g);
            drawGrid(g);
            drawObstacles(g);
            drawFood(g);
            drawRottenApple(g);
            drawSnake(g);
            drawBird(g);
            drawHud(g);

            if (gameOver) {
                g.setColor(Color.WHITE);
                g.drawString("Game Over", BOARD_SIZE / 2 - 40, BOARD_SIZE / 2 - 10);
                g.drawString("Final Score: " + score, BOARD_SIZE / 2 - 48, BOARD_SIZE / 2 + 10);
                g.drawString("Press R to restart", BOARD_SIZE / 2 - 55, BOARD_SIZE / 2 + 30);
            }
        }

        private void drawBackground(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            GradientPaint bgGradient = new GradientPaint(
                    0, 0, new Color(28, 12, 90),
                    0, getHeight(), new Color(8, 18, 95)
            );
            g2.setPaint(bgGradient);
            g2.fillRect(0, 0, getWidth(), getHeight());

            drawTetrisGhostPiece(g2, 1, 1, TETRIS_BLOCK_COLOR_1, new int[][]{{0, 0}, {1, 0}, {2, 0}, {3, 0}});
            drawTetrisGhostPiece(g2, 5, 2, TETRIS_BLOCK_COLOR_2, new int[][]{{0, 0}, {0, 1}, {1, 1}, {2, 1}});
            drawTetrisGhostPiece(g2, 10, 3, TETRIS_BLOCK_COLOR_3, new int[][]{{1, 0}, {0, 1}, {1, 1}, {2, 1}});
            drawTetrisGhostPiece(g2, 3, 6, TETRIS_BLOCK_COLOR_4, new int[][]{{0, 0}, {0, 1}, {0, 2}, {1, 2}});
            drawTetrisGhostPiece(g2, 8, 7, TETRIS_BLOCK_COLOR_5, new int[][]{{1, 0}, {0, 1}, {1, 1}, {1, 2}});

            drawBackgroundStars(g2);
        }

        private void drawTetrisGhostPiece(Graphics2D g, int gridX, int gridY, Color color, int[][] offsets) {
            g.setColor(color);
            int x = gridX * CELL_SIZE;
            int y = gridY * CELL_SIZE;
            int blockSize = CELL_SIZE - 6;
            for (int[] offset : offsets) {
                int xx = x + offset[0] * CELL_SIZE;
                int yy = y + offset[1] * CELL_SIZE;
                g.fillRoundRect(xx + 4, yy + 4, blockSize, blockSize, 12, 12);
            }
        }

        private void drawBackgroundStars(Graphics2D g) {
            g.setColor(new Color(255, 255, 255, 70));
            for (int i = 0; i < 12; i++) {
                int x = 20 + (i * 45) % getWidth();
                int y = 30 + (i * 33) % getHeight();
                g.fillOval(x, y, 5, 5);
                g.fillOval(x + 10, y + 18, 4, 4);
            }
        }

        private void drawGrid(Graphics g) {
            g.setColor(GRID_COLOR);
            for (int x = 0; x <= GRID_COLS; x++) {
                int px = x * CELL_SIZE;
                g.drawLine(px, 0, px, BOARD_SIZE);
            }
            for (int y = 0; y <= GRID_ROWS; y++) {
                int py = y * CELL_SIZE;
                g.drawLine(0, py, BOARD_SIZE, py);
            }
        }

        private void drawObstacles(Graphics g) {
            g.setColor(Color.GRAY);
            for (int[] obstacle : obstacles) {
                int x = obstacle[0] * CELL_SIZE;
                int y = obstacle[1] * CELL_SIZE;
                g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                g.setColor(Color.DARK_GRAY);
                g.drawRect(x, y, CELL_SIZE, CELL_SIZE);
                g.setColor(Color.GRAY);
            }
        }

        private void drawFood(Graphics g) {
            g.setColor(FOOD_COLOR);
            g.fillOval(foodX * CELL_SIZE + 6, foodY * CELL_SIZE + 6, CELL_SIZE - 12, CELL_SIZE - 12);
        }

        private void drawRottenApple(Graphics g) {
            if (rottenX != -1) {
                g.setColor(new Color(0, 128, 0)); // Disgusting green
                g.fillOval(rottenX * CELL_SIZE + 6, rottenY * CELL_SIZE + 6, CELL_SIZE - 12, CELL_SIZE - 12);
                // Add some "rotten" effect, like a darker spot
                g.setColor(new Color(0, 100, 0));
                g.fillOval(rottenX * CELL_SIZE + 10, rottenY * CELL_SIZE + 10, CELL_SIZE - 20, CELL_SIZE - 20);
            }
        }

        private void drawSnake(Graphics g) {
            int index = 0;
            for (int[] segment : snake) {
                int x = segment[0] * CELL_SIZE;
                int y = segment[1] * CELL_SIZE;
                if (index == 0) {
                    g.setColor(SNAKE_HEAD_COLOR);
                } else {
                    g.setColor(SNAKE_BODY_COLORS[(index - 1) % SNAKE_BODY_COLORS.length]);
                }
                g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                g.setColor(SNAKE_BORDER_COLOR);
                g.drawRect(x, y, CELL_SIZE, CELL_SIZE);

                if (index == 0) {
                    drawSnakeHeadEyes(g, x, y);
                }
                index++;
            }
        }

        private void drawBird(Graphics g) {
            g.setColor(Color.YELLOW);
            for (int[] segment : bird) {
                int x = segment[0] * CELL_SIZE;
                int y = segment[1] * CELL_SIZE;
                g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                g.setColor(Color.ORANGE);
                g.drawRect(x, y, CELL_SIZE, CELL_SIZE);
                g.setColor(Color.YELLOW);
            }
        }

        private void drawSnakeHeadEyes(Graphics g, int x, int y) {
            int eyeSize = 5;
            int pupilSize = 2;
            int offsetX = 8;
            int offsetY = 9;
            int leftEyeX = x + offsetX;
            int rightEyeX = x + CELL_SIZE - offsetX - eyeSize;
            int eyeY = y + offsetY;

            switch (direction) {
                case UP -> {
                    leftEyeX = x + 9;
                    rightEyeX = x + CELL_SIZE - 14;
                    eyeY = y + 6;
                }
                case DOWN -> {
                    leftEyeX = x + 9;
                    rightEyeX = x + CELL_SIZE - 14;
                    eyeY = y + CELL_SIZE - 11;
                }
                case LEFT -> {
                    leftEyeX = x + 6;
                    rightEyeX = x + 6;
                    eyeY = y + 8;
                }
                case RIGHT -> {
                    leftEyeX = x + CELL_SIZE - 11;
                    rightEyeX = x + CELL_SIZE - 11;
                    eyeY = y + 8;
                }
            }

            g.setColor(Color.WHITE);
            g.fillOval(leftEyeX, eyeY, eyeSize, eyeSize);
            g.fillOval(rightEyeX, eyeY, eyeSize, eyeSize);

            g.setColor(Color.BLACK);
            g.fillOval(leftEyeX + 1, eyeY + 1, pupilSize, pupilSize);
            g.fillOval(rightEyeX + 1, eyeY + 1, pupilSize, pupilSize);
        }

        private void drawHud(Graphics g) {
            int speedPercent = getSpeedPercent();
            g.setColor(INFO_PANEL_COLOR);
            g.fillRoundRect(8, 8, 180, 44, 12, 12);
            g.setColor(Color.WHITE);
            g.drawString("Score: " + score, 16, 26);
            g.drawString(speedPercent + "% faster", 16, 42);
        }

        private int getSpeedPercent() {
            return (score / SCORE_SPEED_STEP) * SPEED_PERCENT_PER_STEP;
        }

        private void updateTimerDelay() {
            int steps = score / SCORE_SPEED_STEP;
            int delay = BASE_DELAY * Math.max(100 - steps * SPEED_PERCENT_PER_STEP, SPEED_PERCENT_PER_STEP) / 100;
            timer.setDelay(Math.max(delay, MIN_DELAY));
        }
    }
}
