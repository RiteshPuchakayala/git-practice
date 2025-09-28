import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class FallingBlocksGame extends Frame implements KeyListener, Runnable {
    int width = 500, height = 600;
    int playerX = width / 2 - 25, playerY = height - 60, playerSize = 50;
    boolean leftPressed = false, rightPressed = false;
    int score = 0;
    boolean running = true;

    class Falling {
        int x, y, size;
        Color color;
        Falling(int x, int y, int size, Color c) {
            this.x = x; this.y = y; this.size = size; this.color = c;
        }
    }

    ArrayList<Falling> objects = new ArrayList<>();
    Random rand = new Random();

    public FallingBlocksGame() {
        setSize(width, height);
        setTitle("Catch the Green – Avoid the Black!");
        addKeyListener(this);
        setVisible(true);
        new Thread(this).start();
    }

    @Override
    public void paint(Graphics g) {
        // Background
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        // Player
        g.setColor(Color.BLUE);
        g.fillRect(playerX, playerY, playerSize, playerSize);

        // Falling objects
        for (Falling f : objects) {
            g.setColor(f.color);
            g.fillOval(f.x, f.y, f.size, f.size);
        }

        // Score
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score, 20, 50);

        if (!running) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("GAME OVER", width/2 - 120, height/2);
        }
    }

    @Override
    public void run() {
        while (true) {
            if (running) {
                // Move player
                if (leftPressed && playerX > 0) playerX -= 5;
                if (rightPressed && playerX < width - playerSize) playerX += 5;

                // Add new falling object occasionally
                if (rand.nextInt(20) == 0) {
                    Color c;
                    int r = rand.nextInt(10);
                    if (r < 2)      c = Color.RED;   // 20% red
                    else if (r < 5) c = Color.GREEN; // 30% green
                    else            c = Color.BLACK; // 50% black
                    objects.add(new Falling(rand.nextInt(width-30), 0, 30, c));
                }

                // Update objects and check collisions
                Iterator<Falling> it = objects.iterator();
                while (it.hasNext()) {
                    Falling f = it.next();
                    f.y += 4; // fall speed
                    if (f.y > height) it.remove();
                    else {
                        Rectangle player = new Rectangle(playerX, playerY, playerSize, playerSize);
                        Rectangle obj    = new Rectangle(f.x, f.y, f.size, f.size);
                        if (player.intersects(obj)) {
                            if (f.color == Color.BLACK) {
                                running = false; // Game over
                            } else if (f.color == Color.GREEN) {
                                score++;
                                it.remove();
                            } else if (f.color == Color.RED) {
                                score--;
                                it.remove();
                            }
                        }
                    }
                }
            }

            repaint();
            try { Thread.sleep(16); } catch (InterruptedException e) {}
        }
    }

    // KeyListener methods
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT)  leftPressed  = true;
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) rightPressed = true;
    }
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT)  leftPressed  = false;
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) rightPressed = false;
    }
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        new FallingBlocksGame();
    }
}
