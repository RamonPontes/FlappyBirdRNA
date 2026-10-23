package game;

import javax.swing.*;
import java.awt.*;

public class FlappyBird {
    public static final int WIDTH = 500;
    public static final int HEIGHT = 750;
    public static final boolean DEBUG = true;
    public static final boolean USER_PLAYING = false;
    public static final boolean PLAYER_VS_AI = false;
    public static final boolean PIPE_MOVEMENT_ENABLED = true;
    public static final double PIPE_MOVEMENT_MIN_SPEED = 0.025;
    public static final double PIPE_MOVEMENT_MAX_SPEED = 0.070;
    public static final int PIPE_MOVEMENT_MIN_AMPLITUDE = 35;
    public static final int PIPE_MOVEMENT_MAX_AMPLITUDE = 85;

    static void main() {
        JFrame frame = new JFrame("Flappy Bird");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(WIDTH + GamePanel.NETWORK_PANEL_WIDTH, HEIGHT);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        GamePanel gamePanel = new GamePanel();

        frame.add(gamePanel);

        frame.setVisible(true);
    }
}