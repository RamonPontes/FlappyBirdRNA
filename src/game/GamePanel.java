package game;

import rna.Population;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class GamePanel extends JPanel implements ActionListener {
    public static final int NETWORK_PANEL_WIDTH = 360;
    private static final int PIPE_SPAWN_INTERVAL = 60;
    private static final int MIN_PIPE_HEIGHT = 150;
    private static final String BEST_BIRD_FILE = "best_bird.nn";
    private static final Image BACKGROUND_IMAGE = new ImageIcon("src/game/img/background.jpg").getImage();

    private static final List<PipePair> pipes = new ArrayList<>();

    private int counter = 0;
    private final Timer timer;
    private final Population population;

    public GamePanel() {
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_S) {
                    try {
                        saveBest();
                        showModelMessage("RNA salva com sucesso em best_bird.nn.");
                    } catch (IllegalStateException error) {
                        showModelError(error);
                    }
                    return;
                }
                if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_L) {
                    try {
                        loadBest();
                        showModelMessage("RNA carregada com sucesso de best_bird.nn.");
                    } catch (IllegalStateException error) {
                        showModelError(error);
                    }
                    return;
                }
                if (FlappyBird.USER_PLAYING &&
                        (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_W)) {
                    population.flapPlayer();
                }
            }
        });

        population = new Population();

        timer = new Timer(16, this);
        timer.start();
        requestFocusInWindow();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(BACKGROUND_IMAGE, 0, 0, getWidth(), getHeight(), this);

        pipes.forEach(pipe -> pipe.draw(g));

        if (FlappyBird.DEBUG && !FlappyBird.PLAYER_VS_AI) {
            List<Rectangle> goodZones = getGoodZoneBounds();
            g.setColor(Color.RED);
            if (goodZones != null) {
                goodZones.forEach(zone -> g.drawRect(zone.x, zone.y, zone.width, zone.height));
            }
        }

        population.draw(g);
        if (!population.getBirds().isEmpty()) {
            NeuralNetworkVisualizer.draw(
                    g,
                    population.getBirds().get(0).getNeuralNetwork(),
                    FlappyBird.WIDTH + 8,
                    8,
                    NETWORK_PANEL_WIDTH - 16,
                    getHeight() - 16
            );
        }

        if (FlappyBird.USER_PLAYING && population.isPlayerDead()) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 28));
            String message = "Você morreu!";
            int messageWidth = g.getFontMetrics().stringWidth(message);
            g.drawString(message, (getWidth() - messageWidth) / 2, getHeight() / 2);
            g.setFont(new Font("Arial", Font.PLAIN, 18));
            String instruction = "Pressione ESPAÇO para jogar novamente";
            int instructionWidth = g.getFontMetrics().stringWidth(instruction);
            g.drawString(instruction, (getWidth() - instructionWidth) / 2, getHeight() / 2 + 35);
        } else if (FlappyBird.DEBUG && !FlappyBird.PLAYER_VS_AI && !population.getBirds().isEmpty()) {
            population.getBirds().get(0).drawInputs(g);
        }
    }

    private void updateGame() {
        counter++;

        if (counter % PIPE_SPAWN_INTERVAL == 0) {
            int gap = 120;
            int pipeHeight = (int) (Math.random() * (FlappyBird.HEIGHT - gap - MIN_PIPE_HEIGHT));
            pipes.add(new PipePair(gap, pipeHeight));
        }

        pipes.forEach(PipePair::update);
        pipes.removeIf(PipePair::isOffScreen);

        population.update();
    }

    public static void reset() {
        pipes.clear();
    }

    public static List<Rectangle> getGoodZoneBounds() {
        if (pipes.isEmpty()) return null;

        List<Rectangle> zones = new ArrayList<>();
        for (int i = 0; i < pipes.size(); i++) {
            int startX = (i != 0) ? pipes.get(i - 1).getTopPipe().getX() + Pipe.WIDTH : 0;
            zones.add(pipes.get(i).getGoodZoneBounds(startX));
        }
        return zones;
    }

    public static boolean isInGoodZone(int x, int y, int size) {
        for (int i = 0; i < pipes.size(); i++) {
            PipePair pipe = pipes.get(i);
            int startX = i != 0 ? pipes.get(i - 1).getTopPipe().getX() + Pipe.WIDTH : 0;
            int endX = pipe.getTopPipe().getX() + Pipe.WIDTH;

            if (x < endX && x + size > startX &&
                    y < pipe.getPipeClosingY() && y + size > pipe.getPipeOpeningY()) {
                return true;
            }
        }
        return false;
    }

    public static PipePair getNextPipe(Bird bird) {
        for (PipePair pipe : pipes) {
            if (pipe.getTopPipe().getX() + Pipe.WIDTH > bird.getX()) {
                return pipe;
            }
        }
        return null;
    }

    public static boolean collidesWithPipe(int x, int y, int size) {
        for (PipePair pipe : pipes) {
            if (pipe.getTopPipe().intersects(x, y, size, size) ||
                    pipe.getBottomPipe().intersects(x, y, size, size)) {
                return true;
            }
        }
        return false;
    }

    public void saveBest() {
        population.saveBest(BEST_BIRD_FILE);
    }

    public void loadBest() {
        population.loadBest(BEST_BIRD_FILE);
    }

    private void showModelError(IllegalStateException error) {
        JOptionPane.showMessageDialog(
                this,
                error.getMessage(),
                "Erro ao acessar a RNA",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void showModelMessage(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "RNA",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!FlappyBird.USER_PLAYING || !population.isPlayerDead()) {
            updateGame();
        }
        repaint();
    }
}