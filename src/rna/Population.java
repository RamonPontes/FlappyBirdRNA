package rna;

import game.Bird;
import game.GamePanel;

import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Population {
    // A smaller default keeps the simulation responsive on low-end machines.
    // Override with -Dflappy.population.size=1000 when more individuals are needed.
    private static final int SIZE = Integer.getInteger("flappy.population.size", 300);

    private static NeuralNetwork theBest;
    private static int bestScore = -1;

    private final List<Bird> birds;

    public Population() {
        birds = new ArrayList<>(SIZE);
        for (int i = 0; i < SIZE; i++) {
            birds.add(new Bird());
        }
    }

    public List<Bird> getBirds() {
        return birds;
    }

    public void update() {
        for (Bird bird : birds) {
            bird.update();
        }

        birds.removeIf(b -> {
            if (b.verifyCollision() && b.getScore() > bestScore) {
                theBest = b.getNeuralNetwork();
                bestScore = b.getScore();
                return true;
            } else if (b.verifyCollision()) {
                return true;
            }

            return false;
        });

        if (birds.isEmpty()) {
            for (int i = 0; i < SIZE; i++) {
                birds.add(new Bird(theBest));
                GamePanel.reset();
            }
        }
    }

    public void draw(Graphics g) {
        for (Bird bird : birds) {
            bird.draw(g);
        }
    }

    public void saveBest(String filename) {
        if (theBest == null) {
            return;
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(theBest);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadBest(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            theBest = (NeuralNetwork) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
        }
    }
}
