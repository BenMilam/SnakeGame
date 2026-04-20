import java.awt.*;
import javax.swing.*;

public class SnakeStarter extends JPanel {
    private final int gridSize = 20;
    private final int cellSize = 25;

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(new Color(22, 28, 39));
    
        g.fillRect(0, 0, gridSize * cellSize, gridSize * cellSize);
        // draw a green 3-segment snake near the center

        g.setColor(Color.GREEN);
        int centerX = gridSize / 2 * cellSize;  
        int centerY = gridSize / 2 * cellSize;
        g.fillRect(centerX, centerY, cellSize, cellSize);

        // draw the second segment to the right
        g.fillRect(centerX + cellSize, centerY, cellSize, cellSize);

        // draw the third segment to the right
        g.fillRect(centerX + 2 * cellSize, centerY, cellSize, cellSize);

    }
    
}