package game;

import rna.Population;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class GamePanel extends JPanel implements ActionListener {
    private static final int PIPE_SPAWN_INTERVAL = 120;
    private static final int MIN_PIPE_HEIGHT = 150;
    private static final Image BACKGROUND_IMAGE = new ImageIcon("src/game/img/background.jpg").getImage();

    private static final List<PipePair> pipes = new ArrayList<>();

    private int counter = 0;
    private final Timer timer;
    private final Population population;

    public GamePanel() {
        setFocusable(true);

        population = new Population();

        timer = new Timer(16, this);
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(BACKGROUND_IMAGE, 0, 0, getWidth(), getHeight(), this);

        pipes.forEach(pipe -> pipe.draw(g));

        if (FlappyBird.DEBUG) {
            List<Rectangle> goodZones = getGoodZoneBounds();
            g.setColor(Color.RED);
            if (goodZones != null) {
                goodZones.forEach(zone -> g.drawRect(zone.x, zone.y, zone.width, zone.height));
            }
        }

        population.draw(g);

        if (!population.getBirds().isEmpty() && FlappyBird.DEBUG) {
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

    public void saveBest() {
        population.saveBest("best_bird.nn");
    }

    public void loadBest() {
        population.loadBest("best_bird.nn");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        updateGame();
        repaint();
    }
}