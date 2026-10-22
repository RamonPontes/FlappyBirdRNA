package game;

import javax.swing.*;
import java.awt.*;

public class FlappyBird {
    public static final int WIDTH = 500;
    public static final int HEIGHT = 750;
    public static final boolean DEBUG = false;
    public static final boolean USER_PLAYING = false;

    static void main() {
        JFrame frame = new JFrame("Flappy Bird");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(WIDTH, HEIGHT);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        GamePanel gamePanel = new GamePanel();

        frame.add(gamePanel);

        frame.setVisible(true);
    }
}